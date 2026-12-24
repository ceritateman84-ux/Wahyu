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

    val colorScheme = if (darkTheme) {
        val onPrimaryColor = if (luminance(template.primaryDark) > 0.45f) Color(0xFF0A1412) else Color.White
        darkColorScheme(
            primary = template.primaryDark,
            onPrimary = onPrimaryColor,
            primaryContainer = template.primaryDark.copy(alpha = 0.2f),
            onPrimaryContainer = template.primaryDark,
            secondary = template.secondaryDark,
            onSecondary = Color(0xFF1A1405),
            secondaryContainer = template.secondaryDark.copy(alpha = 0.2f),
            onSecondaryContainer = template.secondaryDark,
            tertiary = template.tertiaryDark,
            onTertiary = Color(0xFF041C24),
            tertiaryContainer = template.tertiaryDark.copy(alpha = 0.2f),
            onTertiaryContainer = template.tertiaryDark,
            background = template.bgDark,
            onBackground = Color(0xFFF0F4F2),
            surface = template.cardDark,
            onSurface = Color(0xFFF0F4F2),
            surfaceVariant = template.cardDark.blendWith(Color.White, 0.08f),
            onSurfaceVariant = Color(0xFFA8B5B0),
            surfaceContainerLowest = template.bgDark,
            surfaceContainerLow = template.bgDark.blendWith(Color.White, 0.03f),
            surfaceContainer = template.cardDark,
            surfaceContainerHigh = template.cardDark.blendWith(Color.White, 0.06f),
            surfaceContainerHighest = template.cardDark.blendWith(Color.White, 0.11f),
            outline = template.borderDark.blendWith(Color.White, 0.2f),
            outlineVariant = template.borderDark,
            error = ExpenseCoralDark,
            onError = Color(0xFF560D0D),
            errorContainer = Color(0xFF471B1B),
            onErrorContainer = Color(0xFFFFD6D6)
        )
    } else {
        lightColorScheme(
            primary = template.primaryLight,
            onPrimary = Color.White,
            primaryContainer = template.primaryLight.copy(alpha = 0.14f),
            onPrimaryContainer = template.primaryLight,
            secondary = template.secondaryLight,
            onSecondary = Color.White,
            secondaryContainer = template.secondaryLight.copy(alpha = 0.16f),
            onSecondaryContainer = template.secondaryLight.blendWith(Color.Black, 0.25f),
            tertiary = template.tertiaryLight,
            onTertiary = Color.White,
            tertiaryContainer = template.tertiaryLight.copy(alpha = 0.14f),
            onTertiaryContainer = template.tertiaryLight,
            background = template.bgLight,
            onBackground = Color(0xFF101C18),
            surface = template.cardLight,
            onSurface = Color(0xFF101C18),
            surfaceVariant = template.bgLight.blendWith(Color.Black, 0.04f),
            onSurfaceVariant = Color(0xFF52625C),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = template.bgLight.blendWith(Color.White, 0.5f),
            surfaceContainer = template.cardLight,
            surfaceContainerHigh = template.bgLight.blendWith(Color.Black, 0.045f),
            surfaceContainerHighest = template.bgLight.blendWith(Color.Black, 0.09f),
            outline = template.borderLight.blendWith(Color.Black, 0.22f),
            outlineVariant = template.borderLight,
            error = ExpenseCoral,
            onError = Color.White,
            errorContainer = Color(0xFFFCE8E8),
            onErrorContainer = Color(0xFF701313)
        )
    }

    val wealthColors = WealthColors(
        income = if (darkTheme) WealthGreenDark else WealthGreen,
        expense = if (darkTheme) ExpenseCoralDark else ExpenseCoral,
        warning = if (darkTheme) AlertAmberDark else AlertAmber,
        gold = if (darkTheme) Color(0xFFF5C451) else ChampagneGold,
        info = if (darkTheme) template.tertiaryDark else template.tertiaryLight,
        heroDeep = template.heroStart,
        heroMid = template.heroMid,
        heroAccent = template.heroEnd,
        subtleBorder = if (darkTheme) template.borderDark else template.borderLight,
        glow = template.accentGlow,
        isDark = darkTheme,
        activeTemplate = template
    )

    val levelTypography = typographyFor(template.fontProfile)

    CompositionLocalProvider(LocalWealthColors provides wealthColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = levelTypography,
            shapes = DompetKuShapes,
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
