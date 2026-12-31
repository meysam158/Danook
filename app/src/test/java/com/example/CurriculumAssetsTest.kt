package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.GradeCurriculum
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CurriculumAssetsTest {

  @Test
  fun allGradeCurriculumAssetsDecodeAndHaveUniquePlayableLessons() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val json = Json { ignoreUnknownKeys = true }
    val lessonIds = mutableSetOf<String>()
    var playableCount = 0

    (1..6).forEach { grade ->
      val source = context.assets.open("curriculum_grade${grade}.json")
        .bufferedReader(Charsets.UTF_8)
        .use { it.readText() }
      val curriculum = json.decodeFromString<GradeCurriculum>(source)

      assertEquals("Unexpected grade in curriculum asset", grade, curriculum.grade)
      assertTrue("Grade $grade should have subjects", curriculum.subjects.isNotEmpty())

      curriculum.subjects.forEach { subject ->
        subject.units.forEach { unit ->
          unit.levels.forEach { level ->
            assertTrue("Duplicate lesson id: ${level.id}", lessonIds.add(level.id))
            if (level.isPlayable) {
              playableCount++
              assertTrue("Playable lesson ${level.id} needs a mini-game", level.miniGames.isNotEmpty())
              level.miniGames.filter { it.type == "tap_correct" }.forEach { game ->
                assertEquals(
                  "tap_correct must have exactly one correct option in ${level.id}",
                  1,
                  game.options.count { it.isCorrect }
                )
              }
              level.finalChallenge?.takeIf { it.type == "tap_correct" }?.let { game ->
                assertEquals(
                  "final tap_correct must have exactly one correct option in ${level.id}",
                  1,
                  game.options.count { it.isCorrect }
                )
              }
            }
          }
        }
      }
    }

    assertEquals("Expected the current six-grade playable lesson bank", 297, playableCount)
  }
}
