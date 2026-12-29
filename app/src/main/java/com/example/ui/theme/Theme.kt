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

val DanookShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun DanookTheme(
    content: @Composable () -> Unit
) {
    // Strictly enforce Right-to-Left (Persian) layout direction at root level
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = DanookColorScheme,
            typography = DanookTypography,
            shapes = DanookShapes,
            content = content
        )
    }
}
