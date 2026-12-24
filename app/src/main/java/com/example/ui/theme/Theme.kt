package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class WealthColors(
    val income: Color,
    val expense: Color,
    val warning: Color,
    val gold: Color,
    val info: Color,
    val heroDeep: Color,
    val heroMid: Color,
    val heroAccent: Color,
    val subtleBorder: Color,
    val glow: Color,
    val isDark: Boolean,
    val activeTemplate: AppTemplate
)

val LocalWealthColors = staticCompositionLocalOf {
    val defaultTpl = AppTemplates.all.first()
    WealthColors(
        income = WealthGreen,
        expense = ExpenseCoral,
        warning = AlertAmber,
        gold = ChampagneGold,
        info = JadeInfo,
        heroDeep = defaultTpl.heroStart,
        heroMid = defaultTpl.heroMid,
        heroAccent = defaultTpl.heroEnd,
        subtleBorder = SubtleBorderLight,
        glow = defaultTpl.accentGlow,
        isDark = false,
        activeTemplate = defaultTpl
    )
}

private val DompetKuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Composable
fun DompetKuTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    template: AppTemplate = AppTemplates.all.first(),
    content: @Composable () -> Unit
) {
    val userPrefersDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val darkTheme = template.forceDarkLuxury || userPrefersDark
    val onDarkPrimaryText = Color(0xFFF7F5F0).blendWith(template.accentGlow, if (template.level >= 15) 0.08f else 0.04f)
    val onDarkSecondaryText = Color(0xFFB8C0BC).blendWith(template.particlePrimary, 0.14f)
    val onLightPrimaryText = Color(0xFF101C18).blendWith(template.primaryLight, 0.12f)
    val onLightSecondaryText = Color(0xFF4F5E59).blendWith(template.primaryLight, 0.08f)

    val colorScheme = if (darkTheme) {
        val onPrimaryColor = if (luminance(template.primaryDark) > 0.45f) Color(0xFF0A1214) else Color.White
        val containerTint = if (template.level >= 20) 0.24f else 0.18f
        darkColorScheme(
            primary = template.primaryDark,
            onPrimary = onPrimaryColor,
            primaryContainer = template.primaryDark.copy(alpha = containerTint),
            onPrimaryContainer = template.primaryDark.blendWith(Color.White, 0.18f),
            secondary = template.secondaryDark,
            onSecondary = if (luminance(template.secondaryDark) > 0.45f) Color(0xFF1A1405) else Color.White,
            secondaryContainer = template.secondaryDark.copy(alpha = containerTint),
            onSecondaryContainer = template.secondaryDark.blendWith(Color.White, 0.15f),
            tertiary = template.tertiaryDark,
            onTertiary = Color(0xFF041C24),
            tertiaryContainer = template.tertiaryDark.copy(alpha = 0.20f),
            onTertiaryContainer = template.tertiaryDark,
            background = template.bgDark,
            onBackground = onDarkPrimaryText,
            surface = template.cardDark,
            onSurface = onDarkPrimaryText,
            surfaceVariant = template.cardDark.blendWith(template.primaryDark, 0.08f),
            onSurfaceVariant = onDarkSecondaryText,
            surfaceContainerLowest = template.bgDark,
            surfaceContainerLow = template.bgDark.blendWith(template.accentGlow, 0.045f),
            surfaceContainer = template.cardDark,
            surfaceContainerHigh = template.cardDark.blendWith(template.accentGlow, 0.075f),
            surfaceContainerHighest = template.cardDark.blendWith(template.primaryDark, 0.12f),
            outline = template.borderDark.blendWith(template.accentGlow, 0.28f),
            outlineVariant = template.borderDark.blendWith(template.accentGlow, 0.14f),
            error = ExpenseCoralDark,
            onError = Color(0xFF560D0D),
            errorContainer = Color(0xFF471B1B),
            onErrorContainer = Color(0xFFFFD6D6)
        )
    } else {
        lightColorScheme(
            primary = template.primaryLight,
            onPrimary = Color.White,
            primaryContainer = template.primaryLight.copy(alpha = 0.15f),
            onPrimaryContainer = template.primaryLight.blendWith(Color.Black, 0.18f),
            secondary = template.secondaryLight,
            onSecondary = Color.White,
            secondaryContainer = template.secondaryLight.copy(alpha = 0.16f),
            onSecondaryContainer = template.secondaryLight.blendWith(Color.Black, 0.25f),
            tertiary = template.tertiaryLight,
            onTertiary = Color.White,
            tertiaryContainer = template.tertiaryLight.copy(alpha = 0.14f),
            onTertiaryContainer = template.tertiaryLight,
            background = template.bgLight,
            onBackground = onLightPrimaryText,
            surface = template.cardLight,
            onSurface = onLightPrimaryText,
            surfaceVariant = template.bgLight.blendWith(template.primaryLight, 0.06f),
            onSurfaceVariant = onLightSecondaryText,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = template.bgLight.blendWith(Color.White, 0.55f),
            surfaceContainer = template.cardLight,
            surfaceContainerHigh = template.bgLight.blendWith(template.primaryLight, 0.065f),
            surfaceContainerHighest = template.bgLight.blendWith(template.primaryLight, 0.11f),
            outline = template.borderLight.blendWith(template.primaryLight, 0.26f),
            outlineVariant = template.borderLight,
            error = ExpenseCoral,
            onError = Color.White,
            errorContainer = Color(0xFFFCE8E8),
            onErrorContainer = Color(0xFF701313)
        )
    }

    val dynamicShapes = when {
        template.level >= 23 -> Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(30.dp)
        )
        template.level in 13..19 -> Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(22.dp),
            extraLarge = RoundedCornerShape(28.dp)
        )
        template.fontProfile == FontProfile.SWISS_MODERN || template.fontProfile == FontProfile.CYBER_FUTURISTIC -> Shapes(
            small = RoundedCornerShape(6.dp),
            medium = RoundedCornerShape(10.dp),
            large = RoundedCornerShape(14.dp),
            extraLarge = RoundedCornerShape(18.dp)
        )
        else -> DompetKuShapes
    }

    val wealthColors = WealthColors(
        income = if (darkTheme) WealthGreenDark.blendWith(template.accentGlow, 0.10f) else WealthGreen,
        expense = if (darkTheme) ExpenseCoralDark else ExpenseCoral,
        warning = if (darkTheme) AlertAmberDark else AlertAmber,
        gold = if (darkTheme) template.accentGlow else template.secondaryLight,
        info = if (darkTheme) template.tertiaryDark else template.tertiaryLight,
        heroDeep = template.heroStart,
        heroMid = template.heroMid,
        heroAccent = template.heroEnd,
        subtleBorder = if (darkTheme) template.borderDark.blendWith(template.accentGlow, if (template.level >= 15) 0.30f else 0.12f) else template.borderLight,
        glow = template.accentGlow,
        isDark = darkTheme,
        activeTemplate = template
    )

    val levelTypography = typographyFor(template.fontProfile)

    CompositionLocalProvider(LocalWealthColors provides wealthColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = levelTypography,
            shapes = dynamicShapes,
            content = content
        )
    }
}

private fun Color.blendWith(other: Color, ratio: Float): Color {
    val inv = 1f - ratio
    return Color(
        red = red * inv + other.red * ratio,
        green = green * inv + other.green * ratio,
        blue = blue * inv + other.blue * ratio,
        alpha = alpha
    )
}

private fun luminance(color: Color): Float =
    0.299f * color.red + 0.587f * color.green + 0.114f * color.blue

object DompetKuThemeExtras {
    val wealth: WealthColors
        @Composable get() = LocalWealthColors.current
}
