package com.example.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.GameOption
import com.example.data.model.MiniGameConfig
import com.example.ui.components.DanookMood
import com.example.ui.components.MediaSlot
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenSoft
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkSoft
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookPurpleSoft
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseSoft
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.SoftBorder
import kotlinx.coroutines.delay

/**
 * 1. TapCorrectPictureGame
 */
@Composable
fun TapCorrectPictureGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    var selectedCorrectId by remember(config.id) { mutableStateOf<String?>(null) }
    var gentleHint by remember(config.id) { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        val rows = config.options.chunked(2)
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { opt ->
                    val isWinner = selectedCorrectId == opt.id
                    Surface(
                        onClick = {
                            if (selectedCorrectId != null) return@Surface
                            callbacks.onSpeak(opt.label, opt.audioId)
                            if (opt.isCorrect) {
                                selectedCorrectId = opt.id
                                gentleHint = null
                                callbacks.onCorrectAttempt()
                                callbacks.onMoodChange(DanookMood.HAPPY, "آفرین! درست پیدا کردی!")
                            } else {
                                gentleHint = config.hint
                                callbacks.onGentleMistake(config.hint)
                                callbacks.onMoodChange(DanookMood.ENCOURAGING, "نزدیک بود! دوباره امتحان کن")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 138.dp)
                            .testTag("tap_option_${opt.id}"),
                        shape = RoundedCornerShape(24.dp),
                        color = if (isWinner) DanookGreenSoft else Color.White,
                        border = BorderStroke(
                            width = if (isWinner) 4.dp else 2.5.dp,
                            color = if (isWinner) DanookGreen else SoftBorder
                        ),
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            MediaSlot(opt.mediaId, opt.label, size = 76.dp)
                            Spacer(Modifier.height(8.dp))
                            Text(opt.label, style = MaterialTheme.typography.titleMedium, color = InkDark)
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        GentleFeedbackBanner(
            hintMessage = gentleHint,
            successMessage = if (selectedCorrectId != null) "عالی بود قهرمان!" else null
        )
    }

    LaunchedEffect(selectedCorrectId) {
        if (selectedCorrectId != null) {
            delay(850)
            callbacks.onGameWon()
        }
    }
}

/**
 * 2. DragAndDropGame (Kid-friendly: tap an item to pick it up, then tap its matching basket!)
 */
@Composable
fun DragAndDropGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val placedMap = remember(config.id) { mutableStateMapOf<String, String>() }
    var selectedItemId by remember(config.id) { mutableStateOf<String?>(null) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }
    val remaining = config.options.filter { !placedMap.containsKey(it.id) }
    val allPlaced = remaining.isEmpty() && config.options.isNotEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        // Baskets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            config.baskets.forEachIndexed { idx, basket ->
                val basketColor = if (idx == 0) DanookPinkSoft else DanookTurquoiseSoft
                val borderColor = if (idx == 0) DanookPink else DanookTurquoise
                val itemsInBasket = config.options.filter { placedMap[it.id] == basket.id }
                Surface(
                    onClick = {
                        val chosenId = selectedItemId ?: return@Surface
                        val chosen = config.options.firstOrNull { it.id == chosenId } ?: return@Surface
                        if (chosen.basketId == basket.id) {
                            placedMap[chosen.id] = basket.id
                            selectedItemId = null
                            hint = null
                            callbacks.onCorrectAttempt()
                            callbacks.onMoodChange(DanookMood.HAPPY, "آفرین! جای درستش بود!")
                        } else {
                            hint = config.hint
                            callbacks.onGentleMistake(config.hint)
                            callbacks.onMoodChange(DanookMood.ENCOURAGING, "یه بار دیگه امتحان کن!")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 148.dp)
                        .testTag("basket_${basket.id}"),
                    shape = RoundedCornerShape(24.dp),
                    color = basketColor,
                    border = BorderStroke(if (selectedItemId != null) 3.5.dp else 2.dp, borderColor)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MediaSlot(basket.mediaId, basket.label, size = 46.dp)
                        Text(
                            basket.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkDark,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            itemsInBasket.forEach { inside ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.5.dp, DanookGreen)
                                ) {
                                    Text(
                                        inside.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Items to place
        if (remaining.isNotEmpty()) {
            Text(
                text = if (selectedItemId == null) "اول روی یکی از کارت‌ها بزن:" else "حالا روی سبد درستش بزن!",
                style = MaterialTheme.typography.labelMedium,
                color = DanookPurple,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                remaining.forEach { opt: GameOption ->
                    val isSelected = selectedItemId == opt.id
                    Surface(
                        onClick = {
                            selectedItemId = opt.id
                            callbacks.onSpeak(opt.label, opt.audioId)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 98.dp)
                            .testTag("drag_item_${opt.id}"),
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) DanookYellowSoft else Color.White,
                        border = BorderStroke(if (isSelected) 3.5.dp else 2.dp, if (isSelected) DanookYellow else SoftBorder),
                        shadowElevation = if (isSelected) 6.dp else 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            MediaSlot(opt.mediaId, opt.label, size = 48.dp)
                            Text(opt.label, style = MaterialTheme.typography.labelMedium, color = InkDark)
                        }
                    }
                }
            }
        }

        GentleFeedbackBanner(
            hintMessage = hint,
            successMessage = if (allPlaced) "همه کارت‌ها تو سبد درست قرار گرفتن!" else null
        )
    }

    LaunchedEffect(allPlaced) {
        if (allPlaced) {
            delay(850)
            callbacks.onGameWon()
        }
    }
}

/**
 * 3. MatchingPairsGame (Tap left/right cards to connect pairs with colored lines!)
 */
@Composable
fun MatchingPairsGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val shuffledRight = remember(config.id) { config.pairs.shuffled() }
    val matchedIds = remember(config.id) { mutableStateListOf<String>() }
    var selectedLeftId by remember(config.id) { mutableStateOf<String?>(null) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }
    val allMatched = matchedIds.size == config.pairs.size && config.pairs.isNotEmpty()
    val lineColors = listOf(DanookPink, DanookTurquoise, DanookPurple, DanookYellow)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle connector canvas drawn between matched rows
            Canvas(modifier = Modifier.matchParentSize()) {
                val count = config.pairs.size.coerceAtLeast(1)
                val rowHeight = size.height / count
                config.pairs.forEachIndexed { leftIdx, pair ->
                    if (pair.id in matchedIds) {
                        val rightIdx = shuffledRight.indexOfFirst { it.id == pair.id }
                        if (rightIdx >= 0) {
                            drawLine(
                                color = lineColors[leftIdx % lineColors.size],
                                start = Offset(size.width * 0.62f, rowHeight * (leftIdx + 0.5f)),
                                end = Offset(size.width * 0.38f, rowHeight * (rightIdx + 0.5f)),
                                strokeWidth = 10f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                config.pairs.forEachIndexed { idx, leftPair ->
                    val rightPair = shuffledRight[idx]
                    val leftMatched = leftPair.id in matchedIds
                    val rightMatched = rightPair.id in matchedIds
                    val leftSelected = selectedLeftId == leftPair.id

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Start (Right in RTL)
                        Surface(
                            onClick = {
                                if (!leftMatched) {
                                    selectedLeftId = leftPair.id
                                    callbacks.onSpeak(leftPair.leftLabel)
                                }
                            },
                            modifier = Modifier
                                .weight(0.38f)
                                .heightIn(min = 84.dp)
                                .testTag("pair_left_${leftPair.id}"),
                            shape = RoundedCornerShape(20.dp),
                            color = when {
                                leftMatched -> DanookGreenSoft
                                leftSelected -> DanookYellowSoft
                                else -> Color.White
                            },
                            border = BorderStroke(
                                if (leftSelected || leftMatched) 3.dp else 2.dp,
                                when {
                                    leftMatched -> DanookGreen
                                    leftSelected -> DanookYellow
                                    else -> SoftBorder
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                MediaSlot(leftPair.leftMediaId, leftPair.leftLabel, size = 44.dp)
                                Text(leftPair.leftLabel, style = MaterialTheme.typography.labelMedium, color = InkDark)
                            }
                        }

                        Spacer(modifier = Modifier.weight(0.24f))

                        // End (Left in RTL)
                        Surface(
                            onClick = {
                                val chosen = selectedLeftId ?: return@Surface
                                if (rightMatched) return@Surface
                                callbacks.onSpeak(rightPair.rightLabel)
                                if (chosen == rightPair.id) {
                                    matchedIds.add(rightPair.id)
                                    selectedLeftId = null
                                    hint = null
                                    callbacks.onCorrectAttempt()
                                    callbacks.onMoodChange(DanookMood.HAPPY, "جفتش پیدا شد!")
                                } else {
                                    hint = config.hint
                                    callbacks.onGentleMistake(config.hint)
                                    callbacks.onMoodChange(DanookMood.ENCOURAGING, "یه جفت دیگه رو امتحان کن!")
                                }
                            },
                            modifier = Modifier
                                .weight(0.38f)
                                .heightIn(min = 84.dp)
                                .testTag("pair_right_${rightPair.id}"),
                            shape = RoundedCornerShape(20.dp),
                            color = if (rightMatched) DanookGreenSoft else Color.White,
                            border = BorderStroke(if (rightMatched) 3.dp else 2.dp, if (rightMatched) DanookGreen else SoftBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                MediaSlot(rightPair.rightMediaId, rightPair.rightLabel, size = 44.dp)
                                Text(rightPair.rightLabel, style = MaterialTheme.typography.labelMedium, color = InkDark)
                            }
                        }
                    }
                }
            }
        }

        GentleFeedbackBanner(
            hintMessage = hint,
            successMessage = if (allMatched) "همه جفت‌ها وصل شدن! عالیه!" else null
        )
    }

    LaunchedEffect(allMatched) {
        if (allMatched) {
            delay(850)
            callbacks.onGameWon()
        }
    }
}

/**
 * 4. MemoryCardsGame (Flip cards with smooth 3D rotation to find matching pairs!)
 */
private data class MemoryTile(
    val uid: String,
    val pairId: String,
    val label: String,
    val mediaId: String
)

@Composable
fun MemoryCardsGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val deck = remember(config.id) {
        config.pairs.flatMap { p ->
            listOf(
                MemoryTile("${p.id}_a", p.id, p.leftLabel, p.leftMediaId),
                MemoryTile("${p.id}_b", p.id, p.rightLabel, p.rightMediaId)
            )
        }.shuffled()
    }
    val flippedUids = remember(config.id) { mutableStateListOf<String>() }
    val matchedPairIds = remember(config.id) { mutableStateListOf<String>() }
    var isBusy by remember(config.id) { mutableStateOf(false) }

    val allMatched = matchedPairIds.size == config.pairs.size && config.pairs.isNotEmpty()

    LaunchedEffect(flippedUids.size) {
        if (flippedUids.size == 2) {
            isBusy = true
            val t1 = deck.first { it.uid == flippedUids[0] }
            val t2 = deck.first { it.uid == flippedUids[1] }
            if (t1.pairId == t2.pairId) {
                delay(400)
                matchedPairIds.add(t1.pairId)
                callbacks.onCorrectAttempt()
                callbacks.onMoodChange(DanookMood.HAPPY, "حافظه‌ت عالیه!")
            } else {
                delay(900)
                callbacks.onGentleMistake(config.hint)
            }
            flippedUids.clear()
            isBusy = false
        }
    }

    LaunchedEffect(allMatched) {
        if (allMatched) {
            delay(850)
            callbacks.onGameWon()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        deck.chunked(3).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowTiles.forEach { tile ->
                    val isMatched = tile.pairId in matchedPairIds
                    val isFaceUp = isMatched || tile.uid in flippedUids
                    val rotation by animateFloatAsState(
                        targetValue = if (isFaceUp) 0f else 180f,
                        animationSpec = tween(320),
                        label = "flip_${tile.uid}"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.95f)
                            .graphicsLayer {
                                rotationY = rotation
                                cameraDistance = 12f * density
                            }
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                when {
                                    isMatched -> DanookGreenSoft
                                    isFaceUp -> Color.White
                                    else -> DanookPurple
                                }
                            )
                            .clickable(enabled = !isBusy && !isFaceUp) {
                                flippedUids.add(tile.uid)
                                callbacks.onSpeak(tile.label)
                            }
                            .testTag("memory_card_${tile.uid}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (rotation <= 90f) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(6.dp)
                            ) {
                                MediaSlot(tile.mediaId, tile.label, size = 50.dp)
                                Text(tile.label, style = MaterialTheme.typography.labelMedium, color = InkDark)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(DanookPurpleSoft.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("؟", style = MaterialTheme.typography.displayMedium, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        GentleFeedbackBanner(
            hintMessage = null,
            successMessage = if (allMatched) "همه جفت‌ها رو پیدا کردی!" else null
        )
    }
}
