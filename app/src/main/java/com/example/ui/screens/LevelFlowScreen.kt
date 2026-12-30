package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.db.ChildProfileEntity
import com.example.data.model.LevelCurriculum
import com.example.system.AudioManager
import com.example.system.HapticHelper
import com.example.system.SoundEffect
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.DanookMascot
import com.example.ui.components.DanookMood
import com.example.ui.components.DanookWithBubble
import com.example.ui.components.ListenButton
import com.example.ui.components.MediaSlot
import com.example.ui.components.TactileButton
import com.example.ui.games.MiniGameCallbacks
import com.example.ui.games.MiniGameHost
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenDark
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkDark
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SoftBorder
import com.example.util.toPersianDigits

private enum class LevelStage {
    STORY,
    TEACHING,
    MINI_GAME,
    FINAL_CHALLENGE,
    REWARD
}

@Composable
fun LevelFlowScreen(
    subjectId: String,
    level: LevelCurriculum,
    profile: ChildProfileEntity?,
    audioManager: AudioManager,
    hapticHelper: HapticHelper,
    effectsEnabled: Boolean,
    onComplete: (stars: Int, scorePercent: Int) -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    var stage by remember(level.id) { mutableStateOf(LevelStage.STORY) }
    var storyIndex by remember(level.id) { mutableIntStateOf(0) }
    var gameIndex by remember(level.id) { mutableIntStateOf(0) }
    var mistakes by remember(level.id) { mutableIntStateOf(0) }
    var confettiTrigger by remember(level.id) { mutableIntStateOf(0) }
    var starTrigger by remember(level.id) { mutableIntStateOf(0) }
    var chestOpened by remember(level.id) { mutableStateOf(false) }

    var danookMood by remember(level.id) { mutableStateOf(DanookMood.WAVE) }
    var danookMsg by remember(level.id) {
        mutableStateOf(level.storySlides.firstOrNull()?.text ?: "آماده‌ای شروع کنیم؟")
    }

    val totalSteps = 2 + level.miniGames.size + if (level.finalChallenge != null) 1 else 0
    val completedSteps = when (stage) {
        LevelStage.STORY -> 0
        LevelStage.TEACHING -> 1
        LevelStage.MINI_GAME -> 2 + gameIndex
        LevelStage.FINAL_CHALLENGE -> 2 + level.miniGames.size
        LevelStage.REWARD -> totalSteps
    }
    val progressRatio = (completedSteps.toFloat() / totalSteps.coerceAtLeast(1)).coerceIn(0f, 1f)

    val callbacks = remember(stage, gameIndex) {
        object : MiniGameCallbacks {
            override fun onSpeak(text: String, audioId: String) {
                audioManager.speak(text, audioId)
            }
            override fun onCorrectAttempt() {
                audioManager.playSfx(SoundEffect.CORRECT)
                hapticHelper.success()
                starTrigger += 1
            }
            override fun onGentleMistake(hint: String) {
                mistakes += 1
                audioManager.playSfx(SoundEffect.WRONG_GENTLE)
                hapticHelper.gentleHint()
                danookMood = DanookMood.ENCOURAGING
                danookMsg = hint
            }
            override fun onMoodChange(mood: DanookMood, message: String) {
                danookMood = mood
                danookMsg = message
            }
            override fun onGameWon() {
                if (stage == LevelStage.MINI_GAME) {
                    if (gameIndex + 1 < level.miniGames.size) {
                        gameIndex += 1
                        danookMood = DanookMood.HAPPY
                        danookMsg = "عالی! بریم بازی بعدی!"
                    } else if (level.finalChallenge != null) {
                        stage = LevelStage.FINAL_CHALLENGE
                        danookMood = DanookMood.VICTORY_DANCE
                        danookMsg = "رسیدیم به چالش نهایی! تو آماده‌ای!"
                    } else {
                        stage = LevelStage.REWARD
                        confettiTrigger += 1
                        danookMood = DanookMood.VICTORY_DANCE
                        danookMsg = "هورا! درس تموم شد!"
                    }
                } else if (stage == LevelStage.FINAL_CHALLENGE) {
                    stage = LevelStage.REWARD
                    confettiTrigger += 1
                    audioManager.playSfx(SoundEffect.CELEBRATION)
                    danookMood = DanookMood.VICTORY_DANCE
                    danookMsg = "صندوقچه جایزه باز شد!"
                }
            }
        }
    }

    val starsEarned = when {
        mistakes == 0 -> 3
        mistakes <= 2 -> 2
        else -> 1
    }
    val scorePercent = (100 - mistakes * 12).coerceIn(55, 100)

    LaunchedEffect(stage, storyIndex) {
        if (stage == LevelStage.STORY) {
            val slide = level.storySlides.getOrNull(storyIndex)
            if (slide != null) {
                danookMsg = slide.text
                danookMood = runCatching { DanookMood.valueOf(slide.mood) }.getOrDefault(DanookMood.HAPPY)
                kotlinx.coroutines.delay(300)
                audioManager.speak(slide.text, slide.audioId)
            }
        }
    }

    LaunchedEffect(stage) {
        if (stage == LevelStage.TEACHING) {
            kotlinx.coroutines.delay(300)
            audioManager.speak(level.teachingCard?.title.orEmpty(), level.teachingCard?.audioId.orEmpty())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar with exit + progress bar (NO timer, NO lives!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("level_exit_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "بازگشت", tint = InkDark)
                }
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SoftBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressRatio.coerceAtLeast(0.08f))
                            .height(16.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DanookGreen)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "${completedSteps.toPersianDigits()}/${totalSteps.toPersianDigits()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkDark
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (stage != LevelStage.REWARD) {
                    DanookWithBubble(
                        message = danookMsg,
                        mood = danookMood,
                        accessoryId = profile?.accessoryId ?: "crown",
                        accessoryColorId = profile?.accessoryColorId ?: "yellow",
                        glassesId = profile?.equippedGlassesId ?: "none",
                        scarfId = profile?.equippedScarfId ?: "none",
                        mascotSize = 86.dp,
                        onListenClick = {
                            val audioId = if (stage == LevelStage.STORY) level.storySlides.getOrNull(storyIndex)?.audioId.orEmpty() else ""
                            audioManager.speak(danookMsg, audioId)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                AnimatedContent(targetState = stage, label = "level_stage") { curStage ->
                    when (curStage) {
                        LevelStage.STORY -> {
                            val slide = level.storySlides.getOrNull(storyIndex)
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(28.dp),
                                    color = Color.White,
                                    border = BorderStroke(3.dp, DanookPink.copy(alpha = 0.5f)),
                                    shadowElevation = 3.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text(
                                            "مرحله ۱: داستان کوتاه",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DanookPink
                                        )
                                        MediaSlot(
                                            mediaId = slide?.mediaId ?: "school",
                                            contentDescription = level.title,
                                            size = 140.dp,
                                            backgroundColor = DanookYellowSoft
                                        )
                                        Text(
                                            text = slide?.text ?: level.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = InkDark,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                TactileButton(
                                    onClick = {
                                        audioManager.playSfx(SoundEffect.TAP)
                                        if (storyIndex + 1 < level.storySlides.size) {
                                            storyIndex += 1
                                        } else {
                                            stage = LevelStage.TEACHING
                                            danookMood = DanookMood.HAPPY
                                            danookMsg = level.teachingCard?.subtitle ?: "روی کارت‌ها بزن و یاد بگیر!"
                                        }
                                    },
                                    backgroundColor = DanookPink,
                                    borderColor = DanookPinkDark,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "story_next_button"
                                ) {
                                    Text("بریم ادامه داستان", style = MaterialTheme.typography.headlineMedium)
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                                }
                            }
                        }

                        LevelStage.TEACHING -> {
                            val teach = level.teachingCard
                            Column(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color.White,
                                    border = BorderStroke(2.dp, DanookTurquoise)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            teach?.title ?: "آموزش تعاملی",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = DanookTurquoiseDark
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        ListenButton(
                                            onClick = { audioManager.speak(teach?.title.orEmpty(), teach?.audioId.orEmpty()) },
                                            label = "گوش کن"
                                        )
                                    }
                                }

                                teach?.items?.chunked(2)?.forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowItems.forEach { item ->
                                            Surface(
                                                onClick = {
                                                    audioManager.speak("${item.label}. ${item.subLabel}", item.audioId)
                                                    hapticHelper.lightTap()
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(22.dp),
                                                color = Color.White,
                                                border = BorderStroke(2.dp, SoftBorder),
                                                shadowElevation = 2.dp
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    MediaSlot(item.mediaId, item.label, size = 72.dp)
                                                    Spacer(Modifier.height(6.dp))
                                                    Text(item.label, style = MaterialTheme.typography.titleMedium, color = InkDark)
                                                    if (item.subLabel.isNotBlank()) {
                                                        Text(item.subLabel, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                                    }
                                                }
                                            }
                                        }
                                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }

                                TactileButton(
                                    onClick = {
                                        stage = LevelStage.MINI_GAME
                                        gameIndex = 0
                                        danookMood = DanookMood.THINKING
                                        danookMsg = "وقت بازیه! با دقت گوش کن و بازی کن!"
                                    },
                                    backgroundColor = DanookTurquoise,
                                    borderColor = DanookTurquoiseDark,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "start_minigames_button"
                                ) {
                                    Text("شروع بازی‌ها!", style = MaterialTheme.typography.headlineMedium)
                                }
                            }
                        }

                        LevelStage.MINI_GAME -> {
                            val gameConfig = level.miniGames.getOrNull(gameIndex)
                            if (gameConfig != null) {
                                MiniGameHost(config = gameConfig, callbacks = callbacks)
                            }
                        }

                        LevelStage.FINAL_CHALLENGE -> {
                            val challenge = level.finalChallenge
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = DanookYellowSoft,
                                    border = BorderStroke(2.dp, DanookYellowDark),
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text(
                                        "چالش طلایی پایانی!",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = InkDark,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                    )
                                }
                                if (challenge != null) {
                                    MiniGameHost(config = challenge, callbacks = callbacks)
                                }
                            }
                        }

                        LevelStage.REWARD -> {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                DanookMascot(
                                    mood = DanookMood.VICTORY_DANCE,
                                    accessoryId = profile?.accessoryId ?: "crown",
                                    accessoryColorId = profile?.accessoryColorId ?: "yellow",
                                    size = 156.dp
                                )
                                Text(
                                    "آفرین قهرمان!",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = DanookPink
                                )

                                // Treasure Chest Card
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (!chestOpened) {
                                                chestOpened = true
                                                confettiTrigger += 1
                                                audioManager.playSfx(SoundEffect.CELEBRATION)
                                                hapticHelper.success()
                                            }
                                        }
                                        .testTag("treasure_chest_card"),
                                    shape = RoundedCornerShape(28.dp),
                                    color = if (chestOpened) DanookYellowSoft else Color.White,
                                    border = BorderStroke(4.dp, DanookYellowDark),
                                    shadowElevation = 5.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (!chestOpened) {
                                            Box(
                                                modifier = Modifier
                                                    .size(86.dp)
                                                    .clip(CircleShape)
                                                    .background(DanookYellow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Rounded.CardGiftcard,
                                                    contentDescription = "صندوقچه جایزه",
                                                    tint = InkDark,
                                                    modifier = Modifier.size(48.dp)
                                                )
                                            }
                                            Text(
                                                "روی صندوقچه بزن تا جایزه‌ت رو ببینی!",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = InkDark,
                                                textAlign = TextAlign.Center
                                            )
                                        } else {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                repeat(3) { idx ->
                                                    Icon(
                                                        Icons.Rounded.Star,
                                                        contentDescription = null,
                                                        tint = if (idx < starsEarned) DanookYellowDark else Color(0xFFD9D4E0),
                                                        modifier = Modifier.size(46.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                "${starsEarned.toPersianDigits()} ستاره گرفتی!",
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = DanookPurple
                                            )
                                            Text(
                                                "+${level.rewardCoins.toPersianDigits()} سکه طلایی",
                                                style = MaterialTheme.typography.headlineLarge,
                                                color = DanookGreenDark
                                            )
                                        }
                                    }
                                }

                                TactileButton(
                                    onClick = {
                                        onComplete(starsEarned, scorePercent)
                                        onExit()
                                    },
                                    backgroundColor = DanookGreen,
                                    borderColor = DanookGreenDark,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "claim_reward_button"
                                ) {
                                    Text("بازگشت به نقشه ماجراجویی", style = MaterialTheme.typography.headlineMedium)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        // Non-blocking particle overlays (NEVER consume pointer input!)
        CelebrationOverlay(triggerKey = starTrigger, enabled = effectsEnabled, isFullConfetti = false)
        CelebrationOverlay(triggerKey = confettiTrigger, enabled = effectsEnabled, isFullConfetti = true)
    }
}
