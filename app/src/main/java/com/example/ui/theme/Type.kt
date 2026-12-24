package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold),
)

val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
)

val Cinzel = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.Medium),
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold),
    Font(R.font.cinzel, FontWeight.ExtraBold),
)

val PlayfairDisplay = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold),
)

val CormorantGaramond = FontFamily(
    Font(R.font.cormorant_garamond, FontWeight.Normal),
    Font(R.font.cormorant_garamond, FontWeight.Medium),
    Font(R.font.cormorant_garamond, FontWeight.SemiBold),
    Font(R.font.cormorant_garamond, FontWeight.Bold),
)

val Outfit = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold),
)

val Orbitron = FontFamily(
    Font(R.font.orbitron, FontWeight.Medium),
    Font(R.font.orbitron, FontWeight.SemiBold),
    Font(R.font.orbitron, FontWeight.Bold),
    Font(R.font.orbitron, FontWeight.ExtraBold),
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
)

/**
 * Karakter tipografi berbeda untuk setiap level tema (Lvl 1 -> Lvl 14).
 * FontFamily diselesaikan melalui getter (bukan constructor enum) untuk mencegah siklus <clinit>.
 */
enum class FontProfile(
    val displayLabel: String,
    val displayTrackingSp: Float = -0.25f,
    val headlineTrackingSp: Float = 0f,
    val labelTrackingSp: Float = 0.25f
) {
    FINTECH_CLEAN(
        displayLabel = "Space Grotesk Clean",
        displayTrackingSp = -0.4f,
        headlineTrackingSp = -0.2f,
        labelTrackingSp = 0.2f
    ),
    WARM_EDITORIAL(
        displayLabel = "Playfair Editorial",
        displayTrackingSp = 0.1f,
        headlineTrackingSp = 0.2f,
        labelTrackingSp = 0.35f
    ),
    BOTANICAL_SERIF(
        displayLabel = "Cormorant Botanica",
        displayTrackingSp = 0.35f,
        headlineTrackingSp = 0.3f,
        labelTrackingSp = 0.4f
    ),
    SWISS_MODERN(
        displayLabel = "JetBrains Swiss",
        displayTrackingSp = -0.6f,
        headlineTrackingSp = 0.1f,
        labelTrackingSp = 0.45f
    ),
    AURORA_GEOMETRIC(
        displayLabel = "Outfit Aurora",
        displayTrackingSp = -0.2f,
        headlineTrackingSp = 0.2f,
        labelTrackingSp = 0.4f
    ),
    ROSE_COUTURE(
        displayLabel = "Playfair Couture",
        displayTrackingSp = 0.3f,
        headlineTrackingSp = 0.35f,
        labelTrackingSp = 0.5f
    ),
    CYBER_FUTURISTIC(
        displayLabel = "Orbitron Cyber",
        displayTrackingSp = 0.55f,
        headlineTrackingSp = 0.6f,
        labelTrackingSp = 0.75f
    ),
    PLATINUM_PRECISION(
        displayLabel = "JetBrains Platinum",
        displayTrackingSp = -0.35f,
        headlineTrackingSp = 0.35f,
        labelTrackingSp = 0.6f
    ),
    ROYAL_SERIF(
        displayLabel = "Playfair Bangsawan",
        displayTrackingSp = 0.3f,
        headlineTrackingSp = 0.7f,
        labelTrackingSp = 0.55f
    ),
    DRAGON_CRYSTAL(
        displayLabel = "Cinzel Kristal",
        displayTrackingSp = 0.7f,
        headlineTrackingSp = 0.85f,
        labelTrackingSp = 0.65f
    ),
    SULTAN_IMPERIAL(
        displayLabel = "Cinzel Sultan 24K",
        displayTrackingSp = 0.9f,
        headlineTrackingSp = 1.0f,
        labelTrackingSp = 0.75f
    ),
    LIBRA_CELESTIAL(
        displayLabel = "Cinzel Astral Mythic",
        displayTrackingSp = 1.05f,
        headlineTrackingSp = 0.85f,
        labelTrackingSp = 0.85f
    ),
    LION_SUPREME(
        displayLabel = "Cinzel Raja Supreme",
        displayTrackingSp = 1.25f,
        headlineTrackingSp = 1.15f,
        labelTrackingSp = 0.95f
    ),
    GALAXY_COSMIC(
        displayLabel = "Orbitron Galaksi",
        displayTrackingSp = 0.95f,
        headlineTrackingSp = 0.85f,
        labelTrackingSp = 0.8f
    ),
    EAGLE_MAJESTIC(
        displayLabel = "Cinzel Elang Maharaja",
        displayTrackingSp = 1.35f,
        headlineTrackingSp = 1.1f,
        labelTrackingSp = 0.95f
    ),
    THRONE_ROYAL(
        displayLabel = "Cinzel Tahta Emas",
        displayTrackingSp = 1.4f,
        headlineTrackingSp = 1.2f,
        labelTrackingSp = 1.0f
    ),
    KING_IMPERIAL(
        displayLabel = "Cinzel Mahkota Raja",
        displayTrackingSp = 1.45f,
        headlineTrackingSp = 1.25f,
        labelTrackingSp = 1.05f
    ),
    QUEEN_SUPREME(
        displayLabel = "Playfair Ratu Diamond",
        displayTrackingSp = 1.15f,
        headlineTrackingSp = 1.1f,
        labelTrackingSp = 1.1f
    ),
    IMLEK_IMPERIAL(
        displayLabel = "Cinzel Imlek Istana",
        displayTrackingSp = 1.3f,
        headlineTrackingSp = 1.1f,
        labelTrackingSp = 0.95f
    ),
    NEW_YEAR_GALA(
        displayLabel = "Playfair Gala Emas",
        displayTrackingSp = 1.05f,
        headlineTrackingSp = 0.95f,
        labelTrackingSp = 0.9f
    ),
    NATAL_ROYAL(
        displayLabel = "Cormorant Natal Royal",
        displayTrackingSp = 0.95f,
        headlineTrackingSp = 0.9f,
        labelTrackingSp = 0.85f
    ),
    VALENTINE_ROMANCE(
        displayLabel = "Playfair Valentine Rose",
        displayTrackingSp = 1.0f,
        headlineTrackingSp = 0.95f,
        labelTrackingSp = 0.9f
    ),
    NYEPI_SACRED(
        displayLabel = "Cormorant Nyepi Suci",
        displayTrackingSp = 1.15f,
        headlineTrackingSp = 1.05f,
        labelTrackingSp = 0.95f
    ),
    IDUL_FITRI_ROYAL(
        displayLabel = "Cinzel Idul Fitri Emas",
        displayTrackingSp = 1.3f,
        headlineTrackingSp = 1.15f,
        labelTrackingSp = 1.0f
    ),
    IDUL_ADHA_SUPREME(
        displayLabel = "Cinzel Idul Adha Agung",
        displayTrackingSp = 1.4f,
        headlineTrackingSp = 1.2f,
        labelTrackingSp = 1.05f
    ),
    JUSTICE_SOVEREIGN(
        displayLabel = "Cinzel Dewi Keadilan",
        displayTrackingSp = 1.45f,
        headlineTrackingSp = 1.25f,
        labelTrackingSp = 1.05f
    ),
    CONSTELLATION_ASTRAL(
        displayLabel = "Cinzel Rasi Bintang",
        displayTrackingSp = 1.5f,
        headlineTrackingSp = 1.2f,
        labelTrackingSp = 1.1f
    );

    val displayFamily: FontFamily
        get() = when (this) {
            FINTECH_CLEAN -> SpaceGrotesk
            WARM_EDITORIAL -> PlayfairDisplay
            BOTANICAL_SERIF -> CormorantGaramond
            SWISS_MODERN -> JetBrainsMono
            AURORA_GEOMETRIC -> Outfit
            ROSE_COUTURE -> PlayfairDisplay
            CYBER_FUTURISTIC -> Orbitron
            PLATINUM_PRECISION -> JetBrainsMono
            ROYAL_SERIF -> PlayfairDisplay
            DRAGON_CRYSTAL -> Cinzel
            SULTAN_IMPERIAL -> Cinzel
            LIBRA_CELESTIAL -> Cinzel
            LION_SUPREME -> Cinzel
            GALAXY_COSMIC -> Orbitron
            EAGLE_MAJESTIC -> Cinzel
            THRONE_ROYAL -> Cinzel
            KING_IMPERIAL -> Cinzel
            QUEEN_SUPREME -> PlayfairDisplay
            IMLEK_IMPERIAL -> Cinzel
            NEW_YEAR_GALA -> PlayfairDisplay
            NATAL_ROYAL -> CormorantGaramond
            VALENTINE_ROMANCE -> PlayfairDisplay
            NYEPI_SACRED -> CormorantGaramond
            IDUL_FITRI_ROYAL -> Cinzel
            IDUL_ADHA_SUPREME -> Cinzel
            JUSTICE_SOVEREIGN -> Cinzel
            CONSTELLATION_ASTRAL -> Cinzel
        }

    val headlineFamily: FontFamily
        get() = when (this) {
            FINTECH_CLEAN -> PlusJakartaSans
            WARM_EDITORIAL -> PlayfairDisplay
            BOTANICAL_SERIF -> CormorantGaramond
            SWISS_MODERN -> Outfit
            AURORA_GEOMETRIC -> SpaceGrotesk
            ROSE_COUTURE -> CormorantGaramond
            CYBER_FUTURISTIC -> Orbitron
            PLATINUM_PRECISION -> Outfit
            ROYAL_SERIF -> Cinzel
            DRAGON_CRYSTAL -> Cinzel
            SULTAN_IMPERIAL -> Cinzel
            LIBRA_CELESTIAL -> PlayfairDisplay
            LION_SUPREME -> Cinzel
            GALAXY_COSMIC -> Orbitron
            EAGLE_MAJESTIC -> PlayfairDisplay
            THRONE_ROYAL -> Cinzel
            KING_IMPERIAL -> Cinzel
            QUEEN_SUPREME -> CormorantGaramond
            IMLEK_IMPERIAL -> PlayfairDisplay
            NEW_YEAR_GALA -> Cinzel
            NATAL_ROYAL -> Cinzel
            VALENTINE_ROMANCE -> CormorantGaramond
            NYEPI_SACRED -> Cinzel
            IDUL_FITRI_ROYAL -> PlayfairDisplay
            IDUL_ADHA_SUPREME -> CormorantGaramond
            JUSTICE_SOVEREIGN -> PlayfairDisplay
            CONSTELLATION_ASTRAL -> Outfit
        }

    val bodyFamily: FontFamily
        get() = when (this) {
            FINTECH_CLEAN,
            WARM_EDITORIAL,
            BOTANICAL_SERIF,
            ROSE_COUTURE,
            ROYAL_SERIF,
            SULTAN_IMPERIAL,
            NATAL_ROYAL,
            NYEPI_SACRED,
            IDUL_FITRI_ROYAL,
            CONSTELLATION_ASTRAL -> PlusJakartaSans
            SWISS_MODERN,
            AURORA_GEOMETRIC,
            CYBER_FUTURISTIC,
            PLATINUM_PRECISION,
            DRAGON_CRYSTAL,
            LIBRA_CELESTIAL,
            LION_SUPREME,
            GALAXY_COSMIC,
            EAGLE_MAJESTIC,
            THRONE_ROYAL,
            KING_IMPERIAL,
            QUEEN_SUPREME,
            IMLEK_IMPERIAL,
            NEW_YEAR_GALA,
            VALENTINE_ROMANCE,
            IDUL_ADHA_SUPREME,
            JUSTICE_SOVEREIGN -> Outfit
        }
}

fun typographyFor(profile: FontProfile): Typography {
    val isCompactWideFont = profile == FontProfile.CYBER_FUTURISTIC ||
        profile == FontProfile.SULTAN_IMPERIAL ||
        profile == FontProfile.LIBRA_CELESTIAL ||
        profile == FontProfile.LION_SUPREME ||
        profile == FontProfile.GALAXY_COSMIC ||
        profile == FontProfile.EAGLE_MAJESTIC ||
        profile == FontProfile.THRONE_ROYAL ||
        profile == FontProfile.KING_IMPERIAL ||
        profile == FontProfile.IMLEK_IMPERIAL ||
        profile == FontProfile.IDUL_FITRI_ROYAL ||
        profile == FontProfile.IDUL_ADHA_SUPREME ||
        profile == FontProfile.JUSTICE_SOVEREIGN ||
        profile == FontProfile.CONSTELLATION_ASTRAL
    val displayScale = if (isCompactWideFont) 0.85f else 1f
    val headlineScale = if (profile == FontProfile.CYBER_FUTURISTIC || profile == FontProfile.GALAXY_COSMIC) 0.85f else 1f

    return Typography(
        displayLarge = TextStyle(
            fontFamily = profile.displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (36f * displayScale).sp,
            lineHeight = (42f * displayScale).sp,
            letterSpacing = profile.displayTrackingSp.sp
        ),
        displayMedium = TextStyle(
            fontFamily = profile.displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (28f * displayScale).sp,
            lineHeight = (34f * displayScale).sp,
            letterSpacing = profile.displayTrackingSp.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = profile.headlineFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * headlineScale).sp,
            lineHeight = (30f * headlineScale).sp,
            letterSpacing = profile.headlineTrackingSp.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = profile.headlineFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (20f * headlineScale).sp,
            lineHeight = (26f * headlineScale).sp,
            letterSpacing = (profile.headlineTrackingSp * 0.7f).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = profile.displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (18f * displayScale).sp,
            lineHeight = 24.sp,
            letterSpacing = (profile.displayTrackingSp * 0.5f).sp
        ),
        titleLarge = TextStyle(
            fontFamily = profile.headlineFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            letterSpacing = (profile.headlineTrackingSp * 0.5f).sp
        ),
        titleMedium = TextStyle(
            fontFamily = profile.bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp
        ),
        titleSmall = TextStyle(
            fontFamily = profile.bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = profile.bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = profile.bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        bodySmall = TextStyle(
            fontFamily = profile.bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelLarge = TextStyle(
            fontFamily = profile.headlineFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = (profile.labelTrackingSp * 0.6f).sp
        ),
        labelMedium = TextStyle(
            fontFamily = profile.bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = profile.labelTrackingSp.sp
        ),
        labelSmall = TextStyle(
            fontFamily = profile.bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            letterSpacing = (profile.labelTrackingSp * 0.8f).sp
        )
    )
}

val DompetKuTypography: Typography by lazy { typographyFor(FontProfile.FINTECH_CLEAN) }
