package com.example.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.MiniGameConfig
import com.example.ui.components.DanookMascot
import com.example.ui.components.DanookMood
import com.example.ui.components.MediaSlot
import com.example.ui.components.TactileButton
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenDark
import com.example.ui.theme.DanookGreenSoft
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkSoft
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookTurquoiseSoft
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SoftBorder
import com.example.util.toPersianDigits
import kotlinx.coroutines.delay

/**
 * 12. SentenceBuilderGame — Arrange scrambled Persian words into a meaningful sentence.
 */
@Composable
fun SentenceBuilderGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val targetWords = remember(config.id) {
        if (config.letters.isNotEmpty()) config.letters else listOf("دانوک", "آب", "می‌نوشد")
    }
    val pool = remember(config.id) { targetWords.mapIndexed { i, w -> i to w }.shuffled() }
    val picked = remember(config.id) { mutableStateListOf<Int>() }
    val built = picked.mapNotNull { id -> pool.firstOrNull { it.first == id }?.second }
    var won by remember(config.id) { mutableStateOf(false) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(picked.size) {
        if (picked.size == targetWords.size && targetWords.isNotEmpty()) {
            if (built == targetWords) {
                won = true
                hint = null
                callbacks.onCorrectAttempt()
                callbacks.onMoodChange(DanookMood.VICTORY_DANCE, "آفرین! جمله را کامل و درست ساختی!")
                delay(900)
                callbacks.onGameWon()
            } else {
                hint = config.hint.ifBlank { "ترتیب کلمه‌ها را دوباره امتحان کن!" }
                callbacks.onGentleMistake(hint.orEmpty())
                delay(700)
                picked.clear()
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(min = 78.dp),
            shape = RoundedCornerShape(22.dp),
            color = if (won) DanookGreenSoft else Color.White,
            border = BorderStroke(3.dp, if (won) DanookGreen else DanookTurquoise)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (built.isEmpty()) {
                    Text("کلمه‌ها را به ترتیب اینجا بچین...", style = MaterialTheme.typography.bodyMedium, color = InkDark.copy(alpha = 0.4f))
                } else {
                    built.forEach { w ->
                        Surface(shape = RoundedCornerShape(14.dp), color = DanookTurquoiseSoft, border = BorderStroke(1.5.dp, DanookTurquoise)) {
                            Text(w, style = MaterialTheme.typography.titleSmall, color = InkDark, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            pool.forEach { (id, word) ->
                val used = id in picked
                TactileButton(
                    onClick = {
                        if (!used && !won) {
                            picked.add(id)
                            callbacks.onSpeak(word)
                        }
                    },
                    enabled = !used && !won,
                    backgroundColor = DanookYellow,
                    borderColor = DanookOrange,
                    contentColor = InkDark,
                    minHeight = 56.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "sentence_word_$id"
                ) {
                    Text(word, style = MaterialTheme.typography.titleSmall)
                }
            }
        }

        GentleFeedbackBanner(hintMessage = hint, successMessage = if (won) "جمله عالی شد!" else null)
    }
}

/**
 * 13. LogicPuzzleGame — Interactive pattern / sequence reasoning challenge.
 */
@Composable
fun LogicPuzzleGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val sequence = remember(config.id) { config.letters.ifEmpty { listOf("apple", "star", "apple", "?") } }
    var solvedId by remember(config.id) { mutableStateOf<String?>(null) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(solvedId) {
        if (solvedId != null) {
            delay(850)
            callbacks.onGameWon()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(2.5.dp, DanookPurple)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                sequence.forEach { token ->
                    if (token == "?") {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DanookYellowSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("؟", style = MaterialTheme.typography.displaySmall, color = DanookPurple)
                        }
                    } else {
                        MediaSlot(token, token, size = 54.dp)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            config.options.forEach { opt ->
                val isWinner = solvedId == opt.id
                Surface(
                    onClick = {
                        if (solvedId != null) return@Surface
                        callbacks.onSpeak(opt.label)
                        if (opt.isCorrect) {
                            solvedId = opt.id
                            hint = null
                            callbacks.onCorrectAttempt()
                            callbacks.onMoodChange(DanookMood.HAPPY, "مغز متفکر! الگو رو کشف کردی!")
                        } else {
                            hint = config.hint
                            callbacks.onGentleMistake(config.hint)
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 110.dp).testTag("logic_opt_${opt.id}"),
                    shape = RoundedCornerShape(22.dp),
                    color = if (isWinner) DanookGreenSoft else Color.White,
                    border = BorderStroke(if (isWinner) 3.5.dp else 2.dp, if (isWinner) DanookGreen else SoftBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        MediaSlot(opt.mediaId, opt.label, size = 58.dp)
                        Text(opt.label, style = MaterialTheme.typography.labelLarge, color = InkDark)
                    }
                }
            }
        }

        GentleFeedbackBanner(hintMessage = hint, successMessage = if (solvedId != null) "الگو کامل شد!" else null)
    }
}

/**
 * 14. MistakeDetectionGame — Spot the odd / mistaken item in a group.
 */
@Composable
fun MistakeDetectionGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    TapCorrectPictureGame(config = config, callbacks = callbacks)
}

/**
 * 15. ScienceDiscoveryGame — Interactive living vs non-living / nature sorting discovery.
 */
@Composable
fun ScienceDiscoveryGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    DragAndDropGame(config = config, callbacks = callbacks)
}

/**
 * 16. TreasureHuntGame — Discover hidden target objects inside a colorful garden scene.
 */
@Composable
fun TreasureHuntGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val foundIds = remember(config.id) { mutableStateListOf<String>() }
    val totalTargets = config.options.count { it.isCorrect }.coerceAtLeast(1)
    val foundTargets = config.options.count { it.isCorrect && it.id in foundIds }
    val isWon = foundTargets >= totalTargets

    LaunchedEffect(isWon) {
        if (isWon) {
            callbacks.onMoodChange(DanookMood.VICTORY_DANCE, "گنج باغچه رو پیدا کردی!")
            delay(850)
            callbacks.onGameWon()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MeadowGreen.copy(alpha = 0.65f),
            border = BorderStroke(3.dp, DanookGreen)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    "یافته‌شده: ${foundTargets.toPersianDigits()} از ${totalTargets.toPersianDigits()}",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkDark,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                config.options.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        rowItems.forEach { opt ->
                            val isFound = opt.id in foundIds
                            val scale by animateFloatAsState(if (isFound) 1.15f else 1f, spring(), label = "hunt_${opt.id}")
                            Surface(
                                onClick = {
                                    if (isFound) return@Surface
                                    callbacks.onSpeak(opt.label)
                                    if (opt.isCorrect) {
                                        foundIds.add(opt.id)
                                        callbacks.onCorrectAttempt()
                                    } else {
                                        callbacks.onGentleMistake(config.hint)
                                    }
                                },
                                modifier = Modifier.size(84.dp).scale(scale).testTag("hunt_item_${opt.id}"),
                                shape = CircleShape,
                                color = if (isFound) DanookYellowSoft else Color.White.copy(alpha = 0.9f),
                                border = BorderStroke(if (isFound) 3.5.dp else 1.5.dp, if (isFound) DanookYellowDark else SoftBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    MediaSlot(opt.mediaId, opt.label, size = 56.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
        GentleFeedbackBanner(hintMessage = null, successMessage = if (isWon) "همه گنج‌ها پیدا شدن!" else null)
    }
}

/**
 * 17. TimedChallengeGame — Gentle star-bonus knowledge challenge with replay (no "Game Over"!).
 */
@Composable
fun TimedChallengeGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    var secondsLeft by remember(config.id) { mutableIntStateOf(20) }
    var answeredCorrect by remember(config.id) { mutableStateOf(false) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(config.id, answeredCorrect) {
        while (secondsLeft > 0 && !answeredCorrect) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    LaunchedEffect(answeredCorrect) {
        if (answeredCorrect) {
            delay(850)
            callbacks.onGameWon()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (secondsLeft > 0) DanookPinkSoft else DanookYellowSoft,
            border = BorderStroke(2.dp, if (secondsLeft > 0) DanookPink else DanookOrange),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = InkDark)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (secondsLeft > 0) "زمان جایزه ویژه: ${secondsLeft.toPersianDigits()} ثانیه" else "اشکالی نداره! بدون عجله جواب بده",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkDark
                )
            }
        }

        config.options.forEach { opt ->
            TactileButton(
                onClick = {
                    if (answeredCorrect) return@TactileButton
                    callbacks.onSpeak(opt.label)
                    if (opt.isCorrect) {
                        answeredCorrect = true
                        hint = null
                        callbacks.onCorrectAttempt()
                        callbacks.onMoodChange(DanookMood.VICTORY_DANCE, if (secondsLeft > 0) "سریع و دقیق! ستاره ویژه گرفتی!" else "عالی حل کردی!")
                    } else {
                        hint = config.hint
                        callbacks.onGentleMistake(config.hint)
                    }
                },
                backgroundColor = if (answeredCorrect && opt.isCorrect) DanookGreen else Color.White,
                borderColor = if (answeredCorrect && opt.isCorrect) DanookGreenDark else SoftBorder,
                contentColor = if (answeredCorrect && opt.isCorrect) Color.White else InkDark,
                minHeight = 58.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(opt.label, style = MaterialTheme.typography.titleMedium)
            }
        }

        if (secondsLeft == 0 && !answeredCorrect) {
            Surface(
                onClick = { secondsLeft = 20 },
                shape = RoundedCornerShape(14.dp),
                color = DanookTurquoiseSoft,
                modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = DanookTurquoiseDark)
                    Spacer(Modifier.width(4.dp))
                    Text("شروع دوباره زمان جایزه", style = MaterialTheme.typography.labelMedium, color = InkDark)
                }
            }
        }
        GentleFeedbackBanner(hintMessage = hint, successMessage = if (answeredCorrect) "آفرین!" else null)
    }
}

/**
 * 18. CharacterRescueGame — Solve 3 locks to rescue Danook!
 */
@Composable
fun CharacterRescueGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val locks = remember(config.id) {
        if (config.pairs.size >= 2) config.pairs
        else listOf()
    }
    var unlockedCount by remember(config.id) { mutableIntStateOf(0) }
    val targetLocks = config.options.count { it.isCorrect }.coerceAtLeast(1)
    val unlockedIds = remember(config.id) { mutableStateListOf<String>() }
    val isRescued = unlockedIds.size >= targetLocks

    LaunchedEffect(isRescued) {
        if (isRescued) {
            callbacks.onMoodChange(DanookMood.VICTORY_DANCE, "نجاتم دادی قهرمان! هورا!")
            delay(900)
            callbacks.onGameWon()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        GameInstructionHeader(config, callbacks)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = if (isRescued) DanookGreenSoft else DanookTurquoiseSoft,
            border = BorderStroke(3.dp, if (isRescued) DanookGreen else DanookTurquoise)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DanookMascot(
                    mood = if (isRescued) DanookMood.VICTORY_DANCE else DanookMood.THINKING,
                    size = 112.dp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(targetLocks) { idx ->
                        val open = idx < unlockedIds.size
                        Icon(
                            imageVector = if (open) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (open) DanookGreen else DanookOrange,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            config.options.forEach { opt ->
                val done = opt.id in unlockedIds
                TactileButton(
                    onClick = {
                        if (done || isRescued) return@TactileButton
                        callbacks.onSpeak(opt.label)
                        if (opt.isCorrect) {
                            unlockedIds.add(opt.id)
                            unlockedCount = unlockedIds.size
                            callbacks.onCorrectAttempt()
                        } else {
                            callbacks.onGentleMistake(config.hint)
                        }
                    },
                    backgroundColor = if (done) DanookGreen else DanookYellow,
                    borderColor = if (done) DanookGreenDark else DanookOrange,
                    contentColor = if (done) Color.White else InkDark,
                    minHeight = 56.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(opt.label, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        GentleFeedbackBanner(
            hintMessage = null,
            successMessage = if (isRescued) "آفرین! دانوک آزاد شد!" else null
        )
    }
}
