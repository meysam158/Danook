package com.example.ui.games

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MiniGameConfig
import com.example.ui.components.DanookMood
import com.example.ui.components.MediaSlot
import com.example.ui.components.TactileButton
import com.example.ui.theme.DanookBlue
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookGreenDark
import com.example.ui.theme.DanookGreenSoft
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.InkDark
import com.example.ui.theme.SoftBorder
import com.example.util.toPersianDigits
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 5. LetterTracingGame — Finger tracing on Canvas with guided dashed stroke paths & sparkle trails!
 */
@Composable
fun LetterTracingGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val targetLetter = config.targetValue.ifBlank { "آ" }
    val drawnPoints = remember(config.id) { mutableStateListOf<Offset>() }
    var pathLengthAccum by remember(config.id) { mutableFloatStateOf(0f) }
    var traceCoverage by remember(config.id) { mutableFloatStateOf(0f) }
    val coveredGuideIndices = remember(config.id) { mutableStateListOf<Int>() }
    var completed by remember(config.id) { mutableStateOf(false) }

    LaunchedEffect(completed) {
        if (completed) {
            callbacks.onCorrectAttempt()
            callbacks.onMoodChange(DanookMood.HAPPY, "دست‌خطت خیلی قشنگه!")
            delay(850)
            callbacks.onGameWon()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .testTag("tracing_canvas"),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            border = BorderStroke(3.dp, if (completed) DanookGreen else DanookPink.copy(alpha = 0.6f)),
            shadowElevation = 3.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Big faded guide glyph underneath
                Text(
                    text = targetLetter,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 156.sp),
                    color = DanookPink.copy(alpha = 0.14f),
                    modifier = Modifier.align(Alignment.Center)
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(config.id, completed) {
                            if (completed) return@pointerInput
                            detectDragGestures(
                                onDragStart = { start ->
                                    drawnPoints.add(start)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val prev = drawnPoints.lastOrNull()
                                    val cur = change.position
                                    if (prev != null) {
                                        val dx = cur.x - prev.x
                                        val dy = cur.y - prev.y
                                        pathLengthAccum += kotlin.math.sqrt(dx * dx + dy * dy)
                                    }
                                    drawnPoints.add(cur)

                                    // Require the child's stroke to follow most of the visible guide,
                                    // rather than accepting an arbitrary long scribble.
                                    val guidePoints = guidePointsForLetter(
                                        targetLetter,
                                        size.width.toFloat(),
                                        size.height.toFloat()
                                    )
                                    guidePoints.forEachIndexed { index, guide ->
                                        if (index !in coveredGuideIndices) {
                                            val gx = cur.x - guide.x
                                            val gy = cur.y - guide.y
                                            if (gx * gx + gy * gy <= 38f * 38f) {
                                                coveredGuideIndices.add(index)
                                            }
                                        }
                                    }
                                    traceCoverage = coveredGuideIndices.size.toFloat() /
                                        guidePoints.size.coerceAtLeast(1)

                                    if (pathLengthAccum > 240f && traceCoverage >= 0.68f && !completed) {
                                        completed = true
                                    }
                                }
                            )
                        }
                ) {
                    val w = size.width; val h = size.height
                    // Guided dashed path per letter
                    val guidePath = Path().apply {
                        if (targetLetter == "ب") {
                            moveTo(w * 0.72f, h * 0.48f)
                            lineTo(w * 0.72f, h * 0.62f)
                            quadraticTo(w * 0.50f, h * 0.72f, w * 0.28f, h * 0.62f)
                            lineTo(w * 0.28f, h * 0.48f)
                        } else {
                            // Vertical stroke for آ + wavy hat above
                            moveTo(w * 0.50f, h * 0.30f)
                            lineTo(w * 0.50f, h * 0.78f)
                            moveTo(w * 0.34f, h * 0.22f)
                            quadraticTo(w * 0.43f, h * 0.12f, w * 0.50f, h * 0.20f)
                            quadraticTo(w * 0.57f, h * 0.28f, w * 0.66f, h * 0.16f)
                        }
                    }
                    drawPath(
                        path = guidePath,
                        color = DanookTurquoise.copy(alpha = 0.65f),
                        style = Stroke(
                            width = 14f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 18f))
                        )
                    )
                    if (targetLetter == "ب") {
                        drawCircle(DanookTurquoise.copy(alpha = 0.65f), radius = 14f, center = Offset(w * 0.50f, h * 0.80f))
                    }

                    // User sparkle stroke trail
                    if (drawnPoints.size > 1) {
                        val userPath = Path().apply {
                            moveTo(drawnPoints[0].x, drawnPoints[0].y)
                            for (i in 1 until drawnPoints.size) {
                                lineTo(drawnPoints[i].x, drawnPoints[i].y)
                            }
                        }
                        drawPath(
                            path = userPath,
                            color = if (completed) DanookGreen else DanookPink,
                            style = Stroke(width = 22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        // Sparkle dots along the trail
                        for (i in drawnPoints.indices step 5) {
                            drawCircle(DanookYellow, radius = 7f, center = drawnPoints[i])
                        }
                    }
                }
            }
        }

        // Progress bar toward completing stroke
        val progressFraction = traceCoverage.coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SoftBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(14.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (completed) DanookGreen else DanookTurquoise)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TactileButton(
                onClick = {
                    drawnPoints.clear()
                    pathLengthAccum = 0f
                    traceCoverage = 0f
                    coveredGuideIndices.clear()
                },
                backgroundColor = Color.White,
                borderColor = SoftBorder,
                contentColor = InkDark,
                minHeight = 52.dp,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("پاک کردن", style = MaterialTheme.typography.labelLarge)
            }
        }

        GentleFeedbackBanner(
            hintMessage = null,
            successMessage = if (completed) "آفرین! «$targetLetter» را عالی نوشتی!" else null
        )
    }
}

/**
 * 6. WordBuilderGame — Assemble Persian target word from letter tiles.
 */
@Composable
fun WordBuilderGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val target = config.targetValue
    val tilePool = remember(config.id) { config.letters.mapIndexed { idx, ch -> idx to ch }.shuffled() }
    val selectedIndices = remember(config.id) { mutableStateListOf<Int>() }
    val builtWord = selectedIndices.mapNotNull { idx -> tilePool.firstOrNull { it.first == idx }?.second }.joinToString("")
    var isWon by remember(config.id) { mutableStateOf(false) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(builtWord) {
        if (builtWord.length == target.length && target.isNotEmpty()) {
            if (builtWord == target) {
                isWon = true
                hint = null
                callbacks.onCorrectAttempt()
                callbacks.onMoodChange(DanookMood.HAPPY, "واژه «$target» ساخته شد!")
                delay(900)
                callbacks.onGameWon()
            } else {
                hint = config.hint
                callbacks.onGentleMistake(config.hint)
                callbacks.onMoodChange(DanookMood.ENCOURAGING, "نزدیک بود! دوباره بچین")
                delay(700)
                selectedIndices.clear()
            }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        GameInstructionHeader(config, callbacks)

        if (config.mediaId.isNotBlank()) {
            MediaSlot(config.mediaId, target, size = 84.dp)
        }

        // Target Letter Slots (RTL order automatically!)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(target.length) { slotIndex ->
                val ch = builtWord.getOrNull(slotIndex)?.toString() ?: ""
                Surface(
                    modifier = Modifier.size(62.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isWon) DanookGreenSoft else Color.White,
                    border = BorderStroke(3.dp, if (isWon) DanookGreen else DanookTurquoise)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(ch, style = MaterialTheme.typography.displaySmall, color = InkDark)
                    }
                }
            }
        }

        // Tile pool
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            tilePool.forEach { (id, letter) ->
                val used = id in selectedIndices
                TactileButton(
                    onClick = {
                        if (!used && !isWon && selectedIndices.size < target.length) {
                            selectedIndices.add(id)
                            callbacks.onSpeak(letter)
                        }
                    },
                    enabled = !used && !isWon,
                    backgroundColor = DanookYellow,
                    borderColor = DanookOrange,
                    contentColor = InkDark,
                    minHeight = 60.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "word_tile_$id"
                ) {
                    Text(letter, style = MaterialTheme.typography.displaySmall)
                }
            }
        }

        if (selectedIndices.isNotEmpty() && !isWon) {
            Surface(
                onClick = { selectedIndices.removeAt(selectedIndices.lastIndex) },
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(2.dp, SoftBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Backspace, contentDescription = null, tint = InkDark)
                    Spacer(Modifier.width(6.dp))
                    Text("حذف آخرین حرف", style = MaterialTheme.typography.labelMedium, color = InkDark)
                }
            }
        }

        GentleFeedbackBanner(hintMessage = hint, successMessage = if (isWon) "آفرین! «$target» درست ساخته شد!" else null)
    }
}

/**
 * 7. ListenAndChooseGame — Big friendly replay button + illustrated options.
 */
@Composable
fun ListenAndChooseGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    var winnerId by remember(config.id) { mutableStateOf<String?>(null) }
    var hint by remember(config.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(config.id) {
        callbacks.onSpeak(config.instruction, config.audioId)
    }
    LaunchedEffect(winnerId) {
        if (winnerId != null) {
            delay(850)
            callbacks.onGameWon()
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        GameInstructionHeader(config, callbacks)

        // Extra-big replay button
        TactileButton(
            onClick = { callbacks.onSpeak(config.targetValue.ifBlank { config.instruction }, config.audioId) },
            backgroundColor = DanookTurquoise,
            borderColor = DanookTurquoiseDark,
            minHeight = 68.dp,
            modifier = Modifier.fillMaxWidth(0.75f),
            testTag = "big_replay_audio"
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Text("دوباره گوش بده", style = MaterialTheme.typography.headlineMedium)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            config.options.forEach { opt ->
                val isWinner = winnerId == opt.id
                Surface(
                    onClick = {
                        if (winnerId != null) return@Surface
                        callbacks.onSpeak(opt.label, opt.audioId)
                        if (opt.isCorrect) {
                            winnerId = opt.id
                            hint = null
                            callbacks.onCorrectAttempt()
                            callbacks.onMoodChange(DanookMood.HAPPY, "گوشت خیلی تیزه!")
                        } else {
                            hint = config.hint
                            callbacks.onGentleMistake(config.hint)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 128.dp)
                        .testTag("listen_opt_${opt.id}"),
                    shape = RoundedCornerShape(22.dp),
                    color = if (isWinner) DanookGreenSoft else Color.White,
                    border = BorderStroke(if (isWinner) 3.5.dp else 2.dp, if (isWinner) DanookGreen else SoftBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        MediaSlot(opt.mediaId, opt.label, size = 64.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(opt.label, style = MaterialTheme.typography.titleSmall, color = InkDark, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        GentleFeedbackBanner(hintMessage = hint, successMessage = if (winnerId != null) "عالی گوش دادی!" else null)
    }
}

/**
 * 10. BalloonPopGame — Gently floating balloons (no stressful speed, no game over!)
 */
@Composable
fun BalloonPopGame(
    config: MiniGameConfig,
    callbacks: MiniGameCallbacks
) {
    val poppedIds = remember(config.id) { mutableStateListOf<String>() }
    val targetTotal = config.options.count { it.isCorrect }
    val targetPopped = config.options.count { it.isCorrect && it.id in poppedIds }
    val isWon = targetTotal > 0 && targetPopped >= targetTotal
    var hint by remember(config.id) { mutableStateOf<String?>(null) }

    val infinite = rememberInfiniteTransition(label = "balloon_float")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "drift"
    )

    val balloonColors = listOf(DanookPink, DanookTurquoise, DanookYellow, DanookPurple, DanookBlue, DanookOrange)

    LaunchedEffect(isWon) {
        if (isWon) {
            callbacks.onMoodChange(DanookMood.VICTORY_DANCE, "همه بادکنک‌های درست رو ترکوندی!")
            delay(850)
            callbacks.onGameWon()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        GameInstructionHeader(config, callbacks)

        Text(
            text = "باقی‌مانده: ${(targetTotal - targetPopped).coerceAtLeast(0).toPersianDigits()} بادکنک «${config.targetValue}»",
            style = MaterialTheme.typography.titleSmall,
            color = DanookPurple,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        config.options.chunked(3).forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth().height(110.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowItems.forEachIndexed { colIdx, opt ->
                    val globalIdx = rowIdx * 3 + colIdx
                    val popped = opt.id in poppedIds
                    val bobOffset = (sin(drift + globalIdx * 1.1f) * 10f).roundToInt()

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(0, bobOffset) }
                            .size(84.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!popped) {
                            Surface(
                                onClick = {
                                    callbacks.onSpeak(opt.label)
                                    if (opt.isCorrect) {
                                        poppedIds.add(opt.id)
                                        hint = null
                                        callbacks.onCorrectAttempt()
                                    } else {
                                        hint = config.hint
                                        callbacks.onGentleMistake(config.hint)
                                    }
                                },
                                shape = CircleShape,
                                color = balloonColors[globalIdx % balloonColors.size],
                                shadowElevation = 4.dp,
                                border = BorderStroke(2.5.dp, Color.White.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .size(78.dp)
                                    .testTag("balloon_${opt.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = opt.label,
                                        style = MaterialTheme.typography.displaySmall,
                                        color = if (balloonColors[globalIdx % balloonColors.size] == DanookYellow) InkDark else Color.White
                                    )
                                }
                            }
                        } else {
                            Text("✨", fontSize = 28.sp)
                        }
                    }
                }
            }
        }

        GentleFeedbackBanner(hintMessage = hint, successMessage = if (isWon) "هورا! عالی ترکوندی!" else null)
    }
}

private fun guidePointsForLetter(letter: String, width: Float, height: Float): List<Offset> {
    val points = mutableListOf<Offset>()

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, steps: Int = 12) {
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            points += Offset(
                x = (x1 + (x2 - x1) * t) * width,
                y = (y1 + (y2 - y1) * t) * height
            )
        }
    }

    fun quadratic(
        x1: Float, y1: Float,
        cx: Float, cy: Float,
        x2: Float, y2: Float,
        steps: Int = 12
    ) {
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val oneMinusT = 1f - t
            val x = oneMinusT * oneMinusT * x1 + 2f * oneMinusT * t * cx + t * t * x2
            val y = oneMinusT * oneMinusT * y1 + 2f * oneMinusT * t * cy + t * t * y2
            points += Offset(x * width, y * height)
        }
    }

    if (letter == "ب") {
        line(0.72f, 0.48f, 0.72f, 0.62f)
        quadratic(0.72f, 0.62f, 0.50f, 0.72f, 0.28f, 0.62f)
        line(0.28f, 0.62f, 0.28f, 0.48f)
        points += Offset(0.50f * width, 0.80f * height)
    } else {
        line(0.50f, 0.30f, 0.50f, 0.78f)
        quadratic(0.34f, 0.22f, 0.43f, 0.12f, 0.50f, 0.20f)
        quadratic(0.50f, 0.20f, 0.57f, 0.28f, 0.66f, 0.16f)
    }

    return points
}

