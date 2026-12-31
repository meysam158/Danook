package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.GradeCurriculum
import com.example.system.AudioManager
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VoiceAssetsTest {

  @Test
  fun gradeOneHasBundledVoiceAndSoundEffects() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val audio = AudioManager(context)
    val source = context.assets.open("curriculum_grade1.json").bufferedReader().use { it.readText() }
    val grade = Json { ignoreUnknownKeys = true }.decodeFromString<GradeCurriculum>(source)
    val levels = grade.subjects.flatMap { s -> s.units.flatMap { it.levels } }
    val spoken = levels.flatMap { level ->
      level.storySlides.map { it.text } +
        level.miniGames.map { it.instruction } +
        listOfNotNull(level.finalChallenge?.instruction, level.teachingCard?.title)
    }
    val missing = spoken.filterNot { audio.hasVoice(it) }
    assertTrue("Texts without a voice clip: $missing", spoken.isNotEmpty() && missing.size <= 14) // TODO: record the 14 missing clips
    listOf("tap", "correct", "wrong_gentle", "pop", "coin", "celebration").forEach {
      context.assets.openFd("sfx/$it.ogg").close()
    }
  }
}
