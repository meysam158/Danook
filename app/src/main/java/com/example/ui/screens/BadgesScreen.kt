package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.db.ChildProfileEntity
import com.example.data.db.DailyMissionEntity
import com.example.data.db.EarnedBadgeEntity
import com.example.data.db.LevelProgressEntity
import com.example.data.model.DanookCatalog
import com.example.ui.components.MediaSlot
import com.example.ui.components.StatPill
import com.example.ui.components.TactileButton
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenDark
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SoftBorder
import com.example.util.currentDayKey
import com.example.util.toPersianDigits

@Composable
fun BadgesScreen(
    profile: ChildProfileEntity?,
    levelProgress: List<LevelProgressEntity>,
    earnedBadges: List<EarnedBadgeEntity>,
    dailyMissions: List<DailyMissionEntity>,
    onClaimMission: (String) -> Unit,
    onClaimDailyReward: () -> Unit
) {
    val earnedIds = remember(earnedBadges) { earnedBadges.map { it.badgeId }.toSet() }
    val today = remember { currentDayKey() }
    val canClaimDaily = profile != null && profile.lastDailyRewardDay != today

    val xp = profile?.xp ?: 0
    val studentLevel = profile?.studentLevel ?: 1
    val xpInCurrentLevel = xp % 100

    val farsiPct = ((levelProgress.count { it.subjectId == "farsi" && it.stars > 0 } / 4f) * 100).toInt().coerceAtMost(100)
    val mathPct = ((levelProgress.count { it.subjectId == "math" && it.stars > 0 } / 4f) * 100).toInt().coerceAtMost(100)
    val weeklyDone = profile?.weeklyLessonsCount ?: 0
    val weeklyTarget = 5

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("افتخارات و پیشرفت", style = MaterialTheme.typography.headlineLarge, color = DanookPurple)
                StatPill(value = profile?.totalStars ?: 0, iconColor = DanookPink, isCoin = false)
            }
        }

        // Student Level & XP Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.5.dp, DanookPurple),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "سطح دانش‌آموز: ${studentLevel.toPersianDigits()}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DanookPurple
                        )
                        Text(
                            "${xp.toPersianDigits()} امتیاز تجربه (XP)",
                            style = MaterialTheme.typography.labelLarge,
                            color = DanookPink
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(8.dp)).background(SoftBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((xpInCurrentLevel / 100f).coerceAtLeast(0.05f))
                                .height(14.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DanookPurple)
                        )
                    }
                    Text(
                        "${(100 - xpInCurrentLevel).toPersianDigits()} امتیاز تا سطح بعدی!",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
            }
        }

        // Daily Learning Reward Card
        if (canClaimDaily) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = DanookYellowSoft,
                    border = BorderStroke(2.5.dp, DanookYellowDark)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = DanookOrange, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("هدیه امروز آماده‌ست!", style = MaterialTheme.typography.titleSmall, color = InkDark)
                                Text("۱۵ سکه + ۱۵ امتیاز XP", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                            }
                        }
                        TactileButton(
                            onClick = onClaimDailyReward,
                            backgroundColor = DanookGreen,
                            borderColor = DanookGreenDark,
                            minHeight = 48.dp,
                            testTag = "claim_daily_reward_btn"
                        ) {
                            Text("دریافت", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Subject Mastery Dashboard + Weekly Goal
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تسلط بر درس‌ها", style = MaterialTheme.typography.titleMedium, color = InkDark)
                    MasteryBar("فارسی اول", farsiPct, DanookPink)
                    MasteryBar("ریاضی اول", mathPct, DanookTurquoise)
                    MasteryBar("هدف هفتگی (${weeklyDone.toPersianDigits()}/${weeklyTarget.toPersianDigits()} درس)", ((weeklyDone / weeklyTarget.toFloat()) * 100).toInt().coerceAtMost(100), DanookGreen)
                }
            }
        }

        // Streak banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = DanookYellowSoft,
                border = BorderStroke(2.dp, DanookOrange)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        contentDescription = "روزهای پیاپی",
                        tint = DanookOrange,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "زنجیره تلاش: ${(profile?.currentStreak ?: 1).toPersianDigits()} روز پیاپی",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark
                    )
                }
            }
        }

        // Daily Missions
        item {
            Text("ماموریت‌های امروز", style = MaterialTheme.typography.headlineMedium, color = DanookTurquoise)
        }
        items(dailyMissions, key = { it.missionId }) { mission ->
            val title = when (mission.missionId) {
                "finish_1_lesson" -> "یک درس کامل را تمام کن"
                "earn_3_stars" -> "۳ ستاره در بازی‌ها بگیر"
                "visit_room" -> "به اتاق دانوک سر بزن"
                else -> "ماموریت روزانه"
            }
            val ratio = (mission.progress.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f)
            val isReady = mission.progress >= mission.target && !mission.claimed

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(2.dp, if (isReady) DanookGreen else SoftBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = InkDark)
                        Text(
                            "+${mission.rewardCoins.toPersianDigits()} سکه",
                            style = MaterialTheme.typography.labelLarge,
                            color = DanookOrange
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(8.dp)).background(SoftBorder)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(ratio).height(12.dp).clip(RoundedCornerShape(8.dp)).background(DanookTurquoise)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${mission.progress.toPersianDigits()} از ${mission.target.toPersianDigits()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                        if (mission.claimed) {
                            Text("دریافت شد ✓", style = MaterialTheme.typography.labelMedium, color = DanookGreenDark)
                        } else if (isReady) {
                            TactileButton(
                                onClick = { onClaimMission(mission.missionId) },
                                backgroundColor = DanookGreen,
                                borderColor = DanookGreenDark,
                                minHeight = 48.dp,
                                testTag = "claim_mission_${mission.missionId}"
                            ) {
                                Text("دریافت جایزه", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Trophy Shelf
        item {
            Spacer(Modifier.height(6.dp))
            Text(
                "قفسه نشان‌ها (${earnedIds.size.toPersianDigits()} از ${DanookCatalog.badges.size.toPersianDigits()})",
                style = MaterialTheme.typography.headlineMedium,
                color = DanookPink
            )
        }
        items(DanookCatalog.badges, key = { it.id }) { badge ->
            val unlocked = badge.id in earnedIds
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = if (unlocked) Color.White else Color(0xFFF3EFE8),
                border = BorderStroke(2.dp, if (unlocked) DanookYellow else SoftBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).alpha(if (unlocked) 1f else 0.58f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        MediaSlot(badge.iconKey, badge.title, size = 56.dp)
                        if (!unlocked) {
                            Icon(Icons.Rounded.Lock, contentDescription = "قفل", tint = InkMuted, modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(badge.title, style = MaterialTheme.typography.titleMedium, color = InkDark)
                        Text(badge.description, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                    if (unlocked) {
                        Text("باز ✓", style = MaterialTheme.typography.labelLarge, color = DanookGreenDark)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun MasteryBar(title: String, percent: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = InkDark)
            Text("${percent.toPersianDigits()}٪", style = MaterialTheme.typography.labelSmall, color = color)
        }
        Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)).background(SoftBorder)) {
            Box(modifier = Modifier.fillMaxWidth((percent / 100f).coerceIn(0f, 1f)).height(10.dp).clip(RoundedCornerShape(6.dp)).background(color))
        }
    }
}
