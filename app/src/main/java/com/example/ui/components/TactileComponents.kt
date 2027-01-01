package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DanookBlue
import com.example.ui.theme.DanookGreen
import com.example.ui.theme.DanookOrange
import com.example.ui.theme.DanookPink
import com.example.ui.theme.DanookPinkDark
import com.example.ui.theme.DanookPurple
import com.example.ui.theme.DanookTurquoise
import com.example.ui.theme.DanookTurquoiseDark
import com.example.ui.theme.DanookYellow
import com.example.ui.theme.DanookYellowDark
import com.example.ui.theme.InkDark
import com.example.util.toPersianDigits
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Duolingo-style 3D tactile button with thick bottom border, bouncy press scale,
 * and generous kid-friendly minimum height (56dp - 64dp).
 */
@Composable
fun TactileButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = DanookPink,
    borderColor: Color = DanookPinkDark,
    contentColor: Color = Color.White,
    minHeight: Dp = 60.dp,
    cornerRadius: Dp = 22.dp,
    depth: Dp = 5.dp,
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val offsetY by animateDpAsState(
        targetValue = if (pressed && enabled) depth else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "tactile_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "tactile_scale"
    )

    val actualBg = if (enabled) backgroundColor else Color(0xFFD9D4E0)
    val actualBorder = if (enabled) borderColor else Color(0xFFB3ACC0)
    val actualContent = if (enabled) contentColor else Color(0xFF7B7387)

    Box(
        modifier = modifier
            .scale(scale)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = minHeight + depth)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        // Bottom 3D lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = depth)
                .clip(RoundedCornerShape(cornerRadius))
                .background(actualBorder)
        )
        // Top tactile face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = depth)
                .offset(y = offsetY)
                .clip(RoundedCornerShape(cornerRadius))
                .background(actualBg)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = {
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalContentColor provides actualContent
                    ) {
                        content()
                    }
                }
            )
        }
    }
}

/**
 * Friendly child-oriented audio playback button ("گوش کن").
 */
@Composable
fun ListenButton(
    onClick: () -> Unit,
    label: String = "گوش کن",
    modifier: Modifier = Modifier
) {
    return // narration removed
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("listen_button")
            .semantics { contentDescription = label },
        shape = RoundedCornerShape(16.dp),
        color = DanookTurquoise,
        border = BorderStroke(2.dp, DanookTurquoiseDark)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
        }
    }
}

@Composable
fun StatPill(
    value: Int,
    iconColor: Color,
    isCoin: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.heightIn(min = 42.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(2.dp, if (isCoin) DanookYellowDark else DanookPinkDark.copy(alpha = 0.4f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(iconColor),
                contentAlignment = Alignment.Center
            ) {
                if (isCoin) {
                    Text("س", style = MaterialTheme.typography.labelSmall, color = InkDark)
                } else {
                    Text("★", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value.toPersianDigits(),
                style = MaterialTheme.typography.labelLarge,
                color = InkDark
            )
        }
    }
}

/**
 * Non-blocking Canvas Confetti & Stars particle celebration overlay.
 * NEVER consumes pointer input so kids can always tap buttons underneath.
 */
private data class ParticleSpec(
    val xFraction: Float,
    val speed: Float,
    val angle: Float,
    val sizeDp: Float,
    val color: Color,
    val isStar: Boolean,
    val spinSpeed: Float
)

@Composable
fun CelebrationOverlay(
    triggerKey: Int,
    enabled: Boolean,
    isFullConfetti: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!enabled || triggerKey <= 0 || com.example.ui.theme.LocalSeniorMode.current) return

    val progress = remember(triggerKey) { Animatable(0f) }
    val particles = remember(triggerKey, isFullConfetti) {
        val palette = listOf(DanookPink, DanookTurquoise, DanookYellow, DanookPurple, DanookGreen, DanookOrange, DanookBlue)
        val count = if (isFullConfetti) 42 else 18
        List(count) { i ->
            ParticleSpec(
                xFraction = if (isFullConfetti) Random.nextFloat() else 0.5f,
                speed = 0.6f + Random.nextFloat() * 0.9f,
                angle = (i.toFloat() / count) * (Math.PI * 2).toFloat(),
                sizeDp = 7f + Random.nextFloat() * 9f,
                color = palette[i % palette.size],
                isStar = i % 3 == 0 || !isFullConfetti,
                spinSpeed = (Random.nextFloat() - 0.5f) * 360f
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = if (isFullConfetti) 1900 else 1000, easing = LinearEasing))
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val alpha = (1f - p * p).coerceIn(0f, 1f)

        particles.forEach { spec ->
            val px: Float
            val py: Float
            if (isFullConfetti) {
                px = spec.xFraction * w + sin(p * 8f + spec.angle) * 28f
                py = -40f + p * h * (0.7f + spec.speed * 0.55f)
            } else {
                val dist = p * w * 0.42f * spec.speed
                px = w * 0.5f + cos(spec.angle) * dist
                py = h * 0.42f + sin(spec.angle) * dist - p * 40f
            }
            val s = spec.sizeDp * density * (1f - p * 0.35f)
            rotate(degrees = p * spec.spinSpeed, pivot = Offset(px, py)) {
                if (spec.isStar) {
                    val starPath = Path().apply {
                        moveTo(px, py - s)
                        quadraticTo(px + s * 0.2f, py - s * 0.2f, px + s, py)
                        quadraticTo(px + s * 0.2f, py + s * 0.2f, px, py + s)
                        quadraticTo(px - s * 0.2f, py + s * 0.2f, px - s, py)
                        quadraticTo(px - s * 0.2f, py - s * 0.2f, px, py - s)
                        close()
                    }
                    drawPath(starPath, color = spec.color.copy(alpha = alpha))
                } else {
                    drawRect(
                        color = spec.color.copy(alpha = alpha),
                        topLeft = Offset(px - s * 0.6f, py - s * 0.35f),
                        size = Size(s * 1.2f, s * 0.7f)
                    )
                }
            }
        }
    }
}
