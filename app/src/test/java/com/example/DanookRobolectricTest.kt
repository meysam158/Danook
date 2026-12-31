package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.AppDatabase
import com.example.data.repository.DanookRepository
import com.example.ui.games.MiniGameType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DanookRobolectricTest {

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
    fun `app name matches danook in persian`() {
        assertEquals("دانوک", context.getString(R.string.app_name))
    }

    @Test
    fun `all six curriculums load and grade 1 includes all 18 playable game engines`() {
        val curriculums = repository.loadAllCurriculums()
        assertEquals(6, curriculums.size)

        val grade1 = curriculums.first { it.grade == 1 }
        val farsi = grade1.subjects.first { it.id == "farsi" }
        val math = grade1.subjects.first { it.id == "math" }

        val farsiPlayable = farsi.units.first { it.unitNumber == 1 }.levels.filter { it.isPlayable }
        val mathPlayable = math.units.first { it.unitNumber == 1 }.levels.filter { it.isPlayable }
        assertEquals(4, farsiPlayable.size)
        assertEquals(4, mathPlayable.size)

        val usedTypes = (farsiPlayable + mathPlayable).flatMap { level ->
            val gameTypes = level.miniGames.map { MiniGameType.fromConfigType(it.type) }
            val finalType = level.finalChallenge?.let { listOf(MiniGameType.fromConfigType(it.type)) }.orEmpty()
            gameTypes + finalType
        }.toSet()

        val expectedPlayable = MiniGameType.entries.toSet() - setOf(MiniGameType.LAB_SIM, MiniGameType.TIMELINE_MAP, MiniGameType.UNSUPPORTED)
        assertEquals(
            "All 18 playable mini-game engines should appear in Grade 1",
            expectedPlayable,
            usedTypes
        )

        // Verify transparent sourceRef attribution on unverified items in Grade 1
        grade1.subjects.forEach { subject ->
            if (subject.status == "needs_review") {
                assertFalse("Subject ${subject.id} needs_review must include sourceRef", subject.sourceRef.isNullOrBlank())
            }
            subject.units.forEach { unit ->
                if (unit.status == "needs_review" && subject.status != "needs_review") {
                    assertFalse("Unit ${unit.id} needs_review must include sourceRef", unit.sourceRef.isNullOrBlank())
                }
            }
        }
    }

    @Test
    fun `room v2 profile creation lesson progression daily reward and shop flow work`() = runTest {
        val profileId = repository.createProfile(
            nickname = "سارا",
            grade = 1,
            accessoryId = "hat_none",
            accessoryColorId = "pink"
        )
        assertTrue(profileId > 0L)

        val initial = repository.observeProfile(profileId).first()
        assertNotNull(initial)
        assertEquals("سارا", initial!!.nickname)
        assertEquals(50, initial.coins)
        assertEquals(0, initial.xp)
        assertEquals(1, initial.studentLevel)

        // Default daily missions seeded
        val missions = repository.observeDailyMissions(profileId).first()
        assertEquals(3, missions.size)

        // Complete a 3-star lesson
        repository.recordLessonCompletion(
            profileId = profileId,
            levelId = "fa_g1_u1_l1",
            subjectId = "farsi",
            grade = 1,
            starsEarned = 3,
            scorePercent = 100,
            rewardCoins = 25
        )
        val afterLesson = repository.observeProfile(profileId).first()!!
        assertEquals(75, afterLesson.coins)
        assertEquals(3, afterLesson.totalStars)
        assertEquals(70, afterLesson.xp) // 25 + 3*15
        assertEquals(1, afterLesson.weeklyLessonsCount)

        val badges = repository.observeBadges(profileId).first().map { it.badgeId }.toSet()
        assertTrue("first_lesson" in badges)
        assertTrue("three_star_hero" in badges)

        // Daily reward granted once per day
        assertTrue(repository.claimDailyReward(profileId))
        assertFalse(repository.claimDailyReward(profileId))
        val afterDaily = repository.observeProfile(profileId).first()!!
        assertEquals(90, afterDaily.coins)
        assertEquals(85, afterDaily.xp)

        // Practice bonus pushes student to Level 2 (xp >= 100)
        repository.awardPracticeBonus(profileId, coinsBonus = 10, xpBonus = 20)
        val afterPractice = repository.observeProfile(profileId).first()!!
        assertEquals(100, afterPractice.coins)
        assertEquals(105, afterPractice.xp)
        assertEquals(2, afterPractice.studentLevel)

        // Buy & equip a paid room item (wizard hat costs 45)
        assertTrue(repository.purchaseAndEquipRoomItem(profileId, "wizard"))
        val afterBuy = repository.observeProfile(profileId).first()!!
        assertEquals(55, afterBuy.coins)
        assertEquals("wizard", afterBuy.accessoryId)
    }
}
