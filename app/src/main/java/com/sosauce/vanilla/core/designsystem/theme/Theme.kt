@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.sosauce.vanilla.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.materialkolor.DynamicMaterialExpressiveTheme
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicMaterialThemeState
import com.sosauce.vanilla.R
import com.sosauce.vanilla.core.domain.CutePaletteStyle
import com.sosauce.vanilla.core.domain.CuteTheme
import com.sosauce.vanilla.core.presentation.rememberAppTheme
import com.sosauce.vanilla.core.presentation.rememberPaletteStyle
import com.sosauce.vanilla.core.presentation.rememberUseSystemFont

@Composable
fun VanillaTheme(
    content: @Composable () -> Unit
) {
    val appTheme by rememberAppTheme()
    val useSystemFont by rememberUseSystemFont()
    val paletteStyle by rememberPaletteStyle()
    val isDark = isAppInDarkTheme(appTheme)
    val seedColor = if (isDark) anyDarkColorScheme().primary else anyLightColorScheme().primary

    val state = rememberDynamicMaterialThemeState(
        seedColor = seedColor,
        isDark = isDark,
        isAmoled = appTheme == CuteTheme.AMOLED,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        style = paletteStyle.toPaletteStyle()
    )

    DynamicMaterialExpressiveTheme(
        state = state,
        motionScheme = MotionScheme.expressive(),
        typography = if (useSystemFont) MaterialTheme.typography else GoogleSansFlexTypography,
        content = content
    )
}

@Composable
fun isAppInDarkTheme(appTheme: String): Boolean {
    val isSystemInDarkTheme = isSystemInDarkTheme()
    return when (appTheme) {
        CuteTheme.SYSTEM -> isSystemInDarkTheme
        CuteTheme.LIGHT -> false
        else -> true
    }
}

fun String.toPaletteStyle(): PaletteStyle =
    when (this) {
        CutePaletteStyle.EXPRESSIVE -> PaletteStyle.Expressive
        CutePaletteStyle.TONAL_SPOT -> PaletteStyle.TonalSpot
        CutePaletteStyle.NEUTRAL -> PaletteStyle.Neutral
        CutePaletteStyle.VIBRANT -> PaletteStyle.Vibrant
        CutePaletteStyle.MONOCHROME -> PaletteStyle.Monochrome
        CutePaletteStyle.FRUIT_SALAD -> PaletteStyle.FruitSalad
        else -> PaletteStyle.Fidelity
    }

val googleSansFlexFontFamily = FontFamily(
    Font(
        resId = R.font.google_sans_flex_static
    )
)

val GoogleSansFlexTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = googleSansFlexFontFamily),
        displayMedium = displayMedium.copy(fontFamily = googleSansFlexFontFamily),
        displaySmall = displaySmall.copy(fontFamily = googleSansFlexFontFamily),
        headlineLarge = headlineLarge.copy(fontFamily = googleSansFlexFontFamily),
        headlineMedium = headlineMedium.copy(fontFamily = googleSansFlexFontFamily),
        headlineSmall = headlineSmall.copy(fontFamily = googleSansFlexFontFamily),
        titleLarge = titleLarge.copy(fontFamily = googleSansFlexFontFamily),
        titleMedium = titleMedium.copy(fontFamily = googleSansFlexFontFamily),
        titleSmall = titleSmall.copy(fontFamily = googleSansFlexFontFamily),
        bodyLarge = bodyLarge.copy(fontFamily = googleSansFlexFontFamily),
        bodyMedium = bodyMedium.copy(fontFamily = googleSansFlexFontFamily),
        bodySmall = bodySmall.copy(fontFamily = googleSansFlexFontFamily),
        labelLarge = labelLarge.copy(fontFamily = googleSansFlexFontFamily),
        labelMedium = labelMedium.copy(fontFamily = googleSansFlexFontFamily),
        labelSmall = labelSmall.copy(fontFamily = googleSansFlexFontFamily),
        displayLargeEmphasized = displayLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        displayMediumEmphasized = displayMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        displaySmallEmphasized = displaySmallEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        headlineLargeEmphasized = headlineLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        headlineMediumEmphasized = headlineMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        headlineSmallEmphasized = headlineSmallEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        titleLargeEmphasized = titleLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        titleMediumEmphasized = titleMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        titleSmallEmphasized = titleSmallEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        bodyLargeEmphasized = bodyLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        bodyMediumEmphasized = bodyMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        bodySmallEmphasized = bodySmallEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        labelLargeEmphasized = labelLargeEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        labelMediumEmphasized = labelMediumEmphasized.copy(fontFamily = googleSansFlexFontFamily),
        labelSmallEmphasized = labelSmallEmphasized.copy(fontFamily = googleSansFlexFontFamily)
    )
}
