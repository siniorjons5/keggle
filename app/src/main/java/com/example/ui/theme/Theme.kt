package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioBlue,
    onPrimary = StudioTextPrimary,
    primaryContainer = StudioBlueContainer,
    onPrimaryContainer = StudioTextPrimary,
    secondary = StudioEmerald,
    onSecondary = StudioBg,
    secondaryContainer = StudioEmeraldContainer,
    onSecondaryContainer = StudioTextPrimary,
    tertiary = StudioPurple,
    onTertiary = StudioTextPrimary,
    tertiaryContainer = StudioPurpleContainer,
    onTertiaryContainer = StudioTextPrimary,
    background = StudioBg,
    onBackground = StudioTextPrimary,
    surface = StudioSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = StudioTextSecondary,
    outline = StudioBorder,
    outlineVariant = StudioBorderBright,
    error = StudioRed,
    onError = StudioTextPrimary,
    errorContainer = StudioRedContainer,
    onErrorContainer = StudioTextPrimary
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MobileAIStudioTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = StudioDarkColorScheme,
            typography = StudioTypography,
            shapes = StudioShapes,
            content = content
        )
    }
}
