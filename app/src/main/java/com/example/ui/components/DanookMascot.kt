package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DanookBlue
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkDark
import com.example.ui.theme.DanookPinkLight
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.InkDark
import com.example.ui.theme.SoftBorder
import kotlin.math.sin

enum class DanookMood {
    IDLE,
    WAVE,
    HAPPY,
    THINKING,
    ENCOURAGING,
    VICTORY_DANCE,
    SLEEPING
}

enum class DanookAccessory(val id: String, val labelPersian: String) {
    NONE("none", "بدون اکسسوری"),
    CROWN("crown", "تاج طلایی"),
    BOW("bow", "پاپیون شاد"),
    CAP("cap", "کلاه آفتابی"),
    WIZARD_HAT("wizard", "کلاه جادویی"),
    PARTY_HAT("party", "کلاه جشن")
}

fun accessoryFromId(id: String): DanookAccessory =
    DanookAccessory.entries.firstOrNull { it.id == id } ?: DanookAccessory.CROWN

fun accessoryTintFromId(colorId: String): Color = when (colorId) {
    "yellow" -> DanookYellow
    "turquoise" -> DanookTurquoise
    "purple" -> DanookPurple
    "pink" -> DanookPink
    "blue" -> DanookBlue
    "orange" -> DanookOrange
    else -> DanookYellow
}

/**
 * Pure Jetpack Compose Canvas vector mascot: "دانوک" (Danook)
 * Adorable chubby pink chick with 7 smoothly animated states & customizable accessories.
 */
@Composable
fun DanookMascot(
    mood: DanookMood = DanookMood.IDLE,
    accessoryId: String = "crown",
    accessoryColorId: String = "yellow",
    glassesId: String = "none",
    scarfId: String = "none",
    size: Dp = 140.dp,
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.LocalSeniorMode.current) return

    val infinite = rememberInfiniteTransition(label = "danook_anim")

    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (mood == DanookMood.SLEEPING) 2200 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    val fastCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fastCycle"
    )

    val blinkProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val zzzPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "zzz"
    )

    val accessoryColor = accessoryTintFromId(accessoryColorId)
    val accessory = accessoryFromId(accessoryId)
    val isBlinking = mood != DanookMood.SLEEPING && mood != DanookMood.HAPPY && blinkProgress in 0.92f..0.98f

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "دانوک، دوست جوجه‌ای صورتی" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.56f
            val bodyRx = w * 0.36f
            val bodyRy = h * 0.32f

            // Dynamic motion offsets per state
            val bobY = when (mood) {
                DanookMood.IDLE -> -breath * h * 0.025f
                DanookMood.WAVE -> -breath * h * 0.03f
                DanookMood.HAPPY -> -fastCycle * h * 0.075f
                DanookMood.THINKING -> -breath * h * 0.015f
                DanookMood.ENCOURAGING -> sin(breath * Math.PI).toFloat() * h * 0.025f
                DanookMood.VICTORY_DANCE -> -fastCycle * h * 0.095f
                DanookMood.SLEEPING -> breath * h * 0.018f
            }

            val tiltDeg = when (mood) {
                DanookMood.IDLE -> (breath - 0.5f) * 3f
                DanookMood.WAVE -> (fastCycle - 0.5f) * 5f
                DanookMood.HAPPY -> (fastCycle - 0.5f) * 7f
                DanookMood.THINKING -> 10f + (breath - 0.5f) * 3f
                DanookMood.ENCOURAGING -> (breath - 0.5f) * 8f
                DanookMood.VICTORY_DANCE -> (fastCycle - 0.5f) * 16f
                DanookMood.SLEEPING -> -5f + breath * 2f
            }

            val leftWingAngle = when (mood) {
                DanookMood.WAVE -> -48f - fastCycle * 36f
                DanookMood.VICTORY_DANCE -> -20f - fastCycle * 55f
                DanookMood.HAPPY -> -24f - fastCycle * 22f
                DanookMood.ENCOURAGING -> -18f - breath * 18f
                DanookMood.SLEEPING -> 12f
                else -> -8f - breath * 8f
            }

            val rightWingAngle = when (mood) {
                DanookMood.VICTORY_DANCE -> 20f + fastCycle * 55f
                DanookMood.HAPPY -> 24f + fastCycle * 22f
                DanookMood.ENCOURAGING -> 28f + breath * 18f
                DanookMood.SLEEPING -> -12f
                else -> 8f + breath * 8f
            }

            // Ground shadow
            val shadowScale = (1f + bobY / h * 2.2f).coerceIn(0.65f, 1.05f)
            drawOval(
                color = Color(0x22000000),
                topLeft = Offset(cx - bodyRx * 0.72f * shadowScale, h * 0.88f),
                size = Size(bodyRx * 1.44f * shadowScale, h * 0.08f)
            )

            translate(left = 0f, top = bobY) {
                rotate(degrees = tiltDeg, pivot = Offset(cx, cy)) {
                    // Little orange feet
                    drawFeet(cx, cy + bodyRy * 0.90f, w * 0.085f, h * 0.06f)

                    // Left Wing
                    rotate(degrees = leftWingAngle, pivot = Offset(cx - bodyRx * 0.82f, cy + bodyRy * 0.02f)) {
                        drawOval(
                            color = Color(0xFFFF7AA2),
                            topLeft = Offset(cx - bodyRx * 1.24f, cy - bodyRy * 0.06f),
                            size = Size(bodyRx * 0.56f, bodyRy * 0.38f)
                        )
                        drawOval(
                            color = DanookPinkDark.copy(alpha = 0.25f),
                            topLeft = Offset(cx - bodyRx * 1.24f, cy - bodyRy * 0.06f),
                            size = Size(bodyRx * 0.56f, bodyRy * 0.38f),
                            style = Stroke(width = w * 0.015f)
                        )
                    }

                    // Right Wing
                    rotate(degrees = rightWingAngle, pivot = Offset(cx + bodyRx * 0.82f, cy + bodyRy * 0.02f)) {
                        drawOval(
                            color = Color(0xFFFF7AA2),
                            topLeft = Offset(cx + bodyRx * 0.68f, cy - bodyRy * 0.06f),
                            size = Size(bodyRx * 0.56f, bodyRy * 0.38f)
                        )
                        drawOval(
                            color = DanookPinkDark.copy(alpha = 0.25f),
                            topLeft = Offset(cx + bodyRx * 0.68f, cy - bodyRy * 0.06f),
                            size = Size(bodyRx * 0.56f, bodyRy * 0.38f),
                            style = Stroke(width = w * 0.015f)
                        )
                    }

                    // Tiny fluff tuft on top of head
                    val tuftPath = Path().apply {
                        moveTo(cx - w * 0.05f, cy - bodyRy * 0.92f)
                        quadraticTo(cx - w * 0.08f, cy - bodyRy * 1.22f, cx + w * 0.01f, cy - bodyRy * 1.12f)
                        quadraticTo(cx + w * 0.06f, cy - bodyRy * 1.28f, cx + w * 0.08f, cy - bodyRy * 0.92f)
                        close()
                    }
                    drawPath(tuftPath, color = Color(0xFFFF7AA2))

                    // Chubby body with subtle squash & stretch
                    val sx = if (mood == DanookMood.VICTORY_DANCE || mood == DanookMood.HAPPY) 1f + (1f - fastCycle) * 0.04f else 1f + breath * 0.02f
                    val sy = if (mood == DanookMood.VICTORY_DANCE || mood == DanookMood.HAPPY) 1f - (1f - fastCycle) * 0.03f else 1f - breath * 0.015f
                    scale(scaleX = sx, scaleY = sy, pivot = Offset(cx, cy + bodyRy * 0.3f)) {
                        // Outer body shadow rim
                        drawOval(
                            color = Color(0xFFFF7AA2),
                            topLeft = Offset(cx - bodyRx, cy - bodyRy),
                            size = Size(bodyRx * 2f, bodyRy * 2f)
                        )
                        // Main soft pink body
                        drawOval(
                            color = Color(0xFFFFA6C1),
                            topLeft = Offset(cx - bodyRx * 0.96f, cy - bodyRy * 0.96f),
                            size = Size(bodyRx * 1.90f, bodyRy * 1.86f)
                        )
                        // Cute lighter belly patch
                        drawOval(
                            color = Color(0xFFFFE3EC),
                            topLeft = Offset(cx - bodyRx * 0.56f, cy + bodyRy * 0.14f),
                            size = Size(bodyRx * 1.12f, bodyRy * 0.72f)
                        )
                        // Top highlight sheen
                        drawOval(
                            color = Color.White.copy(alpha = 0.45f),
                            topLeft = Offset(cx - bodyRx * 0.52f, cy - bodyRy * 0.80f),
                            size = Size(bodyRx * 0.58f, bodyRy * 0.24f)
                        )
                    }

                    // Scarf accessory
                    if (scarfId == "scarf_teal" || scarfId == "scarf_purple" || scarfId == "scarf_red") {
                        val scarfColor = when (scarfId) {
                            "scarf_purple" -> DanookPurple
                            "scarf_red" -> DanookPinkDark
                            else -> DanookTurquoise
                        }
                        drawRoundRect(
                            color = scarfColor,
                            topLeft = Offset(cx - bodyRx * 0.62f, cy + bodyRy * 0.26f),
                            size = Size(bodyRx * 1.24f, bodyRy * 0.22f),
                            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                        )
                        drawRoundRect(
                            color = scarfColor.copy(alpha = 0.9f),
                            topLeft = Offset(cx + bodyRx * 0.20f, cy + bodyRy * 0.36f),
                            size = Size(bodyRx * 0.22f, bodyRy * 0.42f),
                            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                        )
                    }

                    // Rosy blushing cheeks
                    drawOval(
                        color = DanookPink.copy(alpha = 0.45f),
                        topLeft = Offset(cx - bodyRx * 0.70f, cy - bodyRy * 0.02f),
                        size = Size(bodyRx * 0.34f, bodyRy * 0.22f)
                    )
                    drawOval(
                        color = DanookPink.copy(alpha = 0.45f),
                        topLeft = Offset(cx + bodyRx * 0.36f, cy - bodyRy * 0.02f),
                        size = Size(bodyRx * 0.34f, bodyRy * 0.22f)
                    )

                    // Expressive Eyes
                    val eyeOffsetX = bodyRx * 0.39f
                    val eyeY = cy - bodyRy * 0.24f
                    val eyeR = w * 0.075f
                    drawEye(cx - eyeOffsetX, eyeY, eyeR, mood, isBlinking)
                    drawEye(cx + eyeOffsetX, eyeY, eyeR, mood, isBlinking)

                    // Optional Glasses
                    if (glassesId == "glasses_round" || glassesId == "glasses_star") {
                        val rimColor = if (glassesId == "glasses_star") DanookYellowDark else InkDark
                        drawCircle(
                            color = rimColor,
                            radius = eyeR * 1.38f,
                            center = Offset(cx - eyeOffsetX, eyeY),
                            style = Stroke(width = w * 0.022f)
                        )
                        drawCircle(
                            color = rimColor,
                            radius = eyeR * 1.38f,
                            center = Offset(cx + eyeOffsetX, eyeY),
                            style = Stroke(width = w * 0.022f)
                        )
                        drawLine(
                            color = rimColor,
                            start = Offset(cx - eyeOffsetX + eyeR * 1.38f, eyeY),
                            end = Offset(cx + eyeOffsetX - eyeR * 1.38f, eyeY),
                            strokeWidth = w * 0.022f
                        )
                    }

                    // Tiny orange beak
                    val beakY = cy - bodyRy * 0.06f
                    val beakPath = Path().apply {
                        moveTo(cx - w * 0.085f, beakY)
                        quadraticTo(cx, beakY - h * 0.055f, cx + w * 0.085f, beakY)
                        quadraticTo(cx, beakY + h * 0.095f, cx - w * 0.085f, beakY)
                        close()
                    }
                    drawPath(beakPath, color = DanookOrange)
                    if (mood == DanookMood.HAPPY || mood == DanookMood.VICTORY_DANCE || mood == DanookMood.WAVE) {
                        val mouthOpen = Path().apply {
                            moveTo(cx - w * 0.048f, beakY + h * 0.008f)
                            quadraticTo(cx, beakY + h * 0.055f, cx + w * 0.048f, beakY + h * 0.008f)
                            close()
                        }
                        drawPath(mouthOpen, color = Color(0xFFD94A38))
                    }

                    // Customizable head accessory
                    drawAccessory(
                        accessory = accessory,
                        color = accessoryColor,
                        cx = cx,
                        headTopY = cy - bodyRy * 0.90f,
                        w = w,
                        h = h
                    )
                }
            }

            // State-specific floating particles
            when (mood) {
                DanookMood.THINKING -> {
                    val qY = h * 0.14f - breath * h * 0.05f
                    drawCircle(
                        color = DanookPurple.copy(alpha = 0.22f),
                        radius = w * 0.10f,
                        center = Offset(w * 0.80f, qY)
                    )
                    // Simple curved ? shape
                    val qPath = Path().apply {
                        moveTo(w * 0.765f, qY - w * 0.03f)
                        cubicTo(
                            w * 0.765f, qY - w * 0.08f,
                            w * 0.835f, qY - w * 0.08f,
                            w * 0.835f, qY - w * 0.025f
                        )
                        quadraticTo(w * 0.835f, qY + w * 0.005f, w * 0.80f, qY + w * 0.015f)
                        lineTo(w * 0.80f, qY + w * 0.035f)
                    }
                    drawPath(qPath, color = DanookPurple, style = Stroke(width = w * 0.024f, cap = StrokeCap.Round))
                    drawCircle(color = DanookPurple, radius = w * 0.015f, center = Offset(w * 0.80f, qY + w * 0.062f))
                }
                DanookMood.VICTORY_DANCE, DanookMood.HAPPY -> {
                    drawMiniStar(Offset(w * 0.15f, h * 0.22f - fastCycle * h * 0.06f), w * 0.055f, DanookYellow)
                    drawMiniStar(Offset(w * 0.85f, h * 0.20f - (1f - fastCycle) * h * 0.06f), w * 0.048f, DanookTurquoise)
                    drawMiniStar(Offset(w * 0.88f, h * 0.45f - fastCycle * h * 0.04f), w * 0.035f, DanookPink)
                }
                DanookMood.SLEEPING -> {
                    val alpha1 = (1f - zzzPhase).coerceIn(0f, 1f)
                    val zX1 = w * 0.72f + zzzPhase * w * 0.14f
                    val zY1 = h * 0.30f - zzzPhase * h * 0.20f
                    drawZGlyph(Offset(zX1, zY1), w * 0.06f, DanookPurple.copy(alpha = alpha1))

                    val phase2 = (zzzPhase + 0.5f) % 1f
                    val alpha2 = (1f - phase2).coerceIn(0f, 1f)
                    val zX2 = w * 0.70f + phase2 * w * 0.12f
                    val zY2 = h * 0.32f - phase2 * h * 0.20f
                    drawZGlyph(Offset(zX2, zY2), w * 0.042f, DanookBlue.copy(alpha = alpha2))
                }
                else -> Unit
            }
        }
    }
}

private fun DrawScope.drawFeet(cx: Float, feetY: Float, footW: Float, footH: Float) {
    val leftX = cx - footW * 1.15f
    val rightX = cx + footW * 1.15f
    listOf(leftX, rightX).forEach { fx ->
        drawOval(
            color = DanookOrange,
            topLeft = Offset(fx - footW * 0.55f, feetY - footH * 0.3f),
            size = Size(footW * 1.1f, footH)
        )
    }
}

private fun DrawScope.drawEye(
    cx: Float,
    cy: Float,
    r: Float,
    mood: DanookMood,
    isBlinking: Boolean
) {
    when {
        mood == DanookMood.SLEEPING || isBlinking -> {
            val arcPath = Path().apply {
                moveTo(cx - r * 0.85f, cy)
                quadraticTo(cx, cy + r * 0.75f, cx + r * 0.85f, cy)
            }
            drawPath(
                arcPath,
                color = InkDark,
                style = Stroke(width = r * 0.32f, cap = StrokeCap.Round)
            )
        }
        mood == DanookMood.HAPPY || mood == DanookMood.VICTORY_DANCE -> {
            // Sparkling joyful eyes
            drawCircle(color = InkDark, radius = r, center = Offset(cx, cy))
            drawMiniStar(Offset(cx - r * 0.22f, cy - r * 0.22f), r * 0.45f, Color.White)
            drawCircle(color = Color.White, radius = r * 0.2f, center = Offset(cx + r * 0.32f, cy + r * 0.28f))
        }
        else -> {
            val lookY = if (mood == DanookMood.THINKING) -r * 0.25f else 0f
            drawCircle(color = InkDark, radius = r, center = Offset(cx, cy))
            drawCircle(color = Color.White, radius = r * 0.38f, center = Offset(cx - r * 0.24f, cy - r * 0.26f + lookY))
            drawCircle(color = Color.White, radius = r * 0.16f, center = Offset(cx + r * 0.30f, cy + r * 0.28f + lookY))
        }
    }
}

private fun DrawScope.drawAccessory(
    accessory: DanookAccessory,
    color: Color,
    cx: Float,
    headTopY: Float,
    w: Float,
    h: Float
) {
    when (accessory) {
        DanookAccessory.NONE -> Unit
        DanookAccessory.CROWN -> {
            rotate(degrees = 14f, pivot = Offset(cx + w * 0.12f, headTopY)) {
                val cw = w * 0.28f
                val ch = h * 0.16f
                val left = cx + w * 0.02f - cw * 0.3f
                val path = Path().apply {
                    moveTo(left, headTopY + ch * 0.35f)
                    lineTo(left - cw * 0.08f, headTopY - ch * 0.55f)
                    lineTo(left + cw * 0.25f, headTopY - ch * 0.08f)
                    lineTo(left + cw * 0.5f, headTopY - ch * 0.78f)
                    lineTo(left + cw * 0.75f, headTopY - ch * 0.08f)
                    lineTo(left + cw * 1.08f, headTopY - ch * 0.55f)
                    lineTo(left + cw, headTopY + ch * 0.35f)
                    close()
                }
                drawPath(path, color = color)
                drawPath(path, color = Color(0x44000000), style = Stroke(width = w * 0.014f, join = StrokeJoin.Round))
                drawCircle(color = Color.White, radius = w * 0.022f, center = Offset(left + cw * 0.5f, headTopY - ch * 0.78f))
            }
        }
        DanookAccessory.BOW -> {
            val bx = cx + w * 0.15f
            val by = headTopY + h * 0.02f
            rotate(degrees = 18f, pivot = Offset(bx, by)) {
                val leftWing = Path().apply {
                    moveTo(bx, by)
                    lineTo(bx - w * 0.13f, by - h * 0.07f)
                    lineTo(bx - w * 0.13f, by + h * 0.07f)
                    close()
                }
                val rightWing = Path().apply {
                    moveTo(bx, by)
                    lineTo(bx + w * 0.13f, by - h * 0.07f)
                    lineTo(bx + w * 0.13f, by + h * 0.07f)
                    close()
                }
                drawPath(leftWing, color = color)
                drawPath(rightWing, color = color)
                drawCircle(color = DanookPinkLight, radius = w * 0.036f, center = Offset(bx, by))
            }
        }
        DanookAccessory.CAP -> {
            val capY = headTopY + h * 0.06f
            drawArc(
                color = color,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - w * 0.25f, capY - h * 0.14f),
                size = Size(w * 0.50f, h * 0.26f)
            )
            drawRoundRect(
                color = color.copy(alpha = 0.85f),
                topLeft = Offset(cx - w * 0.28f, capY - h * 0.02f),
                size = Size(w * 0.62f, h * 0.055f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
        }
        DanookAccessory.WIZARD_HAT -> {
            val baseY = headTopY + h * 0.04f
            val hatPath = Path().apply {
                moveTo(cx - w * 0.23f, baseY)
                lineTo(cx + w * 0.03f, baseY - h * 0.25f)
                lineTo(cx + w * 0.23f, baseY)
                close()
            }
            drawPath(hatPath, color = color)
            drawOval(
                color = color,
                topLeft = Offset(cx - w * 0.28f, baseY - h * 0.03f),
                size = Size(w * 0.56f, h * 0.07f)
            )
            drawMiniStar(Offset(cx + w * 0.01f, baseY - h * 0.10f), w * 0.04f, DanookYellow)
        }
        DanookAccessory.PARTY_HAT -> {
            val baseY = headTopY + h * 0.03f
            val hatPath = Path().apply {
                moveTo(cx - w * 0.14f, baseY)
                lineTo(cx, baseY - h * 0.21f)
                lineTo(cx + w * 0.14f, baseY)
                close()
            }
            drawPath(hatPath, color = color)
            drawCircle(color = DanookYellow, radius = w * 0.036f, center = Offset(cx, baseY - h * 0.22f))
        }
    }
}

private fun DrawScope.drawMiniStar(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + radius * 0.18f, center.y - radius * 0.18f, center.x + radius, center.y)
        quadraticTo(center.x + radius * 0.18f, center.y + radius * 0.18f, center.x, center.y + radius)
        quadraticTo(center.x - radius * 0.18f, center.y + radius * 0.18f, center.x - radius, center.y)
        quadraticTo(center.x - radius * 0.18f, center.y - radius * 0.18f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawZGlyph(origin: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(origin.x, origin.y)
        lineTo(origin.x + size, origin.y)
        lineTo(origin.x, origin.y + size)
        lineTo(origin.x + size, origin.y + size)
    }
    drawPath(path, color = color, style = Stroke(width = size * 0.22f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * Playful rounded speech bubble paired with Danook for every interaction.
 */
@Composable
fun DanookWithBubble(
    message: String,
    mood: DanookMood,
    accessoryId: String = "crown",
    accessoryColorId: String = "yellow",
    glassesId: String = "none",
    scarfId: String = "none",
    mascotSize: Dp = 92.dp,
    onListenClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        DanookMascot(
            mood = mood,
            accessoryId = accessoryId,
            accessoryColorId = accessoryColorId,
            glassesId = glassesId,
            scarfId = scarfId,
            size = mascotSize
        )
        Spacer(modifier = Modifier.width(8.dp))
        AnimatedContent(
            targetState = message,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy), initialScale = 0.92f)) togetherWith
                    fadeOut(tween(140))
            },
            modifier = Modifier.weight(1f),
            label = "bubble_text"
        ) { currentText ->
            Surface(
                shape = RoundedCornerShape(
                    topStart = 24.dp,
                    topEnd = 24.dp,
                    bottomStart = 24.dp,
                    bottomEnd = 8.dp
                ),
                color = Color.White,
                border = BorderStroke(2.dp, SoftBorder),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = currentText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkDark,
                        textAlign = TextAlign.Start
                    )
                    if (onListenClick != null) {
                        ListenButton(onClick = onListenClick)
                    }
                }
            }
        }
    }
}
