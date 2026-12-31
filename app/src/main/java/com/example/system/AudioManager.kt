package com.example.system

import android.content.Context
import android.media.AudioManager as SysAudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.SoundPool
import android.media.AudioAttributes
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Locale

private const val VOICE_TAG = "DanookVoice"
private const val NEURAL_TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val NEURAL_TTS_TIMEOUT_MS = 20_000L

enum class TtsStatus {
    INITIALIZING,
    NEURAL_AND_DEVICE_READY,
    PERSIAN_READY,
    PERSIAN_MISSING,
    ERROR
}

enum class VoicePlaybackState {
    IDLE,
    LOADING,
    PLAYING,
    PAUSED
}

enum class VoiceSource {
    NONE,
    CACHED_NEURAL,
    NEURAL_FEMALE_AI,
    RAW_ASSET,
    DEVICE_TTS
}

enum class SoundEffect {
    TAP,
    CORRECT,
    WRONG_GENTLE,
    POP,
    COIN,
    CELEBRATION
}

/**
 * Upgraded Natural Female Persian Voice & SFX Engine for Danook ("خانم معلم دانا"):
 * Priority pipeline for maximum warmth, naturalness, and offline resilience:
 * 1. Pre-recorded human audio in res/raw/<audioId>
 * 2. Local disk cache of previously synthesized Neural Female Persian audio (instant offline replay!)
 * 3. Gemini Neural TTS (gemini-3.1-flash-tts-preview) via Firebase AI Logic with warm female teacher persona
 * 4. Device TextToSpeech (fa-IR) at child-friendly speed
 * 5. Gentle ToneGenerator SFX cue (never crashes or blocks UI)
 *
 * Full controls: play, pause, resume, replay, adjustable speed (0.75x - 1.15x).
 */
class AudioManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var voiceJob: Job? = null

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val soundIds = HashMap<SoundEffect, Int>()


    private val voiceClips: Map<String, ByteArray> by lazy { loadVoiceClips() }

    private val cacheDir: File by lazy {
        File(context.cacheDir, "danook_voice").apply { mkdirs() }
    }

    private val neuralTtsModel by lazy {
        Firebase.ai.generativeModel(
            modelName = NEURAL_TTS_MODEL,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
            },
            systemInstruction = content {
                text(
                    "You are Khanom Moallem Dana (خانم معلم دانا), a warm, gentle, joyful Iranian female elementary school teacher. " +
                        "Read the exact Persian text aloud naturally, with human intonation, clear pronunciation of Persian words and numbers, " +
                        "friendly emotional expression, realistic pauses, and a comforting pace suitable for young children (ages 6-12)."
                )
            }
        )
    }

    private val _ttsStatus = MutableStateFlow(TtsStatus.INITIALIZING)
    val ttsStatus: StateFlow<TtsStatus> = _ttsStatus.asStateFlow()

    private val _playbackState = MutableStateFlow(VoicePlaybackState.IDLE)
    val playbackState: StateFlow<VoicePlaybackState> = _playbackState.asStateFlow()

    private val _activeVoiceSource = MutableStateFlow(VoiceSource.NONE)
    val activeVoiceSource: StateFlow<VoiceSource> = _activeVoiceSource.asStateFlow()

    private val _speechRate = MutableStateFlow(0.85f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _lastVoiceNotice = MutableStateFlow<String?>(null)
    val lastVoiceNotice: StateFlow<String?> = _lastVoiceNotice.asStateFlow()

    private var lastText: String = ""
    private var lastAudioId: String = ""
    private var devicePersianReady = false

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var neuralVoiceEnabled: Boolean = true

    init {
        loadSoundEffects()
        initTts()
    }

    private fun loadSoundEffects() {
        SoundEffect.entries.forEach { effect ->
            try {
                context.assets.openFd("sfx/${effect.name.lowercase(Locale.US)}.ogg").use {
                    soundIds[effect] = soundPool.load(it, 1)
                }
            } catch (e: Exception) {
                android.util.Log.e("DanookAudio", "Missing sound effect $effect", e)
            }
        }
    }

    private fun loadVoiceClips(): Map<String, ByteArray> = try {
        val clips = HashMap<String, ByteArray>()
        java.util.zip.ZipInputStream(context.assets.open("voice_fa.zip")).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                clips[entry.name.substringAfterLast('/').removeSuffix(".ogg")] = zip.readBytes()
            }
        }
        clips
    } catch (e: Exception) {
        android.util.Log.e("DanookAudio", "Voice pack failed to load", e)
        emptyMap()
    }

    internal fun voiceKey(text: String): String =
        java.security.MessageDigest.getInstance("SHA-1")
            .digest(text.trim().toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(Locale.US, it) }
            .take(16)

    internal fun hasVoice(text: String): Boolean = voiceClips.containsKey(voiceKey(text))

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val faLocale = Locale.forLanguageTag("fa-IR")
                    val result = engine.setLanguage(faLocale)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        devicePersianReady = false
                        _ttsStatus.value = TtsStatus.PERSIAN_MISSING
                    } else {
                        devicePersianReady = true
                        engine.setSpeechRate(_speechRate.value)
                        engine.setPitch(1.12f)
                        _ttsStatus.value = TtsStatus.NEURAL_AND_DEVICE_READY
                    }
                } else {
                    devicePersianReady = false
                    _ttsStatus.value = TtsStatus.ERROR
                }
            }
        } catch (_: Exception) {
            devicePersianReady = false
            _ttsStatus.value = TtsStatus.ERROR
        }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.75f, 1.25f)
        _speechRate.value = clamped
        try {
            tts?.setSpeechRate(clamped)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        mp.playbackParams = PlaybackParams().setSpeed(clamped)
                    }
                }
            }
        } catch (_: Exception) {}
    }

    fun pause() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.pause()
                    _playbackState.value = VoicePlaybackState.PAUSED
                }
            }
            tts?.stop()
        } catch (_: Exception) {}
    }

    fun resume() {
        try {
            mediaPlayer?.let { mp ->
                if (!mp.isPlaying && _playbackState.value == VoicePlaybackState.PAUSED) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        mp.playbackParams = PlaybackParams().setSpeed(_speechRate.value)
                    }
                    mp.start()
                    _playbackState.value = VoicePlaybackState.PLAYING
                    return
                }
            }
        } catch (_: Exception) {}
        replay()
    }

    fun replay() {
        if (lastText.isNotBlank()) {
            speak(lastText, lastAudioId)
        }
    }

    fun clearVoiceNotice() {
        _lastVoiceNotice.value = null
    }

    fun speak(text: String, audioId: String = "") {
        lastText = text
        lastAudioId = audioId
        val clip = voiceClips[voiceKey(text)]
        if (soundEnabled && clip != null) {
            stopPlayback()
            val file = File(context.cacheDir, "danook_voice_clip.ogg")
            file.writeBytes(clip)
            if (playAudioFile(file)) return
        }
        if (!soundEnabled || text.isBlank()) return
        lastText = text
        lastAudioId = audioId
        stopPlayback()
        _lastVoiceNotice.value = null

        // 1. Pre-recorded human audio in res/raw/
        if (audioId.isNotBlank() && tryPlayRawAudio(audioId)) {
            _activeVoiceSource.value = VoiceSource.RAW_ASSET
            _playbackState.value = VoicePlaybackState.PLAYING
            return
        }

        // 2. Cached Neural Female Persian audio on disk (offline instant playback!)
        val cacheFile = cacheFileFor(audioId, text)
        if (cacheFile.exists() && cacheFile.length() > 128L) {
            if (playAudioFile(cacheFile)) {
                _activeVoiceSource.value = VoiceSource.CACHED_NEURAL
                return
            }
        }

        // 3. Online Neural Female Persian AI Voice via Firebase AI Logic (gemini-3.1-flash-tts-preview)
        if (neuralVoiceEnabled) {
            voiceJob = scope.launch {
                _playbackState.value = VoicePlaybackState.LOADING
                val synthesizedFile = trySynthesizeFemalePersian(text, cacheFile)
                if (synthesizedFile != null && synthesizedFile.exists()) {
                    _activeVoiceSource.value = VoiceSource.NEURAL_FEMALE_AI
                    if (!playAudioFile(synthesizedFile)) {
                        fallbackToDeviceTts(text)
                    }
                } else {
                    fallbackToDeviceTts(text)
                }
            }
        } else {
            fallbackToDeviceTts(text)
        }
    }

    private suspend fun trySynthesizeFemalePersian(text: String, outputFile: File): File? =
        withContext(Dispatchers.IO) {
            try {
                val response = withTimeout(NEURAL_TTS_TIMEOUT_MS) {
                    neuralTtsModel.generateContent(text)
                }
                val parts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
                val audioPart = parts.filterIsInstance<InlineDataPart>().firstOrNull()
                val rawBytes = audioPart?.inlineData
                val mimeType = audioPart?.mimeType.orEmpty().lowercase(Locale.US)
                if (rawBytes == null || rawBytes.isEmpty()) {
                    Log.w(VOICE_TAG, "Neural TTS returned no audio bytes for text length=${text.length}")
                    return@withContext null
                }

                val fileBytes = if ("pcm" in mimeType || "l16" in mimeType) {
                    val sampleRate = extractSampleRate(mimeType, defaultRate = 24000)
                    wrapPcmAsWav(rawBytes, sampleRate)
                } else {
                    rawBytes
                }

                FileOutputStream(outputFile).use { it.write(fileBytes) }
                Log.d(VOICE_TAG, "Synthesized female Persian audio cached: ${outputFile.name} (${fileBytes.size} bytes, $mimeType)")
                outputFile
            } catch (e: TimeoutCancellationException) {
                Log.w(VOICE_TAG, "Neural TTS timed out; falling back gracefully", e)
                _lastVoiceNotice.value = "اتصال صدای هوشمند خانم معلم کند است؛ از حالت پشتیبان استفاده شد."
                null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(VOICE_TAG, "Neural TTS unavailable; falling back gracefully: ${e.message}")
                _lastVoiceNotice.value = "صدای طبیعی آنلاین در دسترس نیست؛ حالت آفلاین فعال شد."
                null
            }
        }

    private fun fallbackToDeviceTts(text: String) {
        if (devicePersianReady) {
            try {
                _activeVoiceSource.value = VoiceSource.DEVICE_TTS
                _playbackState.value = VoicePlaybackState.PLAYING
                tts?.setSpeechRate(_speechRate.value)
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "danook_utt_${System.currentTimeMillis()}")
                return
            } catch (_: Exception) {}
        }
        _playbackState.value = VoicePlaybackState.IDLE
        _activeVoiceSource.value = VoiceSource.NONE
        playSfx(SoundEffect.TAP)
    }

    private fun playAudioFile(file: File): Boolean {
        return try {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    runCatching { playbackParams = PlaybackParams().setSpeed(_speechRate.value) }
                }
                setOnCompletionListener {
                    _playbackState.value = VoicePlaybackState.IDLE
                    it.release()
                    if (mediaPlayer === it) mediaPlayer = null
                }
                setOnErrorListener { player, _, _ ->
                    _playbackState.value = VoicePlaybackState.IDLE
                    player.release()
                    if (mediaPlayer === player) mediaPlayer = null
                    true
                }
                start()
            }
            mediaPlayer = mp
            _playbackState.value = VoicePlaybackState.PLAYING
            true
        } catch (e: Exception) {
            Log.e(VOICE_TAG, "Failed playing cached audio file", e)
            false
        }
    }

    private fun tryPlayRawAudio(audioId: String): Boolean {
        return try {
            val sanitized = audioId.lowercase(Locale.US).replace(Regex("[^a-z0-9_]"), "_")
            val resId = context.resources.getIdentifier(sanitized, "raw", context.packageName)
            if (resId == 0) return false
            val player = MediaPlayer.create(context, resId) ?: return false
            mediaPlayer = player
            player.setOnCompletionListener {
                _playbackState.value = VoicePlaybackState.IDLE
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
            }
            player.start()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun cacheFileFor(audioId: String, text: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .take(8)
            .joinToString("") { "%02x".format(it) }
        val prefix = audioId.lowercase(Locale.US).replace(Regex("[^a-z0-9_]"), "_").take(24).ifBlank { "utt" }
        return File(cacheDir, "${prefix}_${digest}.wav")
    }

    private fun extractSampleRate(mimeType: String, defaultRate: Int): Int {
        val match = Regex("rate=(\\d+)").find(mimeType)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: defaultRate
    }

    private fun wrapPcmAsWav(pcmData: ByteArray, sampleRate: Int, channels: Short = 1, bitsPerSample: Short = 16): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + pcmData.size)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1) // PCM
            putShort(channels)
            putInt(sampleRate)
            putInt(byteRate)
            putShort((channels * bitsPerSample / 8).toShort())
            putShort(bitsPerSample)
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmData.size)
        }.array()
        return header + pcmData
    }

    fun getCachedAudioCount(): Int = cacheDir.listFiles()?.count { it.isFile && it.length() > 128L } ?: 0

    fun playSfx(effect: SoundEffect) {
        if (!soundEnabled) return
        soundIds[effect]?.let { soundPool.play(it, 0.8f, 0.8f, 1, 0, 1f) }
    }

    fun stopPlayback() {
        voiceJob?.cancel()
        voiceJob = null
        try { tts?.stop() } catch (_: Exception) {}
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (_: Exception) {}
        _playbackState.value = VoicePlaybackState.IDLE
    }

    fun release() {
        stopPlayback()
        try {
            tts?.shutdown()
            tts = null
        } catch (_: Exception) {}
        try {
        soundPool.release()
        } catch (_: Exception) {}
    }
}
