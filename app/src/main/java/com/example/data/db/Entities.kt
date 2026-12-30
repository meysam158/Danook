package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nickname: String,
    val grade: Int = 1,
    val accessoryId: String = "crown",
    val accessoryColorId: String = "yellow",
    val equippedGlassesId: String = "none",
    val equippedScarfId: String = "none",
    val equippedRoomBgId: String = "bg_sunny",
    val equippedToyId: String = "none",
    val coins: Int = 40,
    val totalStars: Int = 0,
    val xp: Int = 0,
    val studentLevel: Int = 1,
    val currentStreak: Int = 1,
    val lastActiveDay: String = "",
    val lastDailyRewardDay: String = "",
    val lessonsCompletedToday: Int = 0,
    val weeklyLessonsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "level_progress",
    primaryKeys = ["profileId", "levelId"]
)
data class LevelProgressEntity(
    val profileId: Long,
    val levelId: String,
    val subjectId: String,
    val grade: Int,
    val stars: Int,
    val bestScorePercent: Int,
    val completedCount: Int,
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "room_item_purchases",
    primaryKeys = ["profileId", "itemId"]
)
data class RoomItemPurchaseEntity(
    val profileId: Long,
    val itemId: String,
    val purchasedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "earned_badges",
    primaryKeys = ["profileId", "badgeId"]
)
data class EarnedBadgeEntity(
    val profileId: Long,
    val badgeId: String,
    val earnedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_missions",
    primaryKeys = ["profileId", "dayKey", "missionId"]
)
data class DailyMissionEntity(
    val profileId: Long,
    val dayKey: String,
    val missionId: String,
    val progress: Int,
    val target: Int,
    val rewardCoins: Int,
    val claimed: Boolean = false
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val activeProfileId: Long = 0L,
    val soundEnabled: Boolean = true,
    val neuralVoiceEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val effectsEnabled: Boolean = true,
    val dailyLimitMinutes: Int = 20, // 0 = no limit
    val isVipUnlocked: Boolean = false,
    val selectedBillingStore: String = "cafebazaar"
)
