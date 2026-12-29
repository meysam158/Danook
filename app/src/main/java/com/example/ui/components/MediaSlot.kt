package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DanookBlue
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.InkDark
import com.example.util.toPersianDigits

/**
 * MediaSlot Composable:
 * Supports rich built-in Canvas vector illustrations right now AND provides an explicit
 * local-asset / DLC-video slot contract keyed by `mediaId`.
 */
@Composable
fun MediaSlot(
    mediaId: String,
    contentDescription: String = mediaId,
    size: Dp = 76.dp,
    backgroundColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(18.dp))
            .background(backgroundColor)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        if (mediaId.startsWith("number_")) {
            val digit = mediaId.removePrefix("number_").toIntOrNull() ?: 1
            val bg = when (digit % 5) {
                1 -> DanookPink
                2 -> DanookTurquoise
                3 -> DanookPurple
                4 -> DanookOrange
                else -> DanookGreen
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = digit.toPersianDigits(),
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = (size.value * 0.56f).sp),
                    color = Color.White
                )
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                when (mediaId) {
                    "apple" -> drawApple()
                    "book" -> drawBook()
                    "pencil" -> drawPencil()
                    "bag" -> drawBag()
                    "school" -> drawSchool()
                    "sun" -> drawSun()
                    "cloud" -> drawCloud()
                    "water" -> drawWaterDrop()
                    "tree" -> drawTree()
                    "flower" -> drawFlower()
                    "star" -> drawStarIcon(DanookYellow)
                    "ball" -> drawBall()
                    "fish" -> drawFish()
                    "bird" -> drawBird()
                    "butterfly" -> drawButterfly()
                    "house" -> drawHouse()
                    "train" -> drawTrain()
                    "cookie" -> drawCookie()
                    "milk" -> drawMilk()
                    "bread" -> drawBread()
                    "teddy" -> drawTeddy()
                    "toy_car" -> drawToyCar()
                    "hat_crown", "crown" -> drawCrownIcon()
                    "hat_bow" -> drawBowIcon()
                    "hat_cap" -> drawCapIcon()
                    "hat_wizard" -> drawWizardHatIcon()
                    "hat_party" -> drawPartyHatIcon()
                    "glasses_round" -> drawGlassesIcon(InkDark)
                    "glasses_star" -> drawGlassesIcon(DanookYellow)
                    "scarf_teal" -> drawScarfIcon(DanookTurquoise)
                    "scarf_purple" -> drawScarfIcon(DanookPurple)
                    "scarf_red" -> drawScarfIcon(DanookPink)
                    "coin" -> drawCoinIcon()
                    "trophy" -> drawTrophyIcon()
                    "smile" -> drawSmileIcon()
                    else -> drawStarIcon(DanookTurquoise)
                }
            }
        }
    }
}

private fun DrawScope.drawApple() {
    val w = size.width; val h = size.height
    drawLine(Color(0xFF7B4B2A), Offset(w * 0.5f, h * 0.24f), Offset(w * 0.54f, h * 0.08f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    drawOval(DanookGreen, Offset(w * 0.52f, h * 0.08f), Size(w * 0.28f, h * 0.16f))
    drawCircle(Color(0xFFFF4D6D), radius = w * 0.34f, center = Offset(w * 0.38f, h * 0.56f))
    drawCircle(Color(0xFFFF4D6D), radius = w * 0.34f, center = Offset(w * 0.62f, h * 0.56f))
    drawOval(Color.White.copy(alpha = 0.45f), Offset(w * 0.24f, h * 0.36f), Size(w * 0.18f, h * 0.22f))
}

private fun DrawScope.drawBook() {
    val w = size.width; val h = size.height
    drawRoundRect(DanookPink, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.76f), CornerRadius(w * 0.10f))
    drawRoundRect(Color.White, Offset(w * 0.24f, h * 0.22f), Size(w * 0.54f, h * 0.60f), CornerRadius(w * 0.06f))
    drawLine(DanookPink, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.68f, h * 0.38f), strokeWidth = h * 0.06f, cap = StrokeCap.Round)
    drawLine(DanookTurquoise, Offset(w * 0.32f, h * 0.54f), Offset(w * 0.62f, h * 0.54f), strokeWidth = h * 0.06f, cap = StrokeCap.Round)
    drawLine(DanookYellow, Offset(w * 0.32f, h * 0.68f), Offset(w * 0.54f, h * 0.68f), strokeWidth = h * 0.06f, cap = StrokeCap.Round)
}

private fun DrawScope.drawPencil() {
    val w = size.width; val h = size.height
    drawRoundRect(DanookYellow, Offset(w * 0.30f, h * 0.18f), Size(w * 0.40f, h * 0.52f), CornerRadius(w * 0.08f))
    drawRoundRect(DanookPink, Offset(w * 0.30f, h * 0.08f), Size(w * 0.40f, h * 0.14f), CornerRadius(w * 0.08f))
    val tip = Path().apply {
        moveTo(w * 0.30f, h * 0.70f); lineTo(w * 0.70f, h * 0.70f); lineTo(w * 0.50f, h * 0.94f); close()
    }
    drawPath(tip, Color(0xFFFFD6A5))
    val lead = Path().apply {
        moveTo(w * 0.43f, h * 0.85f); lineTo(w * 0.57f, h * 0.85f); lineTo(w * 0.50f, h * 0.94f); close()
    }
    drawPath(lead, InkDark)
}

private fun DrawScope.drawBag() {
    val w = size.width; val h = size.height
    drawArc(DanookBlue, 180f, 180f, false, Offset(w * 0.32f, h * 0.08f), Size(w * 0.36f, h * 0.28f), style = Stroke(w * 0.08f, cap = StrokeCap.Round))
    drawRoundRect(DanookTurquoise, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.68f), CornerRadius(w * 0.18f))
    drawRoundRect(DanookYellow, Offset(w * 0.26f, h * 0.52f), Size(w * 0.48f, h * 0.28f), CornerRadius(w * 0.10f))
    drawCircle(DanookPink, w * 0.05f, Offset(w * 0.5f, h * 0.62f))
}

private fun DrawScope.drawSchool() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFFE5A3), Offset(w * 0.12f, h * 0.40f), Size(w * 0.76f, h * 0.50f), CornerRadius(w * 0.08f))
    val roof = Path().apply { moveTo(w * 0.06f, h * 0.42f); lineTo(w * 0.5f, h * 0.14f); lineTo(w * 0.94f, h * 0.42f); close() }
    drawPath(roof, DanookPink)
    drawRoundRect(DanookTurquoise, Offset(w * 0.40f, h * 0.60f), Size(w * 0.20f, h * 0.30f), CornerRadius(w * 0.06f))
    drawCircle(Color.White, w * 0.08f, Offset(w * 0.26f, h * 0.58f))
    drawCircle(Color.White, w * 0.08f, Offset(w * 0.74f, h * 0.58f))
    drawCircle(DanookYellow, w * 0.06f, Offset(w * 0.5f, h * 0.30f))
}

private fun DrawScope.drawSun() {
    val w = size.width; val h = size.height
    drawCircle(DanookYellow.copy(alpha = 0.35f), w * 0.44f, Offset(w * 0.5f, h * 0.5f))
    drawCircle(DanookYellow, w * 0.30f, Offset(w * 0.5f, h * 0.5f))
    drawCircle(DanookOrange.copy(alpha = 0.5f), w * 0.24f, Offset(w * 0.5f, h * 0.5f), style = Stroke(w * 0.04f))
}

private fun DrawScope.drawCloud() {
    val w = size.width; val h = size.height
    val c = Color(0xFFB3E5FC)
    drawCircle(c, w * 0.22f, Offset(w * 0.30f, h * 0.56f))
    drawCircle(c, w * 0.28f, Offset(w * 0.52f, h * 0.44f))
    drawCircle(c, w * 0.20f, Offset(w * 0.72f, h * 0.58f))
    drawRoundRect(c, Offset(w * 0.24f, h * 0.52f), Size(w * 0.54f, h * 0.26f), CornerRadius(w * 0.14f))
}

private fun DrawScope.drawWaterDrop() {
    val w = size.width; val h = size.height
    val drop = Path().apply {
        moveTo(w * 0.5f, h * 0.08f)
        cubicTo(w * 0.88f, h * 0.50f, w * 0.86f, h * 0.88f, w * 0.5f, h * 0.90f)
        cubicTo(w * 0.14f, h * 0.88f, w * 0.12f, h * 0.50f, w * 0.5f, h * 0.08f)
        close()
    }
    drawPath(drop, DanookBlue)
    drawOval(Color.White.copy(alpha = 0.5f), Offset(w * 0.32f, h * 0.48f), Size(w * 0.12f, h * 0.22f))
}

private fun DrawScope.drawTree() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFF9C6644), Offset(w * 0.42f, h * 0.56f), Size(w * 0.16f, h * 0.34f), CornerRadius(w * 0.05f))
    drawCircle(DanookGreen, w * 0.28f, Offset(w * 0.50f, h * 0.36f))
    drawCircle(Color(0xFF5AD990), w * 0.20f, Offset(w * 0.34f, h * 0.46f))
    drawCircle(Color(0xFF5AD990), w * 0.20f, Offset(w * 0.66f, h * 0.46f))
}

private fun DrawScope.drawFlower() {
    val w = size.width; val h = size.height
    val cx = w * 0.5f; val cy = h * 0.48f
    drawLine(DanookGreen, Offset(cx, cy), Offset(cx, h * 0.92f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    val pr = w * 0.17f
    listOf(Offset(0f, -pr), Offset(0f, pr), Offset(-pr, 0f), Offset(pr, 0f)).forEach { off ->
        drawCircle(DanookPink, pr, Offset(cx + off.x, cy + off.y))
    }
    drawCircle(DanookYellow, w * 0.14f, Offset(cx, cy))
}

private fun DrawScope.drawStarIcon(color: Color) {
    val cx = size.width * 0.5f; val cy = size.height * 0.5f; val r = size.width * 0.42f
    val path = Path().apply {
        moveTo(cx, cy - r)
        quadraticTo(cx + r * 0.25f, cy - r * 0.25f, cx + r, cy)
        quadraticTo(cx + r * 0.25f, cy + r * 0.25f, cx, cy + r)
        quadraticTo(cx - r * 0.25f, cy + r * 0.25f, cx - r, cy)
        quadraticTo(cx - r * 0.25f, cy - r * 0.25f, cx, cy - r)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawBall() {
    val w = size.width; val h = size.height
    drawCircle(DanookPink, w * 0.40f, Offset(w * 0.5f, h * 0.5f))
    drawArc(DanookYellow, 30f, 120f, true, Offset(w * 0.10f, h * 0.10f), Size(w * 0.80f, h * 0.80f))
    drawCircle(Color.White, w * 0.12f, Offset(w * 0.5f, h * 0.5f))
}

private fun DrawScope.drawFish() {
    val w = size.width; val h = size.height
    val tail = Path().apply { moveTo(w * 0.68f, h * 0.5f); lineTo(w * 0.94f, h * 0.28f); lineTo(w * 0.94f, h * 0.72f); close() }
    drawPath(tail, DanookOrange)
    drawOval(DanookTurquoise, Offset(w * 0.10f, h * 0.26f), Size(w * 0.64f, h * 0.48f))
    drawCircle(Color.White, w * 0.08f, Offset(w * 0.28f, h * 0.44f))
    drawCircle(InkDark, w * 0.04f, Offset(w * 0.26f, h * 0.44f))
}

private fun DrawScope.drawBird() {
    val w = size.width; val h = size.height
    drawOval(DanookBlue, Offset(w * 0.20f, h * 0.30f), Size(w * 0.58f, h * 0.48f))
    drawOval(Color(0xFF90CAF9), Offset(w * 0.38f, h * 0.44f), Size(w * 0.32f, h * 0.22f))
    val beak = Path().apply { moveTo(w * 0.22f, h * 0.46f); lineTo(w * 0.08f, h * 0.52f); lineTo(w * 0.22f, h * 0.58f); close() }
    drawPath(beak, DanookOrange)
    drawCircle(Color.White, w * 0.07f, Offset(w * 0.32f, h * 0.42f))
    drawCircle(InkDark, w * 0.035f, Offset(w * 0.30f, h * 0.42f))
}

private fun DrawScope.drawButterfly() {
    val w = size.width; val h = size.height
    drawOval(DanookPurple, Offset(w * 0.10f, h * 0.20f), Size(w * 0.38f, h * 0.36f))
    drawOval(DanookPurple, Offset(w * 0.52f, h * 0.20f), Size(w * 0.38f, h * 0.36f))
    drawOval(DanookPink, Offset(w * 0.18f, h * 0.50f), Size(w * 0.28f, h * 0.30f))
    drawOval(DanookPink, Offset(w * 0.54f, h * 0.50f), Size(w * 0.28f, h * 0.30f))
    drawRoundRect(InkDark, Offset(w * 0.45f, h * 0.24f), Size(w * 0.10f, h * 0.54f), CornerRadius(w * 0.05f))
}

private fun DrawScope.drawHouse() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFFFF3CC), Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.46f), CornerRadius(w * 0.06f))
    val roof = Path().apply { moveTo(w * 0.08f, h * 0.48f); lineTo(w * 0.5f, h * 0.12f); lineTo(w * 0.92f, h * 0.48f); close() }
    drawPath(roof, DanookOrange)
    drawRoundRect(DanookPurple, Offset(w * 0.40f, h * 0.62f), Size(w * 0.20f, h * 0.28f), CornerRadius(w * 0.05f))
}

private fun DrawScope.drawTrain() {
    val w = size.width; val h = size.height
    drawRoundRect(DanookTurquoise, Offset(w * 0.10f, h * 0.34f), Size(w * 0.80f, h * 0.42f), CornerRadius(w * 0.10f))
    drawRoundRect(DanookPink, Offset(w * 0.60f, h * 0.18f), Size(w * 0.26f, h * 0.22f), CornerRadius(w * 0.06f))
    drawRoundRect(Color.White, Offset(w * 0.65f, h * 0.23f), Size(w * 0.16f, h * 0.12f), CornerRadius(w * 0.03f))
    drawRoundRect(DanookOrange, Offset(w * 0.20f, h * 0.18f), Size(w * 0.14f, h * 0.20f), CornerRadius(w * 0.04f))
    drawCircle(InkDark, w * 0.11f, Offset(w * 0.28f, h * 0.78f))
    drawCircle(InkDark, w * 0.11f, Offset(w * 0.72f, h * 0.78f))
}

private fun DrawScope.drawCookie() {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFD99A5B), w * 0.40f, Offset(w * 0.5f, h * 0.5f))
    listOf(Offset(0.36f, 0.38f), Offset(0.62f, 0.40f), Offset(0.48f, 0.62f), Offset(0.34f, 0.64f), Offset(0.66f, 0.60f)).forEach { pt ->
        drawCircle(Color(0xFF5D3A1A), w * 0.06f, Offset(w * pt.x, h * pt.y))
    }
}

private fun DrawScope.drawMilk() {
    val w = size.width; val h = size.height
    drawRoundRect(Color.White, Offset(w * 0.26f, h * 0.24f), Size(w * 0.48f, h * 0.66f), CornerRadius(w * 0.08f))
    drawRoundRect(DanookBlue, Offset(w * 0.26f, h * 0.44f), Size(w * 0.48f, h * 0.24f), CornerRadius(w * 0.04f))
    drawRoundRect(DanookTurquoise, Offset(w * 0.34f, h * 0.10f), Size(w * 0.32f, h * 0.14f), CornerRadius(w * 0.06f))
    drawRoundRect(Color(0xFFB3E5FC), Offset(w * 0.26f, h * 0.24f), Size(w * 0.48f, h * 0.66f), CornerRadius(w * 0.08f), style = Stroke(w * 0.04f))
}

private fun DrawScope.drawBread() {
    val w = size.width; val h = size.height
    drawRoundRect(Color(0xFFE0A458), Offset(w * 0.12f, h * 0.34f), Size(w * 0.76f, h * 0.44f), CornerRadius(w * 0.22f))
    drawOval(Color(0xFFFFD6A5), Offset(w * 0.22f, h * 0.40f), Size(w * 0.56f, h * 0.20f))
}

private fun DrawScope.drawTeddy() {
    val w = size.width; val h = size.height
    val brown = Color(0xFFC4824E)
    drawCircle(brown, w * 0.14f, Offset(w * 0.28f, h * 0.24f))
    drawCircle(brown, w * 0.14f, Offset(w * 0.72f, h * 0.24f))
    drawCircle(brown, w * 0.32f, Offset(w * 0.50f, h * 0.52f))
    drawOval(Color(0xFFFFDFC4), Offset(w * 0.36f, h * 0.52f), Size(w * 0.28f, h * 0.22f))
    drawCircle(InkDark, w * 0.045f, Offset(w * 0.38f, h * 0.46f))
    drawCircle(InkDark, w * 0.045f, Offset(w * 0.62f, h * 0.46f))
    drawCircle(InkDark, w * 0.05f, Offset(w * 0.50f, h * 0.58f))
}

private fun DrawScope.drawToyCar() {
    val w = size.width; val h = size.height
    drawRoundRect(DanookPink, Offset(w * 0.10f, h * 0.44f), Size(w * 0.80f, h * 0.30f), CornerRadius(w * 0.12f))
    drawRoundRect(DanookBlue, Offset(w * 0.24f, h * 0.24f), Size(w * 0.48f, h * 0.26f), CornerRadius(w * 0.10f))
    drawCircle(InkDark, w * 0.12f, Offset(w * 0.28f, h * 0.76f))
    drawCircle(InkDark, w * 0.12f, Offset(w * 0.72f, h * 0.76f))
}

private fun DrawScope.drawCrownIcon() {
    val w = size.width; val h = size.height
    val path = Path().apply {
        moveTo(w * 0.12f, h * 0.76f); lineTo(w * 0.12f, h * 0.30f); lineTo(w * 0.34f, h * 0.52f)
        lineTo(w * 0.5f, h * 0.20f); lineTo(w * 0.66f, h * 0.52f); lineTo(w * 0.88f, h * 0.30f); lineTo(w * 0.88f, h * 0.76f); close()
    }
    drawPath(path, DanookYellow)
    drawPath(path, DanookOrange, style = Stroke(w * 0.04f, join = StrokeJoin.Round))
}

private fun DrawScope.drawBowIcon() {
    val w = size.width; val h = size.height
    val left = Path().apply { moveTo(w * 0.5f, h * 0.5f); lineTo(w * 0.12f, h * 0.24f); lineTo(w * 0.12f, h * 0.76f); close() }
    val right = Path().apply { moveTo(w * 0.5f, h * 0.5f); lineTo(w * 0.88f, h * 0.24f); lineTo(w * 0.88f, h * 0.76f); close() }
    drawPath(left, DanookPink); drawPath(right, DanookPink)
    drawCircle(DanookYellow, w * 0.12f, Offset(w * 0.5f, h * 0.5f))
}

private fun DrawScope.drawCapIcon() {
    val w = size.width; val h = size.height
    drawArc(DanookTurquoise, 180f, 180f, true, Offset(w * 0.16f, h * 0.24f), Size(w * 0.66f, h * 0.66f))
    drawRoundRect(DanookBlue, Offset(w * 0.14f, h * 0.56f), Size(w * 0.78f, h * 0.14f), CornerRadius(w * 0.07f))
}

private fun DrawScope.drawWizardHatIcon() {
    val w = size.width; val h = size.height
    val path = Path().apply { moveTo(w * 0.18f, h * 0.72f); lineTo(w * 0.5f, h * 0.14f); lineTo(w * 0.82f, h * 0.72f); close() }
    drawPath(path, DanookPurple)
    drawOval(DanookPurple, Offset(w * 0.08f, h * 0.66f), Size(w * 0.84f, h * 0.18f))
    drawCircle(DanookYellow, w * 0.08f, Offset(w * 0.5f, h * 0.48f))
}

private fun DrawScope.drawPartyHatIcon() {
    val w = size.width; val h = size.height
    val path = Path().apply { moveTo(w * 0.22f, h * 0.80f); lineTo(w * 0.5f, h * 0.18f); lineTo(w * 0.78f, h * 0.80f); close() }
    drawPath(path, DanookOrange)
    drawCircle(DanookYellow, w * 0.10f, Offset(w * 0.5f, h * 0.18f))
}

private fun DrawScope.drawGlassesIcon(color: Color) {
    val w = size.width; val h = size.height
    drawCircle(color, w * 0.20f, Offset(w * 0.28f, h * 0.52f), style = Stroke(w * 0.06f))
    drawCircle(color, w * 0.20f, Offset(w * 0.72f, h * 0.52f), style = Stroke(w * 0.06f))
    drawLine(color, Offset(w * 0.48f, h * 0.52f), Offset(w * 0.52f, h * 0.52f), strokeWidth = w * 0.06f)
}

private fun DrawScope.drawScarfIcon(color: Color) {
    val w = size.width; val h = size.height
    drawRoundRect(color, Offset(w * 0.14f, h * 0.30f), Size(w * 0.72f, h * 0.24f), CornerRadius(w * 0.10f))
    drawRoundRect(color.copy(alpha = 0.85f), Offset(w * 0.56f, h * 0.46f), Size(w * 0.22f, h * 0.40f), CornerRadius(w * 0.08f))
}

private fun DrawScope.drawCoinIcon() {
    val w = size.width; val h = size.height
    drawCircle(DanookOrange, w * 0.42f, Offset(w * 0.5f, h * 0.5f))
    drawCircle(DanookYellow, w * 0.34f, Offset(w * 0.5f, h * 0.5f))
}

private fun DrawScope.drawTrophyIcon() {
    val w = size.width; val h = size.height
    drawRoundRect(DanookYellow, Offset(w * 0.24f, h * 0.16f), Size(w * 0.52f, h * 0.44f), CornerRadius(w * 0.16f))
    drawRoundRect(DanookOrange, Offset(w * 0.42f, h * 0.58f), Size(w * 0.16f, h * 0.18f), CornerRadius(w * 0.04f))
    drawRoundRect(DanookOrange, Offset(w * 0.28f, h * 0.74f), Size(w * 0.44f, h * 0.12f), CornerRadius(w * 0.06f))
}

private fun DrawScope.drawSmileIcon() {
    val w = size.width; val h = size.height
    drawCircle(DanookYellow, w * 0.40f, Offset(w * 0.5f, h * 0.5f))
    drawCircle(InkDark, w * 0.06f, Offset(w * 0.36f, h * 0.40f))
    drawCircle(InkDark, w * 0.06f, Offset(w * 0.64f, h * 0.40f))
    val smile = Path().apply {
        moveTo(w * 0.30f, h * 0.58f)
        quadraticTo(w * 0.50f, h * 0.78f, w * 0.70f, h * 0.58f)
    }
    drawPath(smile, InkDark, style = Stroke(w * 0.06f, cap = StrokeCap.Round))
}
