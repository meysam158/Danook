package com.example.data.repository

import android.content.Context
import com.example.data.db.AppSettingsEntity
import com.example.data.db.ChildProfileEntity
import com.example.data.db.DanookDao
import com.example.data.db.DailyMissionEntity
import com.example.data.db.EarnedBadgeEntity
import com.example.data.db.LevelProgressEntity
import com.example.data.db.RoomItemPurchaseEntity
import com.example.data.model.DanookCatalog
import com.example.data.model.GradeCurriculum
import com.example.util.currentDayKey
import com.example.util.calculateNextStreak
import com.example.util.completionCoinReward
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

class DanookRepository(
    private val context: Context,
    private val dao: DanookDao
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val cachedCurriculums = mutableMapOf<Int, GradeCurriculum>()

    fun observeSettings(): Flow<AppSettingsEntity?> = dao.observeSettings()
    fun observeProfiles(): Flow<List<ChildProfileEntity>> = dao.observeProfiles()
    fun observeProfile(profileId: Long): Flow<ChildProfileEntity?> = dao.observeProfile(profileId)
    fun observeLevelProgress(profileId: Long): Flow<List<LevelProgressEntity>> = dao.observeLevelProgress(profileId)
    fun observePurchasedItems(profileId: Long): Flow<List<RoomItemPurchaseEntity>> = dao.observePurchasedItems(profileId)
    fun observeBadges(profileId: Long): Flow<List<EarnedBadgeEntity>> = dao.observeBadges(profileId)
    fun observeDailyMissions(profileId: Long): Flow<List<DailyMissionEntity>> =
        dao.observeDailyMissions(profileId, currentDayKey())

    suspend fun getOrCreateSettings(): AppSettingsEntity {
        val current = dao.getSettingsOnce()
        if (current != null) return current
        val defaults = AppSettingsEntity()
        dao.upsertSettings(defaults)
        return defaults
    }

    suspend fun updateSettings(settings: AppSettingsEntity) {
        dao.upsertSettings(settings)
    }

    suspend fun createProfile(
        nickname: String,
        grade: Int,
        accessoryId: String,
        accessoryColorId: String
    ): Long {
        val today = currentDayKey()
        val id = dao.insertProfile(
            ChildProfileEntity(
                nickname = nickname.trim().ifEmpty { "قهرمان کوچولو" },
                grade = grade.coerceIn(1, 6),
                accessoryId = accessoryId,
                accessoryColorId = accessoryColorId,
                coins = 50,
                currentStreak = 1,
                lastActiveDay = today
            )
        )
        // Grant default free room items
        DanookCatalog.roomItems.filter { it.isDefaultFree }.forEach { item ->
            dao.insertPurchasedItem(RoomItemPurchaseEntity(profileId = id, itemId = item.id))
        }
        // Seed today's missions
        ensureDailyMissions(id)
        val settings = getOrCreateSettings()
        dao.upsertSettings(settings.copy(activeProfileId = id))
        return id
    }

    suspend fun switchActiveProfile(profileId: Long) {
        val settings = getOrCreateSettings()
        dao.upsertSettings(settings.copy(activeProfileId = profileId))
        ensureDailyMissions(profileId)
    }

    suspend fun getProfileOnce(profileId: Long): ChildProfileEntity? = dao.getProfileOnce(profileId)

    suspend fun updateProfile(profile: ChildProfileEntity) {
        dao.updateProfile(profile)
    }

    /**
     * Parent-gated deletion of one child profile and ALL of its local data
     * (progress, room items, badges, daily missions). Irreversible.
     * If the deleted profile was active, the oldest remaining profile becomes
     * active; if none remain, activeProfileId resets to 0 (onboarding).
     * Returns false when the profile does not exist.
     */
    suspend fun deleteProfile(profileId: Long): Boolean {
        if (dao.getProfileOnce(profileId) == null) return false
        dao.deleteLevelProgressByProfile(profileId)
        dao.deletePurchasedItemsByProfile(profileId)
        dao.deleteBadgesByProfile(profileId)
        dao.deleteDailyMissionsByProfile(profileId)
        dao.deleteProfileById(profileId)
        val settings = getOrCreateSettings()
        if (settings.activeProfileId == profileId) {
            val remainingIds = dao.getProfilesOnce().map { it.id }
            val nextActiveId = chooseNextActiveProfileId(remainingIds)
            dao.upsertSettings(settings.copy(activeProfileId = nextActiveId))
            if (nextActiveId > 0L) ensureDailyMissions(nextActiveId)
        }
        return true
    }

    suspend fun ensureDailyMissions(profileId: Long) {
        val today = currentDayKey()
        val existing = dao.observeDailyMissions(profileId, today).first()
        if (existing.isEmpty()) {
            dao.upsertDailyMission(
                DailyMissionEntity(
                    profileId = profileId,
                    dayKey = today,
                    missionId = "finish_1_lesson",
                    progress = 0,
                    target = 1,
                    rewardCoins = 20
                )
            )
            dao.upsertDailyMission(
                DailyMissionEntity(
                    profileId = profileId,
                    dayKey = today,
                    missionId = "earn_3_stars",
                    progress = 0,
                    target = 3,
                    rewardCoins = 30
                )
            )
            dao.upsertDailyMission(
                DailyMissionEntity(
                    profileId = profileId,
                    dayKey = today,
                    missionId = "visit_room",
                    progress = 0,
                    target = 1,
                    rewardCoins = 10
                )
            )
        }
    }

    suspend fun recordLessonCompletion(
        profileId: Long,
        levelId: String,
        subjectId: String,
        grade: Int,
        starsEarned: Int,
        scorePercent: Int,
        rewardCoins: Int
    ) {
        val prev = dao.getLevelProgressOnce(profileId, levelId)
        val bestStars = maxOf(prev?.stars ?: 0, starsEarned.coerceIn(1, 3))
        val bestScore = maxOf(prev?.bestScorePercent ?: 0, scorePercent)
        val starDiff = (bestStars - (prev?.stars ?: 0)).coerceAtLeast(0)

        dao.upsertLevelProgress(
            LevelProgressEntity(
                profileId = profileId,
                levelId = levelId,
                subjectId = subjectId,
                grade = grade,
                stars = bestStars,
                bestScorePercent = bestScore.coerceIn(0, 100),
                completedCount = (prev?.completedCount ?: 0) + 1
            )
        )

        val profile = dao.getProfileOnce(profileId) ?: return
        val today = currentDayKey()
        val newStreak = calculateNextStreak(profile.currentStreak, profile.lastActiveDay, today)
        val earnedXp = 25 + starsEarned * 15
        val newXp = profile.xp + earnedXp
        val newLevel = 1 + (newXp / 100)
        val newCoins = profile.coins + completionCoinReward(prev != null, rewardCoins)
        val newTotalStars = profile.totalStars + starDiff

        dao.updateProfile(
            profile.copy(
                coins = newCoins,
                totalStars = newTotalStars,
                xp = newXp,
                studentLevel = newLevel,
                currentStreak = newStreak,
                lastActiveDay = today,
                lessonsCompletedToday = if (profile.lastActiveDay == today) profile.lessonsCompletedToday + 1 else 1,
                weeklyLessonsCount = profile.weeklyLessonsCount + 1
            )
        )

        // Update daily missions
        val missions = dao.observeDailyMissions(profileId, today).first()
        missions.forEach { m ->
            when (m.missionId) {
                "finish_1_lesson" -> if (m.progress < m.target) {
                    dao.upsertDailyMission(m.copy(progress = (m.progress + 1).coerceAtMost(m.target)))
                }
                "earn_3_stars" -> if (m.progress < m.target) {
                    dao.upsertDailyMission(m.copy(progress = (m.progress + starsEarned).coerceAtMost(m.target)))
                }
            }
        }

        // Award badges
        dao.insertBadge(EarnedBadgeEntity(profileId, "first_lesson"))
        if (starsEarned >= 3) {
            dao.insertBadge(EarnedBadgeEntity(profileId, "three_star_hero"))
        }
        if (newCoins >= 100) {
            dao.insertBadge(EarnedBadgeEntity(profileId, "coin_collector"))
        }

        val allProgress = dao.observeLevelProgress(profileId).first()
        val farsiDone = allProgress.count { it.subjectId == "farsi" && it.stars > 0 }
        val mathDone = allProgress.count { it.subjectId == "math" && it.stars > 0 }
        if (farsiDone >= 3) dao.insertBadge(EarnedBadgeEntity(profileId, "farsi_starter"))
        if (mathDone >= 3) dao.insertBadge(EarnedBadgeEntity(profileId, "math_starter"))
    }

    suspend fun claimMissionReward(profileId: Long, missionId: String) {
        val today = currentDayKey()
        val missions = dao.observeDailyMissions(profileId, today).first()
        val mission = missions.firstOrNull { it.missionId == missionId } ?: return
        if (!mission.claimed && mission.progress >= mission.target) {
            dao.upsertDailyMission(mission.copy(claimed = true))
            val profile = dao.getProfileOnce(profileId) ?: return
            dao.updateProfile(profile.copy(coins = profile.coins + mission.rewardCoins))
            dao.insertBadge(EarnedBadgeEntity(profileId, "daily_explorer"))
        }
    }

    suspend fun markRoomVisited(profileId: Long) {
        ensureDailyMissions(profileId)
        val today = currentDayKey()
        val missions = dao.observeDailyMissions(profileId, today).first()
        val m = missions.firstOrNull { it.missionId == "visit_room" } ?: return
        if (m.progress < m.target) {
            dao.upsertDailyMission(m.copy(progress = m.target))
        }
    }

    suspend fun awardPracticeBonus(profileId: Long, coinsBonus: Int = 10, xpBonus: Int = 20) {
        val profile = dao.getProfileOnce(profileId) ?: return
        val newXp = profile.xp + xpBonus
        dao.updateProfile(
            profile.copy(
                coins = profile.coins + coinsBonus,
                xp = newXp,
                studentLevel = 1 + (newXp / 100)
            )
        )
    }

    suspend fun claimDailyReward(profileId: Long): Boolean {
        val today = currentDayKey()
        val profile = dao.getProfileOnce(profileId) ?: return false
        if (profile.lastDailyRewardDay == today) return false
        val newXp = profile.xp + 15
        dao.updateProfile(
            profile.copy(
                coins = profile.coins + 15,
                xp = newXp,
                studentLevel = 1 + (newXp / 100),
                lastDailyRewardDay = today
            )
        )
        return true
    }

    suspend fun purchaseAndEquipRoomItem(profileId: Long, itemId: String): Boolean {
        val item = DanookCatalog.roomItems.firstOrNull { it.id == itemId } ?: return false
        val profile = dao.getProfileOnce(profileId) ?: return false
        val purchased = dao.observePurchasedItems(profileId).first().any { it.itemId == itemId }

        if (!purchased) {
            if (profile.coins < item.price) return false
            dao.insertPurchasedItem(RoomItemPurchaseEntity(profileId, itemId))
            dao.updateProfile(applyEquippedItem(profile.copy(coins = profile.coins - item.price), item.category, itemId))
            dao.insertBadge(EarnedBadgeEntity(profileId, "room_decorator"))
        } else {
            dao.updateProfile(applyEquippedItem(profile, item.category, itemId))
        }
        return true
    }

    private fun applyEquippedItem(
        profile: ChildProfileEntity,
        category: String,
        itemId: String
    ): ChildProfileEntity = when (category) {
        "hat" -> profile.copy(accessoryId = itemId)
        "glasses" -> profile.copy(equippedGlassesId = itemId)
        "scarf" -> profile.copy(equippedScarfId = itemId)
        "bg" -> profile.copy(equippedRoomBgId = itemId)
        "toy" -> profile.copy(equippedToyId = itemId)
        else -> profile
    }

    fun loadCurriculum(grade: Int): GradeCurriculum {
        val g = grade.coerceIn(1, 6)
        cachedCurriculums[g]?.let { return it }
        val fileName = "curriculum_grade$g.json"
        return try {
            val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = json.decodeFromString<GradeCurriculum>(raw)
            cachedCurriculums[g] = parsed
            parsed
        } catch (e: Exception) {
            GradeCurriculum(
                grade = g,
                title = "پایه $g",
                landTitle = "سرزمین $g",
                status = "coming_soon",
                subjects = emptyList()
            )
        }
    }

    fun loadAllCurriculums(): List<GradeCurriculum> = (1..6).map { loadCurriculum(it) }
}

/** Oldest remaining profile (list is createdAt-ordered), or 0 when none remain. */
internal fun chooseNextActiveProfileId(remainingProfileIds: List<Long>): Long =
    remainingProfileIds.firstOrNull() ?: 0L
