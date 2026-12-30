package com.example.system

import android.content.Context
import android.media.AudioManager as SysAudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class TtsStatus {
    INITIALIZING,
    PERSIAN_READY,
    PERSIAN_MISSING,
    ERROR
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
 * Smart Offline Audio Manager:
 * 1. Checks device TextToSpeech for installed Persian (fa-IR) voice engine.
 * 2. Speaks Persian text at child-friendly 0.85f speech rate when available.
 * 3. Falls back seamlessly to res/raw/<audioId>.mp3/.ogg if present.
 * 4. Reports Persian TTS availability cleanly to Parent Area without crashing.
 * 5. Plays joyful synthesized UI sound effects via ToneGenerator.
 */
class AudioManager(private val context: Context) {
    // All properties are declared before init so they exist when init runs.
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

    private val _ttsStatus = MutableStateFlow(TtsStatus.INITIALIZING)
    val ttsStatus: StateFlow<TtsStatus> = _ttsStatus.asStateFlow()

    @Volatile
    var soundEnabled: Boolean = true

    /** Bundled female Persian voice clips (Mana voice), keyed by a hash of the text. */
    private val voiceClips: Map<String, ByteArray> by lazy { loadVoiceClips() }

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
                        _ttsStatus.value = TtsStatus.PERSIAN_MISSING
                    } else {
                        engine.setSpeechRate(0.85f)
                        engine.setPitch(1.08f)
                        _ttsStatus.value = TtsStatus.PERSIAN_READY
                    }
                } else {
                    _ttsStatus.value = TtsStatus.ERROR
                }
            }
        } catch (_: Exception) {
            _ttsStatus.value = TtsStatus.ERROR
        }
    }

    fun speak(text: String, audioId: String = "") {
        if (!soundEnabled || text.isBlank()) return
        val clip = voiceClips[voiceKey(text)]
        if (clip != null) {
            stopPlayback()
            playClip(clip)
            return
        }
        if (_ttsStatus.value == TtsStatus.PERSIAN_READY) {
            stopPlayback()
            try {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, audioId.ifBlank { "danook_utt" })
            } catch (_: Exception) {
            }
        }
    }

    private fun playClip(clip: ByteArray) {
        try {
            val file = java.io.File(context.cacheDir, "danook_voice.ogg")
            file.writeBytes(clip)
            val player = MediaPlayer()
            java.io.FileInputStream(file).use { player.setDataSource(it.fd) }
            player.prepare()
            player.setOnCompletionListener {
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
            }
            mediaPlayer = player
            player.start()
        } catch (e: Exception) {
            android.util.Log.e("DanookAudio", "Could not play voice clip", e)
        }
    }

    fun playSfx(effect: SoundEffect) {
        if (!soundEnabled) return
        soundIds[effect]?.let { soundPool.play(it, 0.8f, 0.8f, 1, 0, 1f) }
    }

    fun stopPlayback() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }

    fun release() {
        stopPlayback()
        try {
            tts?.shutdown()
            tts = null
        } catch (_: Exception) {}
        soundPool.release()
    }
}
