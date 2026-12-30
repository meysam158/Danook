package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.InkDark

enum class TeacherMood {
    IDLE,
    TALKING,
    HAPPY,
    THINKING
}

/**
 * Original friendly Iranian female educational guide character: "خانم معلم دانا"
 * Rendered purely with Compose Canvas vectors with gentle breathing, blinking, and talking animations.
 */
@Composable
fun TeacherCharacter(
    mood: TeacherMood = TeacherMood.IDLE,
    size: Dp = 110.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "teacher_anim")
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "teacher_breath"
    )
    val talkCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(280, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "teacher_talk"
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "خانم معلم دانا، راهنمای آموزشی" }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val bobY = -breath * h * 0.02f

            translate(top = bobY) {
                // Soft backdrop circle
                drawCircle(
                    color = DanookTurquoise.copy(alpha = 0.16f),
                    radius = w * 0.46f,
                    center = Offset(cx, h * 0.52f)
                )

                // Warm pastel shawl / shoulders (hijab outer drape)
                val shawlPath = Path().apply {
                    moveTo(cx - w * 0.34f, h * 0.90f)
                    cubicTo(cx - w * 0.38f, h * 0.46f, cx - w * 0.28f, h * 0.14f, cx, h * 0.14f)
                    cubicTo(cx + w * 0.28f, h * 0.14f, cx + w * 0.38f, h * 0.46f, cx + w * 0.34f, h * 0.90f)
                    close()
                }
                drawPath(shawlPath, DanookTurquoise)

                // Inner dark-teal hijab trim
                val innerTrim = Path().apply {
                    moveTo(cx - w * 0.24f, h * 0.64f)
                    cubicTo(cx - w * 0.24f, h * 0.26f, cx + w * 0.24f, h * 0.26f, cx + w * 0.24f, h * 0.64f)
                    close()
                }
                drawPath(innerTrim, DanookTurquoiseDark.copy(alpha = 0.25f))

                // Cheerful jacket / dress collar
                drawRoundRect(
                    color = DanookPurple,
                    topLeft = Offset(cx - w * 0.24f, h * 0.68f),
                    size = Size(w * 0.48f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                )
                // Little yellow star brooch on lapel
                drawCircle(DanookYellow, w * 0.045f, Offset(cx + w * 0.12f, h * 0.78f))

                // Face
                drawOval(
                    color = Color(0xFFFFE0CC),
                    topLeft = Offset(cx - w * 0.20f, h * 0.26f),
                    size = Size(w * 0.40f, h * 0.40f)
                )

                // Rosy cheeks
                drawOval(DanookPink.copy(alpha = 0.35f), Offset(cx - w * 0.17f, h * 0.48f), Size(w * 0.09f, h * 0.05f))
                drawOval(DanookPink.copy(alpha = 0.35f), Offset(cx + w * 0.08f, h * 0.48f), Size(w * 0.09f, h * 0.05f))

                // Eyes
                val eyeY = h * 0.42f
                val eyeR = w * 0.036f
                drawCircle(InkDark, eyeR, Offset(cx - w * 0.08f, eyeY))
                drawCircle(InkDark, eyeR, Offset(cx + w * 0.08f, eyeY))
                drawCircle(Color.White, eyeR * 0.38f, Offset(cx - w * 0.09f, eyeY - eyeR * 0.25f))
                drawCircle(Color.White, eyeR * 0.38f, Offset(cx + w * 0.07f, eyeY - eyeR * 0.25f))

                // Round stylish glasses
                drawCircle(DanookPurple.copy(alpha = 0.7f), eyeR * 1.65f, Offset(cx - w * 0.08f, eyeY), style = Stroke(w * 0.015f))
                drawCircle(DanookPurple.copy(alpha = 0.7f), eyeR * 1.65f, Offset(cx + w * 0.08f, eyeY), style = Stroke(w * 0.015f))
                drawLine(DanookPurple.copy(alpha = 0.7f), Offset(cx - w * 0.02f, eyeY), Offset(cx + w * 0.02f, eyeY), strokeWidth = w * 0.015f)

                // Animated friendly mouth
                val mouthY = h * 0.54f
                when (mood) {
                    TeacherMood.TALKING -> {
                        drawOval(
                            color = Color(0xFFE06D7A),
                            topLeft = Offset(cx - w * 0.055f, mouthY - h * 0.015f * talkCycle),
                            size = Size(w * 0.11f, h * (0.03f + 0.045f * talkCycle))
                        )
                    }
                    TeacherMood.HAPPY -> {
                        val smile = Path().apply {
                            moveTo(cx - w * 0.075f, mouthY - h * 0.01f)
                            quadraticTo(cx, mouthY + h * 0.075f, cx + w * 0.075f, mouthY - h * 0.01f)
                        }
                        drawPath(smile, Color(0xFFD94A60), style = Stroke(w * 0.024f, cap = StrokeCap.Round))
                    }
                    else -> {
                        val smile = Path().apply {
                            moveTo(cx - w * 0.06f, mouthY)
                            quadraticTo(cx, mouthY + h * 0.045f, cx + w * 0.06f, mouthY)
                        }
                        drawPath(smile, Color(0xFFD94A60), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
                    }
                }
            }
        }
    }
}
