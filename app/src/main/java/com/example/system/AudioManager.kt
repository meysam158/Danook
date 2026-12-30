package com.example.system

import android.content.Context
import android.media.AudioManager as SysAudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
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
    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var toneGenerator: ToneGenerator? = null

    private val _ttsStatus = MutableStateFlow(TtsStatus.INITIALIZING)
    val ttsStatus: StateFlow<TtsStatus> = _ttsStatus.asStateFlow()

    @Volatile
    var soundEnabled: Boolean = true

    init {
        initToneGenerator()
        initTts()
        extractVoice()
    }

    private val voiceDir = java.io.File(context.cacheDir, "voice_v1")

    /** Unpacks the bundled female Persian voice clips (Mana voice) once. */
    private fun extractVoice() {
        Thread {
            try {
                voiceDir.mkdirs()
                java.util.zip.ZipInputStream(context.assets.open("voice_fa.zip")).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        val name = java.io.File(entry.name).name
                        val target = java.io.File(voiceDir, name)
                        if (target.exists()) continue
                        val part = java.io.File(voiceDir, "$name.part")
                        part.outputStream().use { zip.copyTo(it) }
                        part.renameTo(target)
                    }
                }
            } catch (_: Exception) {
                // Device TTS stays as fallback
            }
        }.start()
    }

    private fun tryPlayVoice(text: String): Boolean {
        return try {
            val key = java.security.MessageDigest.getInstance("SHA-1")
                .digest(text.trim().toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(Locale.US, it) }
                .take(16)
            val file = java.io.File(voiceDir, "$key.ogg")
            if (!file.exists()) return false
            val player = MediaPlayer()
            player.setDataSource(file.path)
            player.prepare()
            mediaPlayer = player
            player.setOnCompletionListener {
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
            }
            player.start()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun initToneGenerator() {
        try {
            toneGenerator = ToneGenerator(SysAudioManager.STREAM_MUSIC, 65)
        } catch (_: Exception) {
            toneGenerator = null
        }
    }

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
        if (!soundEnabled) return
        stopPlayback()

        // First try matching raw audio file if audioId is provided
        if (audioId.isNotBlank() && tryPlayRawAudio(audioId)) {
            return
        }

        if (tryPlayVoice(text)) {
            return
        }

        // Next try Persian TTS if installed
        if (_ttsStatus.value == TtsStatus.PERSIAN_READY) {
            try {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, audioId.ifBlank { "danook_utt" })
                return
            } catch (_: Exception) {
                // Gracefully swallow
            }
        }

        // Gentle chime cue if neither TTS nor raw audio is available
        playSfx(SoundEffect.TAP)
    }

    private fun tryPlayRawAudio(audioId: String): Boolean {
        return try {
            val sanitized = audioId.lowercase(Locale.US).replace(Regex("[^a-z0-9_]"), "_")
            val resId = context.resources.getIdentifier(sanitized, "raw", context.packageName)
            if (resId == 0) return false
            val player = MediaPlayer.create(context, resId) ?: return false
            mediaPlayer = player
            player.setOnCompletionListener {
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
            }
            player.start()
            true
        } catch (_: Exception) {
            false
        }
    }

    fun playSfx(effect: SoundEffect) {
        if (!soundEnabled) return
        val tg = toneGenerator ?: return
        try {
            when (effect) {
                SoundEffect.TAP -> tg.startTone(ToneGenerator.TONE_PROP_BEEP, 45)
                SoundEffect.CORRECT -> tg.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                SoundEffect.WRONG_GENTLE -> tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 100)
                SoundEffect.POP -> tg.startTone(ToneGenerator.TONE_CDMA_PIP, 60)
                SoundEffect.COIN -> tg.startTone(ToneGenerator.TONE_DTMF_9, 75)
                SoundEffect.CELEBRATION -> tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260)
            }
        } catch (_: Exception) {
            // Device may mute ToneGenerator safely
        }
    }

    fun stopPlayback() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (_: Exception) {}
    }

    fun release() {
        stopPlayback()
        try {
            tts?.shutdown()
            tts = null
        } catch (_: Exception) {}
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (_: Exception) {}
    }
}
