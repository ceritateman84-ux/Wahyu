package com.example.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class EffectTier {
    NONE,             // Lvl 1-2: Bersih + ukiran halus
    CORNER_GLOW,      // Lvl 3-4: Ukiran + cahaya sudut lembut bernapas
    AURORA_WAVE,      // Lvl 5-6: Ukiran mewah + gelombang aurora hidup
    NEON_PULSE,       // Lvl 7-8: Artwork Kupu-Kupu / Berlian + aura & orb cahaya
    METALLIC_SWEEP,   // Lvl 9-10: Artwork Platinum / Zamrud Bangsawan + kilau diagonal & ukiran sudut
    SULTAN_PARTICLES  // Lvl 11-16: Naga / Libra / Singa Supreme / Galaksi Nebula / Elang Emas Maharaja
}

enum class AnimationDimension(val badge: String, val label: String) {
    D1_LINEAR("1D", "Dimensi 1D • Garis & Kilau"),
    D2_PLANAR("2D", "Dimensi 2D • Orbit & Bidang"),
    D3_PERSPECTIVE("3D", "Dimensi 3D • Ruang & Perspektif")
}

enum class HeroMotif {
    STANDARD_EMERALD,        // Lvl 1
    WAVE_FILIGREE,           // Lvl 2
    MANDALA_ARCH,            // Lvl 3
    BOTANICAL_FILIGREE,      // Lvl 4
    WATCH_GUILLOCHE,         // Lvl 5
    AURORA_RIBBON,           // Lvl 6
    ROSE_BUTTERFLY,          // Lvl 7
    PRISM_DIAMOND,           // Lvl 8
    PLATINUM_DIAMOND,        // Lvl 9
    ROYAL_EMERALD_BUTTERFLY, // Lvl 10
    CRYSTAL_DRAGON_DIAMOND,  // Lvl 11
    IMPERIAL_GOLDEN_DRAGON,  // Lvl 12
    CELESTIAL_LIBRA_SCALES,  // Lvl 13 — Mythic
    SUPREME_SOLAR_LION,      // Lvl 14 — Supreme
    GALAXY_SPIRAL_NEBULA,    // Lvl 15 — 3D Galaksi
    ROYAL_GOLDEN_EAGLE,      // Lvl 16 — 3D Maharaja
    ROYAL_GOLDEN_THRONE,     // Lvl 17 — 3D Kursi Tahta
    IMPERIAL_KING_CROWN,     // Lvl 18 — 3D Mahkota Raja
    SUPREME_QUEEN_CROWN      // Lvl 19 — 3D Mahkota Ratu Puncak!
}

data class AppTemplate(
    val id: String,
    val level: Int,
    val name: String,
    val tierLabel: String,
    val tagline: String,
    val requiredAds: Int = 0, // Semua terbuka gratis otomatis!
    val forceDarkLuxury: Boolean = false,
    val effectTier: EffectTier,
    val motif: HeroMotif,
    val fontProfile: FontProfile,
    @DrawableRes val heroArtRes: Int? = null,
    val artTint: Color? = null,
    val hasOuterAura: Boolean = false,
    val hasMovingDragon: Boolean = false,
    val hasMovingButterfly: Boolean = false,
    val hasOrbitingDiamonds: Boolean = false,
    val hasLibraScales: Boolean = false,
    val hasPrismaticBling: Boolean = false,
    val hasLionSupremeFx: Boolean = false,
    val hasGalaxyOrbitFx: Boolean = false,
    val hasEagleSupremeFx: Boolean = false,
    val hasThrone3DFx: Boolean = false,
    val hasKingCrown3DFx: Boolean = false,
    val hasQueenCrown3DFx: Boolean = false,
    // Primary brand palette
    val primaryLight: Color,
    val primaryDark: Color,
    val secondaryLight: Color,
    val secondaryDark: Color,
    val tertiaryLight: Color,
    val tertiaryDark: Color,
    // Hero banner & ambient visuals
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val accentGlow: Color,
    val bgLight: Color,
    val cardLight: Color,
    val bgDark: Color,
    val cardDark: Color,
    val borderLight: Color,
    val borderDark: Color,
    val particlePrimary: Color,
    val particleSecondary: Color
) {
    val animationDimension: AnimationDimension
        get() = when {
            level >= 15 -> AnimationDimension.D3_PERSPECTIVE
            level >= 7 -> AnimationDimension.D2_PLANAR
            else -> AnimationDimension.D1_LINEAR
        }

    val depthIntensity: Float
        get() = when {
            level >= 19 -> 1.0f
            level == 18 -> 0.85f
            level == 17 -> 0.72f
            level == 16 -> 0.58f
            level == 15 -> 0.45f
            else -> 0f
        }
}

object AppTemplates {
    const val DEFAULT_ID = "emerald_standard"

    val all: List<AppTemplate> = listOf(
        // Level 1: Standar Emerald
        AppTemplate(
            id = "emerald_standard",
            level = 1,
            name = "Standar Emerald",
            tierLabel = "Standar",
            tagline = "Tampilan klasik zamrud elegan untuk memulai perjalanan finansial.",
            effectTier = EffectTier.NONE,
            motif = HeroMotif.STANDARD_EMERALD,
            fontProfile = FontProfile.FINTECH_CLEAN,
            heroArtRes = R.drawable.img_wealth_hero_1797956731887,
            primaryLight = Color(0xFF0B6B4F),
            primaryDark = Color(0xFF34D399),
            secondaryLight = Color(0xFFD4921E),
            secondaryDark = Color(0xFFF0B94A),
            tertiaryLight = Color(0xFF0E7C86),
            tertiaryDark = Color(0xFF38BDF8),
            heroStart = Color(0xFF04261D),
            heroMid = Color(0xFF0B6B4F),
            heroEnd = Color(0xFF109E74),
            accentGlow = Color(0xFF10B981),
            bgLight = Color(0xFFF3F6F4),
            cardLight = Color(0xFFFFFFFF),
            bgDark = Color(0xFF0B1412),
            cardDark = Color(0xFF13201D),
            borderLight = Color(0xFFD6DFDB),
            borderDark = Color(0xFF283D38),
            particlePrimary = Color(0xFF10B981),
            particleSecondary = Color(0xFFF0B94A)
        ),

        // Level 2: Ukiran Ombak Samudra
        AppTemplate(
            id = "ocean_classic",
            level = 2,
            name = "Biru Samudra",
            tierLabel = "Klasik",
            tagline = "Ukiran garis gelombang biru perbankan dengan kilau sudut lembut.",
            effectTier = EffectTier.NONE,
            motif = HeroMotif.WAVE_FILIGREE,
            fontProfile = FontProfile.FINTECH_CLEAN,
            primaryLight = Color(0xFF145DA0),
            primaryDark = Color(0xFF60A5FA),
            secondaryLight = Color(0xFF0EA5E9),
            secondaryDark = Color(0xFF38BDF8),
            tertiaryLight = Color(0xFF0284C7),
            tertiaryDark = Color(0xFF7DD3FC),
            heroStart = Color(0xFF071B36),
            heroMid = Color(0xFF123C6E),
            heroEnd = Color(0xFF1D6FB8),
            accentGlow = Color(0xFF60A5FA),
            bgLight = Color(0xFFF2F6FA),
            cardLight = Color(0xFFFFFFFF),
            bgDark = Color(0xFF09131F),
            cardDark = Color(0xFF112032),
            borderLight = Color(0xFFD3DFEC),
            borderDark = Color(0xFF223952),
            particlePrimary = Color(0xFF60A5FA),
            particleSecondary = Color(0xFFBAE6FD)
        ),

        // Level 3: Ukiran Mandala Emas Hangat
        AppTemplate(
            id = "caramel_sunset",
            level = 3,
            name = "Senja Karamel",
            tierLabel = "Hangat",
            tagline = "Ukiran lengkung mandala amber hangat dengan taburan bling emas halus.",
            effectTier = EffectTier.CORNER_GLOW,
            motif = HeroMotif.MANDALA_ARCH,
            fontProfile = FontProfile.WARM_EDITORIAL,
            primaryLight = Color(0xFFB45309),
            primaryDark = Color(0xFFFBBF24),
            secondaryLight = Color(0xFFDC6803),
            secondaryDark = Color(0xFFFB923C),
            tertiaryLight = Color(0xFF9A3412),
            tertiaryDark = Color(0xFFFDBA74),
            heroStart = Color(0xFF2E1205),
            heroMid = Color(0xFF8C310A),
            heroEnd = Color(0xFFD97706),
            accentGlow = Color(0xFFFBBF24),
            bgLight = Color(0xFFFBF6F0),
            cardLight = Color(0xFFFFFFFF),
            bgDark = Color(0xFF160F0B),
            cardDark = Color(0xFF231812),
            borderLight = Color(0xFFEBDAC7),
            borderDark = Color(0xFF3F2C20),
            particlePrimary = Color(0xFFF59E0B),
            particleSecondary = Color(0xFFFED7AA)
        ),

        // Level 4: Ukiran Daun & Bunga Emas
        AppTemplate(
            id = "mint_minimal",
            level = 4,
            name = "Sage Botanical",
            tierLabel = "Elegan",
            tagline = "Ukiran sulur botani elegan dengan kilau mutiara hijau lembut.",
            effectTier = EffectTier.CORNER_GLOW,
            motif = HeroMotif.BOTANICAL_FILIGREE,
            fontProfile = FontProfile.BOTANICAL_SERIF,
            primaryLight = Color(0xFF2F6F62),
            primaryDark = Color(0xFF5EEAD4),
            secondaryLight = Color(0xFF8C6D46),
            secondaryDark = Color(0xFFE2C290),
            tertiaryLight = Color(0xFF0F766E),
            tertiaryDark = Color(0xFF2DD4BF),
            heroStart = Color(0xFF0D2621),
            heroMid = Color(0xFF215247),
            heroEnd = Color(0xFF3F8A79),
            accentGlow = Color(0xFF5EEAD4),
            bgLight = Color(0xFFF2F7F5),
            cardLight = Color(0xFFFFFFFF),
            bgDark = Color(0xFF0C1614),
            cardDark = Color(0xFF152522),
            borderLight = Color(0xFFCFE0DA),
            borderDark = Color(0xFF29403B),
            particlePrimary = Color(0xFF5EEAD4),
            particleSecondary = Color(0xFFCCFBF1)
        ),

        // Level 5: Ukiran Jam Mewah Guilloché
        AppTemplate(
            id = "graphite_steel",
            level = 5,
            name = "Baja Grafit",
            tierLabel = "Modern",
            tagline = "Ukiran dial jam tangan Swiss guilloché berpadu font presisi modern.",
            effectTier = EffectTier.AURORA_WAVE,
            motif = HeroMotif.WATCH_GUILLOCHE,
            fontProfile = FontProfile.SWISS_MODERN,
            primaryLight = Color(0xFF334155),
            primaryDark = Color(0xFFCBD5E1),
            secondaryLight = Color(0xFF0284C7),
            secondaryDark = Color(0xFF38BDF8),
            tertiaryLight = Color(0xFF475569),
            tertiaryDark = Color(0xFF94A3B8),
            heroStart = Color(0xFF0B1120),
            heroMid = Color(0xFF1C2636),
            heroEnd = Color(0xFF43556C),
            accentGlow = Color(0xFF94A3B8),
            bgLight = Color(0xFFF1F5F9),
            cardLight = Color(0xFFFFFFFF),
            bgDark = Color(0xFF0A0E14),
            cardDark = Color(0xFF131A24),
            borderLight = Color(0xFFCBD5E1),
            borderDark = Color(0xFF283446),
            particlePrimary = Color(0xFFE2E8F0),
            particleSecondary = Color(0xFF38BDF8)
        ),

        // Level 6: Gelombang Aurora & Bintang
        AppTemplate(
            id = "aurora_borealis",
            level = 6,
            name = "Aurora Borealis",
            tierLabel = "Premium",
            tagline = "Ukiran langit utara berkilau dengan gelombang aurora & bintang bling.",
            effectTier = EffectTier.AURORA_WAVE,
            motif = HeroMotif.AURORA_RIBBON,
            fontProfile = FontProfile.AURORA_GEOMETRIC,
            primaryLight = Color(0xFF0D9488),
            primaryDark = Color(0xFF2DD4BF),
            secondaryLight = Color(0xFF7C3AED),
            secondaryDark = Color(0xFFA78BFA),
            tertiaryLight = Color(0xFF0891B2),
            tertiaryDark = Color(0xFF22D3EE),
            heroStart = Color(0xFF042228),
            heroMid = Color(0xFF1F1854),
            heroEnd = Color(0xFF0D9488),
            accentGlow = Color(0xFF2DD4BF),
            bgLight = Color(0xFFF0F7F9),
            cardLight = Color(0xFFFFFFFF),
            bgDark = Color(0xFF07111A),
            cardDark = Color(0xFF10202E),
            borderLight = Color(0xFFCDE2E6),
            borderDark = Color(0xFF1E3A4E),
            particlePrimary = Color(0xFF2DD4BF),
            particleSecondary = Color(0xFFA78BFA)
        ),

        // Level 7: KUPU-KUPU PERMATA ROSE GOLD!
        AppTemplate(
            id = "sakura_executive",
            level = 7,
            name = "Kupu-Kupu Rose Gold",
            tierLabel = "Eksklusif",
            tagline = "Ilustrasi kupu-kupu permata emas berukir + animasi kupu-kupu terbang.",
            effectTier = EffectTier.NEON_PULSE,
            motif = HeroMotif.ROSE_BUTTERFLY,
            fontProfile = FontProfile.ROSE_COUTURE,
            heroArtRes = R.drawable.img_hero_butterfly_1798048892978,
            hasMovingButterfly = true,
            primaryLight = Color(0xFF9D174D),
            primaryDark = Color(0xFFF472B6),
            secondaryLight = Color(0xFFB45309),
            secondaryDark = Color(0xFFFBBF24),
            tertiaryLight = Color(0xFFBE185D),
            tertiaryDark = Color(0xFFF9A8D4),
            heroStart = Color(0xFF29071A),
            heroMid = Color(0xFF701440),
            heroEnd = Color(0xFFB85C68),
            accentGlow = Color(0xFFFBBF24),
            bgLight = Color(0xFFFDF3F6),
            cardLight = Color(0xFFFFFFFF),
            bgDark = Color(0xFF140910),
            cardDark = Color(0xFF22111B),
            borderLight = Color(0xFFF0D0DC),
            borderDark = Color(0xFF562942),
            particlePrimary = Color(0xFFF472B6),
            particleSecondary = Color(0xFFFDE68A)
        ),

        // Level 8: BERLIAN CYBER NEON + AURA!
        AppTemplate(
            id = "cyber_neon",
            level = 8,
            name = "Berlian Cyber Neon",
            tierLabel = "Futuristik",
            tagline = "Ukiran berlian prisma neon dengan font futuristik & aura berpendar.",
            forceDarkLuxury = true,
            effectTier = EffectTier.NEON_PULSE,
            motif = HeroMotif.PRISM_DIAMOND,
            fontProfile = FontProfile.CYBER_FUTURISTIC,
            heroArtRes = R.drawable.img_hero_diamond_1798048892637,
            artTint = Color(0xFF8B5CF6).copy(alpha = 0.24f),
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            primaryLight = Color(0xFF00B4D8),
            primaryDark = Color(0xFF22D3EE),
            secondaryLight = Color(0xFF9333EA),
            secondaryDark = Color(0xFFC084FC),
            tertiaryLight = Color(0xFF10B981),
            tertiaryDark = Color(0xFF34D399),
            heroStart = Color(0xFF060918),
            heroMid = Color(0xFF181442),
            heroEnd = Color(0xFF0E7490),
            accentGlow = Color(0xFF22D3EE),
            bgLight = Color(0xFF070A16),
            cardLight = Color(0xFF10172A),
            bgDark = Color(0xFF070A16),
            cardDark = Color(0xFF10172A),
            borderLight = Color(0xFF2B4C6F),
            borderDark = Color(0xFF2B4C6F),
            particlePrimary = Color(0xFF22D3EE),
            particleSecondary = Color(0xFFC084FC)
        ),

        // Level 9: BERLIAN PLATINUM OBSIDIAN!
        AppTemplate(
            id = "obsidian_silver",
            level = 9,
            name = "Berlian Platinum",
            tierLabel = "Elite",
            tagline = "Hitam obsidian bertabur berlian perak berkilau + kilau logam diagonal.",
            forceDarkLuxury = true,
            effectTier = EffectTier.METALLIC_SWEEP,
            motif = HeroMotif.PLATINUM_DIAMOND,
            fontProfile = FontProfile.PLATINUM_PRECISION,
            heroArtRes = R.drawable.img_hero_diamond_1798048892637,
            artTint = Color(0xFF1E293B).copy(alpha = 0.42f),
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            primaryLight = Color(0xFFE2E8F0),
            primaryDark = Color(0xFFE2E8F0),
            secondaryLight = Color(0xFF94A3B8),
            secondaryDark = Color(0xFFCBD5E1),
            tertiaryLight = Color(0xFF38BDF8),
            tertiaryDark = Color(0xFF7DD3FC),
            heroStart = Color(0xFF09090C),
            heroMid = Color(0xFF1E222B),
            heroEnd = Color(0xFF475061),
            accentGlow = Color(0xFFF1F5F9),
            bgLight = Color(0xFF08090C),
            cardLight = Color(0xFF13151B),
            bgDark = Color(0xFF08090C),
            cardDark = Color(0xFF13151B),
            borderLight = Color(0xFF475061),
            borderDark = Color(0xFF475061),
            particlePrimary = Color(0xFFE2E8F0),
            particleSecondary = Color(0xFF94A3B8)
        ),

        // Level 10: ZAMRUD BANGSAWAN (KUPU-KUPU EMAS + UKIRAN ISTANA!)
        AppTemplate(
            id = "royal_emerald",
            level = 10,
            name = "Kupu-Kupu Bangsawan",
            tierLabel = "Bangsawan",
            tagline = "Zamrud istana berukir emas dengan aura & sepasang kupu-kupu berkilau.",
            forceDarkLuxury = true,
            effectTier = EffectTier.METALLIC_SWEEP,
            motif = HeroMotif.ROYAL_EMERALD_BUTTERFLY,
            fontProfile = FontProfile.ROYAL_SERIF,
            heroArtRes = R.drawable.img_hero_butterfly_1798048892978,
            artTint = Color(0xFF064E3B).copy(alpha = 0.45f),
            hasOuterAura = true,
            hasMovingButterfly = true,
            hasOrbitingDiamonds = true,
            primaryLight = Color(0xFF34D399),
            primaryDark = Color(0xFF34D399),
            secondaryLight = Color(0xFFF0B94A),
            secondaryDark = Color(0xFFF0B94A),
            tertiaryLight = Color(0xFF10B981),
            tertiaryDark = Color(0xFF6EE7B7),
            heroStart = Color(0xFF021A12),
            heroMid = Color(0xFF064E3B),
            heroEnd = Color(0xFF96701A),
            accentGlow = Color(0xFFF5C451),
            bgLight = Color(0xFF04140F),
            cardLight = Color(0xFF0B231B),
            bgDark = Color(0xFF04140F),
            cardDark = Color(0xFF0B231B),
            borderLight = Color(0xFF6B8E5B),
            borderDark = Color(0xFF6B8E5B),
            particlePrimary = Color(0xFFF0B94A),
            particleSecondary = Color(0xFF6EE7B7)
        ),

        // Level 11: BERLIAN & NAGA KRISTAL
        AppTemplate(
            id = "crystal_diamond",
            level = 11,
            name = "Naga Berlian Kristal",
            tierLabel = "Legendaris",
            tagline = "Berlian kristal penuh bling dengan aura biru keluar & naga kristal mengitari kotak.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.CRYSTAL_DRAGON_DIAMOND,
            fontProfile = FontProfile.DRAGON_CRYSTAL,
            heroArtRes = R.drawable.img_hero_diamond_1798048892637,
            hasOuterAura = true,
            hasMovingDragon = true,
            hasOrbitingDiamonds = true,
            primaryLight = Color(0xFF7DD3FC),
            primaryDark = Color(0xFF7DD3FC),
            secondaryLight = Color(0xFFE0F2FE),
            secondaryDark = Color(0xFFE0F2FE),
            tertiaryLight = Color(0xFFA5B4FC),
            tertiaryDark = Color(0xFFA5B4FC),
            heroStart = Color(0xFF040A1E),
            heroMid = Color(0xFF142454),
            heroEnd = Color(0xFF0284C7),
            accentGlow = Color(0xFF7DD3FC),
            bgLight = Color(0xFF050B18),
            cardLight = Color(0xFF0E1A32),
            bgDark = Color(0xFF050B18),
            cardDark = Color(0xFF0E1A32),
            borderLight = Color(0xFF5EA8E8),
            borderDark = Color(0xFF5EA8E8),
            particlePrimary = Color(0xFFE0F2FE),
            particleSecondary = Color(0xFF38BDF8)
        ),

        // Level 12: SULTAN NAGA EMAS 24K
        AppTemplate(
            id = "sultan_gold_24k",
            level = 12,
            name = "Sultan Naga Emas 24K",
            tierLabel = "SULTAN",
            tagline = "Naga Emas 24K berukir mewah + aura api emas keluar & naga bergerak mengitari kotak.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.IMPERIAL_GOLDEN_DRAGON,
            fontProfile = FontProfile.SULTAN_IMPERIAL,
            heroArtRes = R.drawable.img_hero_dragon_1798048891853,
            hasOuterAura = true,
            hasMovingDragon = true,
            hasOrbitingDiamonds = true,
            primaryLight = Color(0xFFF5C451),
            primaryDark = Color(0xFFF5C451),
            secondaryLight = Color(0xFFFFE599),
            secondaryDark = Color(0xFFFFE599),
            tertiaryLight = Color(0xFFFB923C),
            tertiaryDark = Color(0xFFFDBA74),
            heroStart = Color(0xFF0E0902),
            heroMid = Color(0xFF332104),
            heroEnd = Color(0xFFB8860B),
            accentGlow = Color(0xFFFFD66B),
            bgLight = Color(0xFF0B0905),
            cardLight = Color(0xFF18130B),
            bgDark = Color(0xFF0B0905),
            cardDark = Color(0xFF18130B),
            borderLight = Color(0xFFB88924),
            borderDark = Color(0xFFB88924),
            particlePrimary = Color(0xFFFFD66B),
            particleSecondary = Color(0xFFFFF3C4)
        ),

        // Level 13: LEVEL TERTINGGI — TIMBANGAN LIBRA ASTRAL (MYTHIC!)
        AppTemplate(
            id = "libra_celestial",
            level = 13,
            name = "Timbangan Libra Astral",
            tierLabel = "MYTHIC",
            tagline = "Tahta tertinggi! Timbangan Libra emas & kristal kosmik dengan aura prisma keluar, kilau beling-beling & animasi bintang.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.CELESTIAL_LIBRA_SCALES,
            fontProfile = FontProfile.LIBRA_CELESTIAL,
            heroArtRes = R.drawable.img_hero_libra_scales_1798102862892,
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            hasLibraScales = true,
            hasPrismaticBling = true,
            primaryLight = Color(0xFFF6D365),
            primaryDark = Color(0xFFF6D365),
            secondaryLight = Color(0xFFC084FC),
            secondaryDark = Color(0xFFD8B4FE),
            tertiaryLight = Color(0xFF38BDF8),
            tertiaryDark = Color(0xFF7DD3FC),
            heroStart = Color(0xFF060417),
            heroMid = Color(0xFF1D1045),
            heroEnd = Color(0xFF5B21B6),
            accentGlow = Color(0xFFE9D5FF),
            bgLight = Color(0xFF050313),
            cardLight = Color(0xFF120D2A),
            bgDark = Color(0xFF050313),
            cardDark = Color(0xFF120D2A),
            borderLight = Color(0xFFC084FC),
            borderDark = Color(0xFFC084FC),
            particlePrimary = Color(0xFFFFE599),
            particleSecondary = Color(0xFF7DD3FC)
        ),

        // Level 14: LEVEL TERTINGGI — SINGA RAJA EMAS SUPREME!
        AppTemplate(
            id = "lion_king_supreme",
            level = 14,
            name = "Singa Raja Supreme",
            tierLabel = "SUPREME",
            tagline = "Tahta paling puncak! Singa Raja bermahkota ruby-emas 24K dengan aura api surya keluar, mahkota hidup, komet kembar & beling-beling berlian.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.SUPREME_SOLAR_LION,
            fontProfile = FontProfile.LION_SUPREME,
            heroArtRes = R.drawable.img_hero_lion_supreme_1798102947185,
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            hasPrismaticBling = true,
            hasLionSupremeFx = true,
            primaryLight = Color(0xFFFFD166),
            primaryDark = Color(0xFFFFD166),
            secondaryLight = Color(0xFFFF4D6D),
            secondaryDark = Color(0xFFFF6B6B),
            tertiaryLight = Color(0xFFFFA94D),
            tertiaryDark = Color(0xFFFFBE5C),
            heroStart = Color(0xFF070301),
            heroMid = Color(0xFF2B0E05),
            heroEnd = Color(0xFF9A3412),
            accentGlow = Color(0xFFFFC857),
            bgLight = Color(0xFF060302),
            cardLight = Color(0xFF160B06),
            bgDark = Color(0xFF060302),
            cardDark = Color(0xFF160B06),
            borderLight = Color(0xFFFFB703),
            borderDark = Color(0xFFFFB703),
            particlePrimary = Color(0xFFFFD166),
            particleSecondary = Color(0xFFFF4D6D)
        ),

        // Level 15: GALAKSI NEBULA (Spiral Kosmik, Planet Orbit & Bintang Jatuh!)
        AppTemplate(
            id = "galaxy_nebula",
            level = 15,
            name = "Galaksi Nebula",
            tierLabel = "GALAKSI",
            tagline = "Pusaran galaksi sapphire-violet-emas dengan konstelasi berkilau, planet mengorbit, hujan bintang jatuh & aura kosmik 6 lapis.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.GALAXY_SPIRAL_NEBULA,
            fontProfile = FontProfile.GALAXY_COSMIC,
            heroArtRes = R.drawable.img_hero_galaxy_nebula_1798107486375,
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            hasPrismaticBling = true,
            hasGalaxyOrbitFx = true,
            primaryLight = Color(0xFF7DD3FC),
            primaryDark = Color(0xFF7DD3FC),
            secondaryLight = Color(0xFFC084FC),
            secondaryDark = Color(0xFFC084FC),
            tertiaryLight = Color(0xFFFFE599),
            tertiaryDark = Color(0xFFFFE599),
            heroStart = Color(0xFF030516),
            heroMid = Color(0xFF141145),
            heroEnd = Color(0xFF0E7490),
            accentGlow = Color(0xFFA78BFA),
            bgLight = Color(0xFF030412),
            cardLight = Color(0xFF0C0F29),
            bgDark = Color(0xFF030412),
            cardDark = Color(0xFF0C0F29),
            borderLight = Color(0xFF67E8F9),
            borderDark = Color(0xFF67E8F9),
            particlePrimary = Color(0xFF7DD3FC),
            particleSecondary = Color(0xFFFFE599)
        ),

        // Level 16: LEVEL PALING PUNCAK — ELANG EMAS MAHARAJA!
        AppTemplate(
            id = "royal_golden_eagle",
            level = 16,
            name = "Elang Emas Maharaja",
            tierLabel = "MAHARAJA",
            tagline = "Tahta paling tinggi! Elang emas 24K bersayap berlian dengan aura petir emas-safir 7 lapis, elang hidup terbang mengepak, komet kembar 4 arah & beling-beling puncak.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.ROYAL_GOLDEN_EAGLE,
            fontProfile = FontProfile.EAGLE_MAJESTIC,
            heroArtRes = R.drawable.img_hero_royal_eagle_1798107488254,
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            hasPrismaticBling = true,
            hasEagleSupremeFx = true,
            primaryLight = Color(0xFFFFD66B),
            primaryDark = Color(0xFFFFD66B),
            secondaryLight = Color(0xFF60A5FA),
            secondaryDark = Color(0xFF7DD3FC),
            tertiaryLight = Color(0xFFFFF3C4),
            tertiaryDark = Color(0xFFFFF3C4),
            heroStart = Color(0xFF040611),
            heroMid = Color(0xFF141C38),
            heroEnd = Color(0xFF9A6F18),
            accentGlow = Color(0xFFFFD66B),
            bgLight = Color(0xFF04050E),
            cardLight = Color(0xFF101324),
            bgDark = Color(0xFF04050E),
            cardDark = Color(0xFF101324),
            borderLight = Color(0xFFFFD66B),
            borderDark = Color(0xFFFFD66B),
            particlePrimary = Color(0xFFFFD66B),
            particleSecondary = Color(0xFF93C5FD)
        ),

        // Level 17: KURSI TAHTA EMAS 3D!
        AppTemplate(
            id = "royal_golden_throne",
            level = 17,
            name = "Kursi Tahta Emas",
            tierLabel = "TAHTA 3D",
            tagline = "Singgasana emas 24K berlapis beludru merah & ruby dengan efek perspektif 3D, cincin orbit kedalaman & aura 8 lapis.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.ROYAL_GOLDEN_THRONE,
            fontProfile = FontProfile.THRONE_ROYAL,
            heroArtRes = R.drawable.img_hero_royal_throne_1798110056012,
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            hasPrismaticBling = true,
            hasThrone3DFx = true,
            primaryLight = Color(0xFFFFD66B),
            primaryDark = Color(0xFFFFD66B),
            secondaryLight = Color(0xFFE11D48),
            secondaryDark = Color(0xFFFB7185),
            tertiaryLight = Color(0xFFF59E0B),
            tertiaryDark = Color(0xFFFCD34D),
            heroStart = Color(0xFF120408),
            heroMid = Color(0xFF3A0A17),
            heroEnd = Color(0xFF92550A),
            accentGlow = Color(0xFFFFD166),
            bgLight = Color(0xFF0E0306),
            cardLight = Color(0xFF1D0A10),
            bgDark = Color(0xFF0E0306),
            cardDark = Color(0xFF1D0A10),
            borderLight = Color(0xFFD97706),
            borderDark = Color(0xFFD97706),
            particlePrimary = Color(0xFFFFD166),
            particleSecondary = Color(0xFFFB7185)
        ),

        // Level 18: MAHKOTA RAJA IMPERIAL 3D!
        AppTemplate(
            id = "imperial_king_crown",
            level = 18,
            name = "Mahkota Raja Imperial",
            tierLabel = "RAJA 3D",
            tagline = "Mahkota Raja emas 24K bertabur safir, zamrud, ruby & berlian puncak dengan giroskop 3D tiga cincin & aura 9 lapis.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.IMPERIAL_KING_CROWN,
            fontProfile = FontProfile.KING_IMPERIAL,
            heroArtRes = R.drawable.img_hero_king_crown_1798110057565,
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            hasPrismaticBling = true,
            hasKingCrown3DFx = true,
            primaryLight = Color(0xFFFFD66B),
            primaryDark = Color(0xFFFFD66B),
            secondaryLight = Color(0xFF60A5FA),
            secondaryDark = Color(0xFF93C5FD),
            tertiaryLight = Color(0xFF34D399),
            tertiaryDark = Color(0xFF6EE7B7),
            heroStart = Color(0xFF030714),
            heroMid = Color(0xFF0E1D45),
            heroEnd = Color(0xFF926911),
            accentGlow = Color(0xFFFFD66B),
            bgLight = Color(0xFF030610),
            cardLight = Color(0xFF0C1329),
            bgDark = Color(0xFF030610),
            cardDark = Color(0xFF0C1329),
            borderLight = Color(0xFFFFD66B),
            borderDark = Color(0xFFFFD66B),
            particlePrimary = Color(0xFFFFD66B),
            particleSecondary = Color(0xFF60A5FA)
        ),

        // Level 19: PUNCAK TERTINGGI — MAHKOTA RATU SUPREME 3D!
        AppTemplate(
            id = "supreme_queen_crown",
            level = 19,
            name = "Mahkota Ratu Supreme",
            tierLabel = "RATU 3D",
            tagline = "Level paling megah & tertinggi! Tiara berlian merah muda, mutiara & amethyst dengan efek 3D holografik 4 cincin, aura pelangi 10 lapis & taburan berlian penuh.",
            forceDarkLuxury = true,
            effectTier = EffectTier.SULTAN_PARTICLES,
            motif = HeroMotif.SUPREME_QUEEN_CROWN,
            fontProfile = FontProfile.QUEEN_SUPREME,
            heroArtRes = R.drawable.img_hero_queen_crown_1798110057693,
            hasOuterAura = true,
            hasOrbitingDiamonds = true,
            hasPrismaticBling = true,
            hasQueenCrown3DFx = true,
            primaryLight = Color(0xFFF9A8D4),
            primaryDark = Color(0xFFFBCFE8),
            secondaryLight = Color(0xFFC4B5FD),
            secondaryDark = Color(0xFFD8B4FE),
            tertiaryLight = Color(0xFFFFE599),
            tertiaryDark = Color(0xFFFFF3C4),
            heroStart = Color(0xFF0E0414),
            heroMid = Color(0xFF33103D),
            heroEnd = Color(0xFF9D4B7A),
            accentGlow = Color(0xFFF9A8D4),
            bgLight = Color(0xFF0A030F),
            cardLight = Color(0xFF1A0D24),
            bgDark = Color(0xFF0A030F),
            cardDark = Color(0xFF1A0D24),
            borderLight = Color(0xFFF9A8D4),
            borderDark = Color(0xFFF9A8D4),
            particlePrimary = Color(0xFFF9A8D4),
            particleSecondary = Color(0xFF7DD3FC)
        )
    )

    val allIds: Set<String> = all.map { it.id }.toSet()

    fun byId(id: String): AppTemplate = all.firstOrNull { it.id == id } ?: all.first()
}
