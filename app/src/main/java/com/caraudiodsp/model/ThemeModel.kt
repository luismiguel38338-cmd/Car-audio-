package com.caraudiodsp.model

import androidx.compose.ui.graphics.Color

/**
 * Unified Black & Purple Studio Palette for Car Audio DSP Pro.
 */
enum class CarAudioThemeType(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val primaryColor: Color,
    val accentColor: Color,
    val backgroundColor: Color,
    val surfaceColor: Color,
    val cardColor: Color,
    val onPrimaryColor: Color,
    val textColor: Color,
    val textSecondaryColor: Color,
    val meterPeakColor: Color,
    val clipAlertColor: Color = Color(0xFFF5A623),
    val errorColor: Color = Color(0xFFEF4444),
    val isLightTheme: Boolean = false
) {
    NEON_DSP_PRO(
        id = "neon_dsp_pro",
        displayName = "Epic Violet DSP Pro",
        subtitle = "Negro OLED profundo, superficies negro/morado oscuro e indicadores lila",
        primaryColor = Color(0xFFA855F7),
        accentColor = Color(0xFFC084FC),
        backgroundColor = Color(0xFF05040A),
        surfaceColor = Color(0xFF0E0A1B),
        cardColor = Color(0xFF191230),
        onPrimaryColor = Color(0xFFFFFFFF),
        textColor = Color(0xFFF8FAFC),
        textSecondaryColor = Color(0xFFA79EC0),
        meterPeakColor = Color(0xFFE9D5FF)
    );

    val textPrimaryColor: Color get() = textColor
    val silverDetailColor: Color get() = Color(0xFFE9D5FF)
    val ledGlowColor: Color get() = accentColor
    val borderColor: Color get() = Color(0xFF2D1F4F)
    val glassBackgroundColor: Color get() = surfaceColor.copy(alpha = 0.86f)

    companion object {
        fun fromId(id: String?): CarAudioThemeType = NEON_DSP_PRO
    }
}
