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
    val heroAccent: Color,
    val subtleBorder: Color,
    val isDark: Boolean
)

val LocalWealthColors = staticCompositionLocalOf {
    WealthColors(
        income = WealthGreen,
        expense = ExpenseCoral,
        warning = AlertAmber,
        gold = ChampagneGold,
        info = JadeInfo,
        heroDeep = EmeraldDeep,
        heroAccent = EmeraldPrimary,
        subtleBorder = SubtleBorderLight,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = ChampagneGold,
    onSecondary = Color.White,
    secondaryContainer = ChampagneGoldSoft,
    onSecondaryContainer = Color(0xFF4A3100),
    tertiary = JadeInfo,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD6F1F4),
    onTertiaryContainer = Color(0xFF00363C),
    background = AlabasterBg,
    onBackground = InkText,
    surface = PureWhiteCard,
    onSurface = InkText,
    surfaceVariant = SoftTintCard,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FBFA),
    surfaceContainer = PureWhiteCard,
    surfaceContainerHigh = SoftTintCard,
    surfaceContainerHighest = SurfaceHighLight,
    outline = Color(0xFF8C9F98),
    outlineVariant = SubtleBorderLight,
    error = ExpenseCoral,
    onError = Color.White,
    errorContainer = Color(0xFFFCE8E8),
    onErrorContainer = Color(0xFF701313)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = Color(0xFF003828),
    primaryContainer = EmeraldSoftDark,
    onPrimaryContainer = Color(0xFF9DF0D0),
    secondary = ChampagneGoldDark,
    onSecondary = Color(0xFF3E2900),
    secondaryContainer = ChampagneGoldSoftDark,
    onSecondaryContainer = Color(0xFFFFDE9C),
    tertiary = JadeInfoDark,
    onTertiary = Color(0xFF003549),
    tertiaryContainer = Color(0xFF0C3647),
    onTertiaryContainer = Color(0xFFBDEBFF),
    background = MidnightPineBg,
    onBackground = MistText,
    surface = CharcoalPineCard,
    onSurface = MistText,
    surfaceVariant = ElevatedPineCard,
    onSurfaceVariant = MutedMist,
    surfaceContainerLowest = Color(0xFF080F0D),
    surfaceContainerLow = Color(0xFF0F1A17),
    surfaceContainer = CharcoalPineCard,
    surfaceContainerHigh = ElevatedPineCard,
    surfaceContainerHighest = HighPineCard,
    outline = Color(0xFF567067),
    outlineVariant = SubtleBorderDark,
    error = ExpenseCoralDark,
    onError = Color(0xFF560D0D),
    errorContainer = Color(0xFF471B1B),
    onErrorContainer = Color(0xFFFFD6D6)
)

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
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val wealthColors = if (darkTheme) {
        WealthColors(
            income = WealthGreenDark,
            expense = ExpenseCoralDark,
            warning = AlertAmberDark,
            gold = ChampagneGoldDark,
            info = JadeInfoDark,
            heroDeep = Color(0xFF062C22),
            heroAccent = Color(0xFF0B523D),
            subtleBorder = SubtleBorderDark,
            isDark = true
        )
    } else {
        WealthColors(
            income = WealthGreen,
            expense = ExpenseCoral,
            warning = AlertAmber,
            gold = ChampagneGold,
            info = JadeInfo,
            heroDeep = EmeraldDeep,
            heroAccent = EmeraldPrimary,
            subtleBorder = SubtleBorderLight,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalWealthColors provides wealthColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DompetKuTypography,
            shapes = DompetKuShapes,
            content = content
        )
    }
}

object DompetKuThemeExtras {
    val wealth: WealthColors
        @Composable get() = LocalWealthColors.current
}
