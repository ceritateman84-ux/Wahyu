package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppTemplate
import com.example.ui.theme.Cinzel
import com.example.ui.theme.CormorantGaramond
import com.example.ui.theme.DompetKuThemeExtras
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.Orbitron
import com.example.ui.theme.Outfit
import com.example.ui.theme.PlayfairDisplay

enum class MenuFontRole {
    DASHBOARD,
    MONEY,
    WEALTH,
    PLAN,
    INSIGHTS,
    THEME_STORE,
    BUSINESS
}

/**
 * Mengembalikan karakter font berbeda berdasarkan MENU sekaligus LEVEL tampilan yang sedang aktif.
 */
fun menuDisplayFontFamily(role: MenuFontRole, template: AppTemplate): FontFamily {
    val profile = template.fontProfile
    return when {
        template.level >= 11 -> profile.displayFamily
        role == MenuFontRole.DASHBOARD -> profile.headlineFamily
        role == MenuFontRole.MONEY -> if (template.level >= 5) JetBrainsMono else profile.bodyFamily
        role == MenuFontRole.WEALTH -> if (template.level >= 3) PlayfairDisplay else profile.displayFamily
        role == MenuFontRole.PLAN -> if (template.level >= 6) Outfit else CormorantGaramond
        role == MenuFontRole.INSIGHTS -> if (template.level >= 7) Orbitron else profile.headlineFamily
        role == MenuFontRole.THEME_STORE -> Cinzel
        role == MenuFontRole.BUSINESS -> if (template.level >= 9) Cinzel else Outfit
        else -> profile.headlineFamily
    }
}

/**
 * Brush animasi kilau teks untuk level tinggi (Lv 9–14: Platinum, Zamrud, Naga, Libra, Singa Supreme).
 */
@Composable
fun rememberLevelTextShimmerBrush(
    template: AppTemplate,
    fallbackColor: Color = Color.White
): Brush? {
    if (template.level < 9) return null
    val infinite = rememberInfiniteTransition(label = "txt_shimmer_${template.id}")
    val shift by infinite.animateFloat(
        initialValue = -200f,
        targetValue = 700f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (template.level >= 13) 3000 else 4400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "txt_shift"
    )
    val palette = when {
        template.hasConstellationFx -> listOf(
            Color(0xFF7DD3FC),
            Color(0xFFFFFFFF),
            Color(0xFFFFE599),
            Color(0xFFC084FC),
            Color(0xFF38BDF8),
            Color(0xFFFFF3C4)
        )
        template.hasLadyJusticeFx -> listOf(
            Color(0xFFFFE599),
            Color(0xFFFFFFFF),
            Color(0xFFFFD66B),
            Color(0xFFFB7185),
            Color(0xFFD4AF37),
            Color(0xFFFFF3C4)
        )
        template.hasIdulAdhaFx -> listOf(
            Color(0xFFFFE599),
            Color(0xFFFFFFFF),
            Color(0xFF93C5FD),
            Color(0xFFFFD66B),
            Color(0xFFF59E0B),
            Color(0xFFFFE599)
        )
        template.hasIdulFitriFx -> listOf(
            Color(0xFFFFE599),
            Color(0xFFFFFFFF),
            Color(0xFF6EE7B7),
            Color(0xFFFFD66B),
            Color(0xFF34D399)
        )
        template.hasNyepiFx -> listOf(
            Color(0xFFF1F5F9),
            Color(0xFFFFFFFF),
            Color(0xFFFDE68A),
            Color(0xFFA5B4FC),
            Color(0xFFE2E8F0)
        )
        template.hasValentineFx -> listOf(
            Color(0xFFFBCFE8),
            Color(0xFFFFFFFF),
            Color(0xFFFB7185),
            Color(0xFFFFE599),
            Color(0xFFF9A8D4)
        )
        template.hasNatalFx -> listOf(
            Color(0xFFFFE599),
            Color(0xFFFFFFFF),
            Color(0xFF6EE7B7),
            Color(0xFFFFE599),
            Color(0xFFFDA4AF)
        )
        template.hasNewYearFx -> listOf(
            Color(0xFFFDE68A),
            Color(0xFFFFFFFF),
            Color(0xFFE2E8F0),
            Color(0xFFFBBF24),
            Color(0xFFFDE68A)
        )
        template.hasImlekFx -> listOf(
            Color(0xFFFFD166),
            Color(0xFFFFF3C4),
            Color(0xFFFB7185),
            Color(0xFFF59E0B),
            Color(0xFFFFD166)
        )
        template.hasQueenCrown3DFx -> listOf(
            Color(0xFFFBCFE8),
            Color(0xFFFFFFFF),
            Color(0xFFD8B4FE),
            Color(0xFF7DD3FC),
            Color(0xFFFFE599),
            Color(0xFFF9A8D4)
        )
        template.hasKingCrown3DFx -> listOf(
            Color(0xFFFFD66B),
            Color(0xFFFFFFFF),
            Color(0xFF60A5FA),
            Color(0xFF34D399),
            Color(0xFFFB7185),
            Color(0xFFFFD66B)
        )
        template.hasThrone3DFx -> listOf(
            Color(0xFFFFD166),
            Color(0xFFFFFFFF),
            Color(0xFFFB7185),
            Color(0xFFF59E0B),
            Color(0xFFFFE599)
        )
        template.hasEagleSupremeFx -> listOf(
            Color(0xFFFFD66B),
            Color(0xFFFFFFFF),
            Color(0xFF7DD3FC),
            Color(0xFFFFE599),
            Color(0xFFF59E0B),
            Color(0xFFFFD66B)
        )
        template.hasGalaxyOrbitFx -> listOf(
            Color(0xFF67E8F9),
            Color(0xFFFFFFFF),
            Color(0xFFC084FC),
            Color(0xFFFFE599),
            Color(0xFF38BDF8)
        )
        template.hasLionSupremeFx -> listOf(
            Color(0xFFFFD166),
            Color(0xFFFFFFFF),
            Color(0xFFFF6B6B),
            Color(0xFFFFE599),
            Color(0xFFFFD166)
        )
        template.hasLibraScales -> listOf(
            Color(0xFFFFE599),
            Color(0xFFFFFFFF),
            Color(0xFF7DD3FC),
            Color(0xFFD8B4FE),
            Color(0xFFFFE599)
        )
        template.level == 12 -> listOf(
            Color(0xFFFFD66B),
            Color(0xFFFFF8DC),
            Color(0xFFB8860B),
            Color(0xFFFFE599)
        )
        template.level == 11 -> listOf(
            Color(0xFFE0F2FE),
            Color(0xFFFFFFFF),
            Color(0xFF38BDF8),
            Color(0xFFE0F2FE)
        )
        template.level == 10 -> listOf(
            Color(0xFFF5C451),
            Color(0xFF6EE7B7),
            Color(0xFFFFE599),
            Color(0xFF34D399)
        )
        else -> listOf(
            Color(0xFFE2E8F0),
            Color(0xFFFFFFFF),
            Color(0xFF94A3B8),
            fallbackColor
        )
    }
    return Brush.linearGradient(
        colors = palette,
        start = Offset(shift, 0f),
        end = Offset(shift + 320f, 80f)
    )
}

/**
 * Header menu terpadu dengan efek font, letter-spacing, dan kilau cahaya menyesuaikan level + menu.
 */
@Composable
fun StyledMenuTitle(
    text: String,
    menuRole: MenuFontRole,
    modifier: Modifier = Modifier,
    fontSizeSp: Float = 23f,
    maxLines: Int = 1
) {
    val tpl = DompetKuThemeExtras.wealth.activeTemplate
    val fontFamily = menuDisplayFontFamily(menuRole, tpl)
    val shimmer = rememberLevelTextShimmerBrush(tpl, MaterialTheme.colorScheme.onBackground)
    val tracking = when {
        tpl.level >= 16 -> 1.25.sp
        tpl.level >= 13 -> 1.05.sp
        tpl.level >= 11 -> 0.8.sp
        menuRole == MenuFontRole.THEME_STORE -> 0.6.sp
        fontFamily == Orbitron -> 0.55.sp
        else -> 0.sp
    }
    val glowShadow = if (tpl.level >= 6) {
        Shadow(
            color = tpl.accentGlow.copy(alpha = if (tpl.level >= 12) 0.55f else 0.30f),
            offset = Offset(0f, 2f),
            blurRadius = if (tpl.level >= 12) 12f else 6f
        )
    } else null

    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp + 6f).sp,
        letterSpacing = tracking,
        shadow = glowShadow
    )

    Text(
        text = text,
        style = if (shimmer != null) baseStyle.copy(brush = shimmer) else baseStyle.copy(color = MaterialTheme.colorScheme.onBackground),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Lencana pembuat aplikasi "by.wahyu" dengan aksen elegan mengikuti level tema aktif.
 */
@Composable
fun ByWahyuBadge(modifier: Modifier = Modifier) {
    val wealth = DompetKuThemeExtras.wealth
    val tpl = wealth.activeTemplate
    val shimmer = rememberLevelTextShimmerBrush(tpl, MaterialTheme.colorScheme.primary)

    Surface(
        shape = RoundedCornerShape(99.dp),
        color = tpl.accentGlow.copy(alpha = if (wealth.isDark) 0.16f else 0.12f),
        modifier = modifier.border(
            width = 0.8.dp,
            color = tpl.accentGlow.copy(alpha = if (tpl.level >= 11) 0.72f else 0.36f),
            shape = RoundedCornerShape(99.dp)
        )
    ) {
        Text(
            text = "by.wahyu",
            style = TextStyle(
                fontFamily = tpl.fontProfile.displayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.7.sp,
                brush = shimmer
            ).let { if (shimmer == null) it.copy(color = MaterialTheme.colorScheme.primary) else it },
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StyledMenuHeaderRow(
    title: String,
    subtitle: String,
    menuRole: MenuFontRole,
    modifier: Modifier = Modifier,
    showCreatorBadge: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StyledMenuTitle(text = title, menuRole = menuRole, modifier = Modifier.weight(1f, fill = false))
                if (showCreatorBadge) {
                    Spacer(Modifier.width(8.dp))
                    ByWahyuBadge()
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing?.invoke()
    }
}
