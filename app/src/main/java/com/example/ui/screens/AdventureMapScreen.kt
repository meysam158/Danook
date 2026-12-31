package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.db.ChildProfileEntity
import com.example.data.db.LevelProgressEntity
import com.example.data.model.GradeCurriculum
import com.example.data.model.LevelCurriculum
import com.example.data.model.UnitCurriculum
import com.example.ui.components.DanookMascot
import com.example.ui.components.DanookMood
import com.example.ui.components.StatPill
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenDark
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkDark
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookPurpleDark
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LockedGray
import com.example.ui.theme.LockedGrayDark
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowPath
import com.example.ui.theme.MeadowPathBorder
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SoftBorder
import com.example.util.toPersianDigits

@Composable
fun AdventureMapScreen(
    profile: ChildProfileEntity?,
    allCurriculums: List<GradeCurriculum>,
    selectedGrade: Int,
    selectedSubjectId: String,
    levelProgress: List<LevelProgressEntity>,
    isVipUnlocked: Boolean,
    onSelectGrade: (Int) -> Unit,
    onSelectSubject: (String) -> Unit,
    onStartLevel: (subjectId: String, level: LevelCurriculum) -> Unit
) {
    val gradeCurriculum = allCurriculums.firstOrNull { it.grade == selectedGrade }
        ?: allCurriculums.firstOrNull()
    val subjects = gradeCurriculum?.subjects.orEmpty()
    val activeSubject = subjects.firstOrNull { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    val progressByLevel = remember(levelProgress) { levelProgress.associateBy { it.levelId } }

    var lockedDialogInfo by remember { mutableStateOf<Pair<String, String>?>(null) }

    val (subjectColor, subjectDark) = when (activeSubject?.colorKey) {
        "turquoise" -> DanookTurquoise to DanookTurquoiseDark
        "green" -> DanookGreen to DanookGreenDark
        "purple" -> DanookPurple to DanookPurpleDark
        else -> DanookPink to DanookPinkDark
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyBottom, MeadowGreen.copy(alpha = 0.45f))))
    ) {
        // Top HUD Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DanookMascot(
                    mood = DanookMood.IDLE,
                    accessoryId = profile?.accessoryId ?: "crown",
                    accessoryColorId = profile?.accessoryColorId ?: "yellow",
                    glassesId = profile?.equippedGlassesId ?: "none",
                    scarfId = profile?.equippedScarfId ?: "none",
                    size = 54.dp
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "سلام ${profile?.nickname ?: "دوست"}!",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkDark
                    )
                    Text(
                        text = gradeCurriculum?.landTitle ?: "سرزمین دانوک",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill(value = profile?.coins ?: 0, iconColor = DanookYellow, isCoin = true)
                StatPill(value = profile?.totalStars ?: 0, iconColor = DanookPink, isCoin = false)
            }
        }

        // Grade ("سرزمین") Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..6).forEach { g ->
                val isSelected = g == selectedGrade
                val isPlayableGrade = allCurriculums.firstOrNull { it.grade == g }?.subjects?.any { subject -> subject.units.any { unit -> unit.isPlayable && unit.levels.any { level -> level.isPlayable } } } == true
                Surface(
                    onClick = { onSelectGrade(g) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("map_grade_$g"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) DanookPurple else Color.White.copy(alpha = 0.9f),
                    border = BorderStroke(2.dp, if (isSelected) DanookPurpleDark else SoftBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "پایه ${g.toPersianDigits()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) Color.White else InkDark
                        )
                        if (!isPlayableGrade) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = "به‌زودی",
                                tint = if (isSelected) Color.White.copy(alpha = 0.8f) else LockedGrayDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Subject ("منطقه") Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subjects.forEach { subj ->
                val isSelected = subj.id == activeSubject?.id
                val c = when (subj.colorKey) {
                    "turquoise" -> DanookTurquoise
                    "green" -> DanookGreen
                    "purple" -> DanookPurple
                    else -> DanookPink
                }
                Surface(
                    onClick = { onSelectSubject(subj.id) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("map_subject_${subj.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) c else Color.White,
                    border = BorderStroke(2.dp, c)
                ) {
                    Text(
                        text = subj.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color.White else InkDark,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Winding Vertical Adventure Path
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            activeSubject?.units?.forEach { unit ->
                item(key = "unit_${unit.id}") {
                    UnitBannerCard(unit = unit, color = subjectColor, darkColor = subjectDark)
                }

                item(key = "path_${unit.id}") {
                    WindingUnitPath(
                        unit = unit,
                        subjectId = activeSubject.id,
                        subjectColor = subjectColor,
                        subjectDark = subjectDark,
                        isVipUnlocked = isVipUnlocked,
                        progressByLevel = progressByLevel,
                        onLevelTap = { lvl ->
                            val vipBlocked = !unit.isFree && !isVipUnlocked
                            when {
                                !unit.isPlayable || !lvl.isPlayable -> {
                                    lockedDialogInfo = lvl.title to "این درس در نسخه بعدی دانوک اضافه می‌شود! فعلاً فصل ۱ فارسی و ریاضی پایه اول کاملاً آماده بازی هستن."
                                }
                                vipBlocked -> {
                                    lockedDialogInfo = lvl.title to "فصل ۱ همیشه رایگان است! برای باز کردن فصل‌های بعدی، والدین می‌توانند از بخش والدین اشتراک تهیه کنند."
                                }
                                else -> onStartLevel(activeSubject.id, lvl)
                            }
                        }
                    )
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    lockedDialogInfo?.let { (title, message) ->
        AlertDialog(
            onDismissRequest = { lockedDialogInfo = null },
            containerColor = Color.White,
            title = { Text(title, style = MaterialTheme.typography.headlineMedium, color = DanookPink) },
            text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = InkDark) },
            confirmButton = {
                TextButton(onClick = { lockedDialogInfo = null }) {
                    Text("باشه!", style = MaterialTheme.typography.labelLarge, color = DanookTurquoiseDark)
                }
            }
        )
    }
}

@Composable
private fun UnitBannerCard(unit: UnitCurriculum, color: Color, darkColor: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = if (unit.isPlayable) color else LockedGray,
        border = BorderStroke(3.dp, if (unit.isPlayable) darkColor else LockedGrayDark),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = unit.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = when {
                        unit.isPlayable && unit.isFree -> "رایگان • آماده بازی"
                        !unit.isFree -> "به‌زودی • ویژه اشتراک VIP"
                        else -> "به‌زودی"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            if (!unit.isFree) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "VIP",
                    tint = DanookYellow,
                    modifier = Modifier.size(30.dp)
                )
            } else if (!unit.isPlayable) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.25f)) {
                    Text(
                        "به‌زودی",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WindingUnitPath(
    unit: UnitCurriculum,
    subjectId: String,
    subjectColor: Color,
    subjectDark: Color,
    isVipUnlocked: Boolean,
    progressByLevel: Map<String, LevelProgressEntity>,
    onLevelTap: (LevelCurriculum) -> Unit
) {
    val nodeCount = unit.levels.size.coerceAtLeast(1)
    val rowHeight = 128.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight * nodeCount)
    ) {
        // Winding Meadow Road drawn on Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stepY = h / nodeCount

            if (nodeCount > 1) {
                val path = Path().apply {
                    for (i in 0 until nodeCount) {
                        val x = when (i % 3) {
                            0 -> w * 0.50f
                            1 -> w * 0.72f
                            else -> w * 0.28f
                        }
                        val y = stepY * (i + 0.5f)
                        if (i == 0) moveTo(x, y)
                        else {
                            val prevX = when ((i - 1) % 3) {
                                0 -> w * 0.50f
                                1 -> w * 0.72f
                                else -> w * 0.28f
                            }
                            val prevY = stepY * (i - 0.5f)
                            cubicTo(prevX, (prevY + y) / 2f, x, (prevY + y) / 2f, x, y)
                        }
                    }
                }
                drawPath(path, MeadowPathBorder, style = Stroke(width = 48f, cap = StrokeCap.Round))
                drawPath(path, MeadowPath, style = Stroke(width = 36f, cap = StrokeCap.Round))
                drawPath(
                    path,
                    Color.White.copy(alpha = 0.75f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 18f)))
                )
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            unit.levels.forEachIndexed { idx, lvl ->
                val stars = progressByLevel[lvl.id]?.stars ?: 0
                val isUnlockedPlayable = unit.isPlayable && lvl.isPlayable && (unit.isFree || isVipUnlocked)
                val xBias = when (idx % 3) {
                    0 -> 0.dp
                    1 -> (-56).dp // offset right in RTL visually
                    else -> 56.dp
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.offset(x = xBias)
                    ) {
                        // Stepping stone circle
                        Surface(
                            onClick = { onLevelTap(lvl) },
                            modifier = Modifier
                                .size(82.dp)
                                .testTag("level_node_${lvl.id}"),
                            shape = CircleShape,
                            color = if (isUnlockedPlayable) subjectColor else LockedGray,
                            border = BorderStroke(5.dp, if (isUnlockedPlayable) Color.White else LockedGrayDark),
                            shadowElevation = 6.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isUnlockedPlayable) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = lvl.levelNumber.toPersianDigits(),
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = Color.White
                                        )
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = "شروع",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "قفل",
                                        tint = Color.White,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }

                        // 0-3 stars indicator
                        if (isUnlockedPlayable) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                repeat(3) { sIdx ->
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (sIdx < stars) DanookYellow else Color(0xFFDCD6E3),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, SoftBorder),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = if (isUnlockedPlayable) lvl.title else "به‌زودی",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUnlockedPlayable) InkDark else InkMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
