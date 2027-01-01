package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** True for grades 4-6: calmer colours, no mascot or confetti, fewer games. */
val LocalSeniorMode = androidx.compose.runtime.staticCompositionLocalOf { false }

private val DanookColorScheme = lightColorScheme(
    primary = DanookPink,
    onPrimary = Color.White,
    primaryContainer = DanookPinkSoft,
    onPrimaryContainer = DanookPinkDark,
    secondary = DanookTurquoise,
    onSecondary = Color.White,
    secondaryContainer = DanookTurquoiseSoft,
    onSecondaryContainer = DanookTurquoiseDark,
    tertiary = DanookYellow,
    onTertiary = InkDark,
    tertiaryContainer = DanookYellowSoft,
    onTertiaryContainer = InkDark,
    background = CreamBackground,
    onBackground = InkDark,
    surface = WarmWhite,
    onSurface = InkDark,
    surfaceVariant = DanookPurpleSoft,
    onSurfaceVariant = InkMuted,
    outline = SoftBorder
)

private val SeniorColorScheme = DanookColorScheme.copy(
    primary = Color(0xFF2F4B7C),
    primaryContainer = Color(0xFFDCE4F2),
    onPrimaryContainer = Color(0xFF17294A),
    secondary = Color(0xFF2E6F73),
    secondaryContainer = Color(0xFFD7EAEA),
    onSecondaryContainer = Color(0xFF123B3E),
    background = Color(0xFFF5F6F8),
    surface = Color.White,
    surfaceVariant = Color(0xFFE9ECF2)
)

private val SeniorShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

val DanookShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun DanookTheme(
    senior: Boolean = false,
    content: @Composable () -> Unit
) {
    // Strictly enforce Right-to-Left (Persian) layout direction at root level
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl, LocalSeniorMode provides senior) {
        MaterialTheme(
            colorScheme = if (senior) SeniorColorScheme else DanookColorScheme,
            typography = DanookTypography,
            shapes = if (senior) SeniorShapes else DanookShapes,
            content = content
        )
    }
}
