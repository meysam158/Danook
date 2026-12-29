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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.ui.components.DanookMood
import com.example.ui.components.MediaSlot
import com.example.ui.components.TactileButton
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenSoft
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseSoft
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.SoftBorder
import com.example.util.toPersianDigits
import com.example.util.toPersianNumberWord
import kotlinx.coroutines.delay

/**
 * 8. CountingObjectsGame — Tap objects one by one; each highlights and counts aloud in Persian.
 */
@Composable
fun CountingObjectsGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val target = config.targetNumber.coerceAtLeast(1)
    val countedIndices = remember(config.id) { mutableStateListOf<Int>() }
    val isWon = countedIndices.size >= target

    LaunchedEffect(isWon) {
        if (isWon) {
            callbacks.onMoodChange(DanookMood.HAPPY, "آفرین! دقیقاً ${target.toPersianDigits()} تا شمردی!")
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

        // Counter badge
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (isWon) DanookGreenSoft else DanookYellowSoft,
            border = BorderStroke(3.dp, if (isWon) DanookGreen else DanookYellowDark)
        ) {
            Text(
                text = "شمارش: ${countedIndices.size.toPersianDigits()} از ${target.toPersianDigits()}",
                style = MaterialTheme.typography.headlineMedium,
                color = InkDark,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
            )
        }

        // Objects grid
        (0 until target).toList().chunked(3).forEach { rowIndices ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                rowIndices.forEach { idx ->
                    val countOrder = countedIndices.indexOf(idx)
                    val isCounted = countOrder >= 0
                    val scale by animateFloatAsState(
                        targetValue = if (isCounted) 1.08f else 1f,
                        animationSpec = spring(),
                        label = "count_scale_$idx"
                    )

                    Surface(
                        onClick = {
                            if (!isCounted) {
                                countedIndices.add(idx)
                                val nextNum = countedIndices.size
                                callbacks.onSpeak(nextNum.toPersianNumberWord())
                                callbacks.onCorrectAttempt()
                            }
                        },
                        modifier = Modifier
                            .size(96.dp)
                            .scale(scale)
                            .testTag("count_obj_$idx"),
                        shape = RoundedCornerShape(24.dp),
                        color = if (isCounted) DanookGreenSoft else Color.White,
                        border = BorderStroke(if (isCounted) 3.5.dp else 2.dp, if (isCounted) DanookGreen else SoftBorder),
                        shadowElevation = if (isCounted) 5.dp else 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            MediaSlot(config.mediaId.ifBlank { "apple" }, "شیء ${idx + 1}", size = 62.dp)
                            if (isCounted) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(DanookGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        (countOrder + 1).toPersianDigits(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        GentleFeedbackBanner(
            hintMessage = null,
            successMessage = if (isWon) "هورا! ${target.toPersianNumberWord()} تا کامل شمردی!" else null
        )
    }
}

/**
 * 9. NumberTrainGame — Put numbered train cars into ascending or descending order.
 */
@Composable
fun NumberTrainGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val targetOrder = remember(config.id) {
        if (config.ascending) config.numbers.sorted() else config.numbers.sortedDescending()
    }
    val placed = remember(config.id) { mutableStateListOf<Int>() }
    val remaining = config.numbers.filter { it !in placed }
    val isWon = placed.size == targetOrder.size && targetOrder.isNotEmpty()
    var hint by remember(config.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(isWon) {
        if (isWon) {
            callbacks.onMoodChange(DanookMood.VICTORY_DANCE, "قطار عددها آماده حرکت است! هووو هووو!")
            delay(900)
            callbacks.onGameWon()
        }
    }

    val carColors = listOf(DanookPink, DanookTurquoise, DanookYellow, DanookPurple, DanookOrange)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        // Railway track with placed train cars
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = DanookTurquoiseSoft,
            border = BorderStroke(2.5.dp, DanookTurquoise)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (config.ascending) "ترتیب: از کوچک به بزرگ" else "ترتیب: از بزرگ به کوچک",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkDark,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MediaSlot("train", "لوکوموتیو قطار", size = 50.dp)
                    targetOrder.forEachIndexed { idx, _ ->
                        val num = placed.getOrNull(idx)
                        Surface(
                            modifier = Modifier.weight(1f).height(58.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (num != null) carColors[num % carColors.size] else Color.White,
                            border = BorderStroke(2.dp, if (num != null) Color.White else DanookTurquoise.copy(alpha = 0.5f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = num?.toPersianDigits() ?: "؟",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (num != null) Color.White else InkDark.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
                // Railway rail line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(InkDark.copy(alpha = 0.25f))
                )
            }
        }

        // Available cars to tap onto the train
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            remaining.forEach { n ->
                TactileButton(
                    onClick = {
                        val expected = targetOrder.getOrNull(placed.size) ?: return@TactileButton
                        callbacks.onSpeak(n.toPersianNumberWord())
                        if (n == expected) {
                            placed.add(n)
                            hint = null
                            callbacks.onCorrectAttempt()
                        } else {
                            hint = config.hint
                            callbacks.onGentleMistake(config.hint)
                            callbacks.onMoodChange(DanookMood.ENCOURAGING, "یه واگن دیگه باید اول بیاد!")
                        }
                    },
                    backgroundColor = carColors[n % carColors.size],
                    borderColor = InkDark.copy(alpha = 0.2f),
                    contentColor = if (carColors[n % carColors.size] == DanookYellow) InkDark else Color.White,
                    minHeight = 62.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "train_car_$n"
                ) {
                    Text(n.toPersianDigits(), style = MaterialTheme.typography.displaySmall)
                }
            }
        }

        GentleFeedbackBanner(hintMessage = hint, successMessage = if (isWon) "آفرین! قطار آماده حرکته!" else null)
    }
}

/**
 * 11. DanookShopGame — Combine coins to match exact snack/toy price (Grade 1 addition).
 */
@Composable
fun DanookShopGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val targetPrice = config.targetNumber.coerceAtLeast(1)
    val availableCoins = remember(config.id) { config.shopCoins.ifEmpty { listOf(1, 1, 2, 3) } }
    val selectedCoinIndices = remember(config.id) { mutableStateListOf<Int>() }
    val currentSum = selectedCoinIndices.sumOf { availableCoins[it] }
    var isWon by remember(config.id) { mutableStateOf(false) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(currentSum) {
        if (currentSum == targetPrice && !isWon) {
            isWon = true
            hint = null
            callbacks.onCorrectAttempt()
            callbacks.onMoodChange(DanookMood.HAPPY, "ممنون! دقیقاً ${targetPrice.toPersianDigits()} سکه دادی!")
            delay(950)
            callbacks.onGameWon()
        } else if (currentSum > targetPrice) {
            hint = "مقدارش از ${targetPrice.toPersianDigits()} بیشتر شد! دوباره سکه انتخاب کن."
            callbacks.onGentleMistake(hint.orEmpty())
            delay(650)
            selectedCoinIndices.clear()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        GameInstructionHeader(config, callbacks)

        // Shop item card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            border = BorderStroke(3.dp, if (isWon) DanookGreen else DanookYellowDark),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MediaSlot(config.mediaId.ifBlank { "cookie" }, config.targetValue, size = 82.dp)
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(config.targetValue.ifBlank { "خوراکی" }, style = MaterialTheme.typography.headlineMedium, color = InkDark)
                    Surface(shape = RoundedCornerShape(16.dp), color = DanookYellowSoft, border = BorderStroke(2.dp, DanookYellowDark)) {
                        Text(
                            "قیمت: ${targetPrice.toPersianDigits()} سکه",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        "پرداختی تا الان: ${currentSum.toPersianDigits()} سکه",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isWon) DanookGreen else DanookPurple
                    )
                }
            }
        }

        // Coin selector row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            availableCoins.forEachIndexed { idx, value ->
                val picked = idx in selectedCoinIndices
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(if (picked) DanookGreen else DanookYellow)
                        .clickable(enabled = !isWon) {
                            if (picked) {
                                selectedCoinIndices.remove(idx)
                            } else {
                                selectedCoinIndices.add(idx)
                                callbacks.onSpeak("${value.toPersianNumberWord()} سکه")
                            }
                        }
                        .testTag("shop_coin_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            value.toPersianDigits(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (picked) Color.White else InkDark,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "سکه",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (picked) Color.White else InkDark.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        GentleFeedbackBanner(
            hintMessage = hint,
            successMessage = if (isWon) "آفرین! خریدت انجام شد!" else null
        )
    }
}
