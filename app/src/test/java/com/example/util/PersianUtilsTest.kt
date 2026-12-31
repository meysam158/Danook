package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianUtilsTest {
    @Test
    fun streakContinuesOnFollowingCalendarDay() {
        assertEquals(5, calculateNextStreak(4, "2026-12-28", "2026-12-29"))
    }

    @Test
    fun streakDoesNotIncreaseTwiceOnSameDay() {
        assertEquals(4, calculateNextStreak(4, "2026-12-29", "2026-12-29"))
    }

    @Test
    fun streakResetsAfterMissedDay() {
        assertEquals(1, calculateNextStreak(9, "2026-12-27", "2026-12-29"))
    }

    @Test
    fun invalidPreviousDateResetsStreak() {
        assertEquals(1, calculateNextStreak(9, "", "2026-12-29"))
    }

    @Test
    fun replayingCompletedLevelDoesNotGrantCoinsAgain() {
        assertEquals(0, completionCoinReward(alreadyCompleted = true, rewardCoins = 30))
    }

    @Test
    fun firstCompletionGrantsNonNegativeReward() {
        assertEquals(30, completionCoinReward(alreadyCompleted = false, rewardCoins = 30))
        assertEquals(0, completionCoinReward(alreadyCompleted = false, rewardCoins = -10))
    }
}
