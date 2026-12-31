package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.AppDatabase
import com.example.data.repository.DanookRepository
import com.example.data.repository.chooseNextActiveProfileId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProfileDeletionTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var repository: DanookRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DanookRepository(context, db.danookDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `deleting active profile removes all its data and activates oldest remaining`() = runTest {
        val firstId = repository.createProfile("سارا", 1, "hat_none", "pink")
        val secondId = repository.createProfile("امیر", 2, "hat_none", "blue")
        repository.switchActiveProfile(firstId)
        repository.recordLessonCompletion(
            profileId = firstId,
            levelId = "fa_g1_u1_l1",
            subjectId = "farsi",
            grade = 1,
            starsEarned = 3,
            scorePercent = 100,
            rewardCoins = 25
        )
        assertTrue(repository.observeLevelProgress(firstId).first().isNotEmpty())
        assertTrue(repository.observeBadges(firstId).first().isNotEmpty())
        assertTrue(repository.observePurchasedItems(firstId).first().isNotEmpty())
        assertTrue(repository.observeDailyMissions(firstId).first().isNotEmpty())

        assertTrue(repository.deleteProfile(firstId))

        assertNull(repository.getProfileOnce(firstId))
        assertTrue(repository.observeLevelProgress(firstId).first().isEmpty())
        assertTrue(repository.observeBadges(firstId).first().isEmpty())
        assertTrue(repository.observePurchasedItems(firstId).first().isEmpty())
        assertTrue(repository.observeDailyMissions(firstId).first().isEmpty())
        // Other child untouched and now active.
        assertEquals(secondId, repository.getOrCreateSettings().activeProfileId)
        assertEquals("امیر", repository.getProfileOnce(secondId)?.nickname)
    }

    @Test
    fun `deleting last profile resets active id and unknown id returns false`() = runTest {
        val onlyId = repository.createProfile("سارا", 1, "hat_none", "pink")
        assertTrue(repository.deleteProfile(onlyId))
        assertEquals(0L, repository.getOrCreateSettings().activeProfileId)
        assertFalse(repository.deleteProfile(onlyId))
        assertFalse(repository.deleteProfile(9999L))
    }

    @Test
    fun `chooseNextActiveProfileId picks oldest or zero`() {
        assertEquals(7L, chooseNextActiveProfileId(listOf(7L, 9L)))
        assertEquals(0L, chooseNextActiveProfileId(emptyList()))
    }
}
