package com.caraudiodsp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import com.caraudiodsp.model.CarAudioThemeType

@Composable
fun CarAudioAppTheme(
    themeType: CarAudioThemeType = CarAudioThemeType.NEON_DSP_PRO,
    content: @Composable () -> Unit
) {
    val active = CarAudioThemeType.NEON_DSP_PRO
    val colorScheme = darkColorScheme(
        primary = active.primaryColor,
        onPrimary = active.onPrimaryColor,
        primaryContainer = active.cardColor,
        onPrimaryContainer = active.accentColor,
        secondary = active.accentColor,
        onSecondary = active.onPrimaryColor,
        secondaryContainer = active.surfaceColor,
        onSecondaryContainer = active.accentColor,
        tertiary = active.meterPeakColor,
        background = active.backgroundColor,
        onBackground = active.textColor,
        surface = active.surfaceColor,
        onSurface = active.textColor,
        surfaceVariant = active.cardColor,
        onSurfaceVariant = active.textSecondaryColor,
        outline = active.borderColor,
        error = active.errorColor
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    CarAudioAppTheme(
        themeType = CarAudioThemeType.NEON_DSP_PRO,
        content = content
    )
}
