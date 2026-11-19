package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class AmmanExtendedColors(
    val headerStart: Color = BrandBlueDark,
    val headerEnd: Color = BrandBlue,
    val brandTint: Color = BrandBlueTint,
    val brandSoft: Color = BrandBlueSoft,
    val brandStroke: Color = BrandBlueStroke,
    val savingsText: Color = SavingsGreen,
    val savingsBg: Color = SavingsGreenBg,
    val warmPromoBg: Color = WarmPromoBg,
    val warmPromoText: Color = WarmPromoText,
    val warmPromoAccent: Color = WarmPromoAccent,
    val warningBg: Color = WarningAmberBg,
    val warningText: Color = WarningAmberText,
    val warningStroke: Color = WarningAmberStroke,
    val errorPanelBg: Color = ErrorRedBg,
    val errorPanelText: Color = ErrorRedText,
    val border: Color = DividerBorder,
    val mutedText: Color = SlateMuted,
    val subtleText: Color = SlateSubtle,
    val disabledBg: Color = DisabledSurface
)

val LocalAmmanColors = staticCompositionLocalOf { AmmanExtendedColors() }

private val AmmanLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = BrandBlueTint,
    onPrimaryContainer = BrandBlueDark,
    secondary = SlateMuted,
    onSecondary = SurfaceWhite,
    secondaryContainer = BrandBlueSoft,
    onSecondaryContainer = SlateInk,
    tertiary = WarmPromoAccent,
    onTertiary = SurfaceWhite,
    tertiaryContainer = WarmPromoBg,
    onTertiaryContainer = WarmPromoText,
    background = PageBackground,
    onBackground = SlateInk,
    surface = SurfaceWhite,
    onSurface = SlateInk,
    surfaceVariant = BrandBlueSoft,
    onSurfaceVariant = SlateMuted,
    outline = DividerBorder,
    outlineVariant = BrandBlueStroke,
    error = ErrorRedAccent,
    onError = SurfaceWhite,
    errorContainer = ErrorRedBg,
    onErrorContainer = ErrorRedText
)

private val AmmanShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AmmanStoresTheme(
    isTamil: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAmmanColors provides AmmanExtendedColors()) {
        MaterialTheme(
            colorScheme = AmmanLightColorScheme,
            typography = buildAmmanTypography(isTamil),
            shapes = AmmanShapes,
            content = content
        )
    }
}
