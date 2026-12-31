package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DanookDao {
    // Settings
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    // Profiles
    @Query("SELECT * FROM child_profiles ORDER BY createdAt ASC")
    fun observeProfiles(): Flow<List<ChildProfileEntity>>

    @Query("SELECT * FROM child_profiles WHERE id = :profileId")
    fun observeProfile(profileId: Long): Flow<ChildProfileEntity?>

    @Query("SELECT * FROM child_profiles WHERE id = :profileId")
    suspend fun getProfileOnce(profileId: Long): ChildProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ChildProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ChildProfileEntity)

    @Query("DELETE FROM child_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Long)

    @Query("SELECT * FROM child_profiles ORDER BY createdAt ASC")
    suspend fun getProfilesOnce(): List<ChildProfileEntity>

    // Parent-gated profile/data deletion: every child-owned table is cleared
    // explicitly (no foreign-key cascades exist in schema v2).
    @Query("DELETE FROM level_progress WHERE profileId = :profileId")
    suspend fun deleteLevelProgressByProfile(profileId: Long)

    @Query("DELETE FROM room_item_purchases WHERE profileId = :profileId")
    suspend fun deletePurchasedItemsByProfile(profileId: Long)

    @Query("DELETE FROM earned_badges WHERE profileId = :profileId")
    suspend fun deleteBadgesByProfile(profileId: Long)

    @Query("DELETE FROM daily_missions WHERE profileId = :profileId")
    suspend fun deleteDailyMissionsByProfile(profileId: Long)

    // Level Progress
    @Query("SELECT * FROM level_progress WHERE profileId = :profileId")
    fun observeLevelProgress(profileId: Long): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE profileId = :profileId AND levelId = :levelId")
    suspend fun getLevelProgressOnce(profileId: Long, levelId: String): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelProgress(progress: LevelProgressEntity)

    // Room Items
    @Query("SELECT * FROM room_item_purchases WHERE profileId = :profileId")
    fun observePurchasedItems(profileId: Long): Flow<List<RoomItemPurchaseEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPurchasedItem(item: RoomItemPurchaseEntity)

    // Badges
    @Query("SELECT * FROM earned_badges WHERE profileId = :profileId")
    fun observeBadges(profileId: Long): Flow<List<EarnedBadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: EarnedBadgeEntity)

    // Daily Missions
    @Query("SELECT * FROM daily_missions WHERE profileId = :profileId AND dayKey = :dayKey")
    fun observeDailyMissions(profileId: Long, dayKey: String): Flow<List<DailyMissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyMission(mission: DailyMissionEntity)
}
