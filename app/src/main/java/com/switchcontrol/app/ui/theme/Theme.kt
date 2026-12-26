package com.switchcontrol.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.switchcontrol.app.domain.model.ScanDefaults
import com.switchcontrol.app.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryBlueContainer,
    onPrimaryContainer = OnPrimaryBlueContainer,
    secondary = SecondaryTeal,
    onSecondary = Color.White,
    secondaryContainer = SecondaryTealContainer,
    onSecondaryContainer = Color(0xFF0F3D3A),
    background = BackgroundLight,
    onBackground = TextNavy,
    surface = SurfaceLight,
    onSurface = TextNavy,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = NeutralGray,
    outline = OutlineLight,
    error = ErrorRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = PrimaryBlueDark,
    onPrimary = BackgroundDark,
    primaryContainer = PrimaryBlueContainerDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = SecondaryTealDark,
    onSecondary = BackgroundDark,
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = BackgroundDark,
    onBackground = TextLight,
    surface = SurfaceDark,
    onSurface = TextLight,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = OutlineDark,
    error = Color(0xFFFCA5A5),
    onError = BackgroundDark
)

private val HighContrastLight = lightColorScheme(
    primary = HighContrastBlue,
    onPrimary = Color.White,
    primaryContainer = HighContrastYellow,
    onPrimaryContainer = Color.Black,
    secondary = HighContrastTeal,
    onSecondary = Color.White,
    secondaryContainer = HighContrastYellow,
    onSecondaryContainer = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Color.Black,
    outline = Color.Black,
    error = Color(0xFFB00020),
    onError = Color.White
)

private val HighContrastDark = darkColorScheme(
    primary = HighContrastYellow,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF3A3A00),
    onPrimaryContainer = HighContrastYellow,
    secondary = Color(0xFF7CF5E8),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF003A35),
    onSecondaryContainer = Color(0xFFB5FFF7),
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color.White,
    outline = Color.White,
    error = Color(0xFFFF8A80),
    onError = Color.Black
)

@Composable
fun SwitchControlTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScale: Float = 1f,
    buttonScale: Float = 1f,
    highContrast: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colors = when {
        highContrast && dark -> HighContrastDark
        highContrast -> HighContrastLight
        dark -> DarkColors
        else -> LightColors
    }
    CompositionLocalProvider(
        LocalReducedMotion provides reducedMotion,
        LocalControlScale provides buttonScale.coerceIn(
            ScanDefaults.MIN_BUTTON_SCALE,
            ScanDefaults.MAX_BUTTON_SCALE
        )
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = SwitchTypography.scaled(
                fontScale.coerceIn(ScanDefaults.MIN_FONT_SCALE, ScanDefaults.MAX_FONT_SCALE)
            ),
            content = content
        )
    }
}
