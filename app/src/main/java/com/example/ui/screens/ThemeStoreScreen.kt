package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.ByWahyuBadge
import com.example.ui.components.CardEngravingOverlay
import com.example.ui.components.LuxuryOuterAuraAndCreatures
import com.example.ui.components.MenuFontRole
import com.example.ui.components.StyledMenuTitle
import com.example.ui.components.ThemeAmbientBackground
import com.example.ui.components.rememberHeroShimmerBrush
import com.example.ui.components.rememberLevelTextShimmerBrush
import com.example.ui.theme.AppTemplate
import com.example.ui.theme.AppTemplates
import com.example.ui.theme.HeroMotif

@Composable
fun ThemeStoreScreen(
    activeTemplateId: String,
    onBack: () -> Unit,
    onSelectTemplate: (AppTemplate) -> Unit
) {
    val activeTemplate = AppTemplates.byId(activeTemplateId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("theme_store_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                StyledMenuTitle(
                    text = "Ubah Tampilan",
                    menuRole = MenuFontRole.THEME_STORE,
                    fontSizeSp = 21f
                )
                Text(
                    text = "${AppTemplates.all.size} level tema • Semua terbuka gratis",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Lv.${activeTemplate.level}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Free unlock & creator guarantee banner
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Semua ${AppTemplates.all.size} level terbuka otomatis tanpa iklan!",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Dinilai dari detail gambar mewah, aura lembut & animasi elegan — mulai Standar Emerald hingga Naga, Singa, Mahkota, Imlek, Tahun Baru & Natal. Data pribadi & usaha aman saat update APK.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Show all 22 progressive luxury templates
            items(AppTemplates.all, key = { it.id }) { tpl ->
                val isActive = tpl.id == activeTemplateId
                TemplateLevelCard(
                    template = tpl,
                    isActive = isActive,
                    onSelect = { onSelectTemplate(tpl) }
                )
            }

            // Creator credit footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ByWahyuBadge()
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "DompetKu v4.0 • 22-Level Luxury Edition • by.wahyu",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateLevelCard(
    template: AppTemplate,
    isActive: Boolean,
    onSelect: () -> Unit
) {
    val shimmerBorder = if (template.level >= 9 || isActive) {
        rememberHeroShimmerBrush(template)
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.colorScheme.outlineVariant
            )
        )
    }

    val hasOuterFx = template.hasOuterAura || template.hasMovingDragon || template.hasMovingButterfly ||
        template.hasOrbitingDiamonds || template.hasLibraScales || template.hasLionSupremeFx ||
        template.hasGalaxyOrbitFx || template.hasEagleSupremeFx ||
        template.hasThrone3DFx || template.hasKingCrown3DFx || template.hasQueenCrown3DFx ||
        template.hasImlekFx || template.hasNewYearFx || template.hasNatalFx
    val previewInsetDp = when {
        template.level >= 15 -> 9.dp
        template.hasLibraScales || template.hasLionSupremeFx -> 8.dp
        hasOuterFx -> 6.dp
        else -> 0.dp
    }
    val previewCornerDp = 16.dp
    val titleShimmer = rememberLevelTextShimmerBrush(template, Color.White)

    val effectLabel = when (template.motif) {
        HeroMotif.STANDARD_EMERALD -> "Klasik Zamrud + Kilau Halus"
        HeroMotif.WAVE_FILIGREE -> "Ukiran Ombak Perbankan"
        HeroMotif.MANDALA_ARCH -> "Ukiran Mandala Emas"
        HeroMotif.BOTANICAL_FILIGREE -> "Ukiran Sulur Botani"
        HeroMotif.WATCH_GUILLOCHE -> "Ukiran Jam Swiss + Aurora"
        HeroMotif.AURORA_RIBBON -> "Pita Aurora + Bintang Halus"
        HeroMotif.ROSE_BUTTERFLY -> "Art Kupu-Kupu + Terbang Lembut"
        HeroMotif.PRISM_DIAMOND -> "Berlian Neon + Aura Keluar"
        HeroMotif.PLATINUM_DIAMOND -> "Berlian Platinum + Kilau Logam"
        HeroMotif.ROYAL_EMERALD_BUTTERFLY -> "Zamrud + 2 Kupu-Kupu Emas"
        HeroMotif.CRYSTAL_DRAGON_DIAMOND -> "Berlian + Naga Kristal"
        HeroMotif.IMPERIAL_GOLDEN_DRAGON -> "Naga Emas 24K + Aura Hangat"
        HeroMotif.CELESTIAL_LIBRA_SCALES -> "Timbangan Libra + Aura Prisma"
        HeroMotif.SUPREME_SOLAR_LION -> "Singa Raja + Mahkota Surya"
        HeroMotif.GALAXY_SPIRAL_NEBULA -> "Nebula Elegan + Planet Orbit"
        HeroMotif.ROYAL_GOLDEN_EAGLE -> "Elang Emas 24K + Aura Sutra"
        HeroMotif.ROYAL_GOLDEN_THRONE -> "Kursi Tahta + Aura Ruby"
        HeroMotif.IMPERIAL_KING_CROWN -> "Mahkota Raja + Aura Safir"
        HeroMotif.SUPREME_QUEEN_CROWN -> "Mahkota Ratu + Aura Mutiara"
        HeroMotif.IMLEK_ROYAL_LANTERN -> "Lampion Emas + Mei Hua Istana"
        HeroMotif.NEW_YEAR_GALA -> "Kembang Api Sampanye + Emas"
        HeroMotif.NATAL_ROYAL_EVE -> "Bintang Betlehem + Salju Lembut"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = if (isActive || template.level >= 11) 2.dp else 1.dp,
                brush = shimmerBorder,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable { onSelect() }
            .padding(12.dp)
    ) {
        // Unclipped outer container so radiating aura and moving dragon/butterflies/diamonds/Libra/Lion Crown travel around the preview card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    when {
                        template.level >= 17 -> 132.dp
                        template.hasEagleSupremeFx || template.hasGalaxyOrbitFx || template.hasLionSupremeFx -> 126.dp
                        template.hasLibraScales -> 120.dp
                        hasOuterFx -> 112.dp
                        else -> 102.dp
                    }
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(previewInsetDp)
                    .clip(RoundedCornerShape(previewCornerDp))
                    .border(
                        width = if (template.level >= 13) 1.6.dp else if (template.level >= 11) 1.3.dp else 0.8.dp,
                        brush = if (template.level >= 7) rememberHeroShimmerBrush(template) else Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                        ),
                        shape = RoundedCornerShape(previewCornerDp)
                    )
                    .background(
                        Brush.linearGradient(
                            listOf(template.heroStart, template.heroMid, template.heroEnd)
                        )
                    )
            ) {
                template.heroArtRes?.let { artRes ->
                    Image(
                        painter = painterResource(id = artRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    template.artTint?.let { tintColor ->
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(tintColor)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        template.heroStart.copy(alpha = 0.88f),
                                        template.heroStart.copy(alpha = 0.48f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                CardEngravingOverlay(
                    template = template,
                    modifier = Modifier.matchParentSize()
                )

                ThemeAmbientBackground(
                    template = template,
                    modifier = Modifier.matchParentSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.Black.copy(alpha = 0.50f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (template.level >= 10) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = template.accentGlow,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = "LVL ${template.level} • ${template.tierLabel.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = template.fontProfile.bodyFamily
                                    ),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (isActive) Color(0xFF10B981) else Color.White.copy(alpha = 0.24f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isActive) "AKTIF" else "GRATIS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val titleStyle = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = template.fontProfile.displayFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = template.name,
                                style = if (titleShimmer != null) titleStyle.copy(brush = titleShimmer) else titleStyle.copy(color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = effectLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(template.primaryDark, template.secondaryDark, template.accentGlow).forEach { swatch ->
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            if (hasOuterFx) {
                LuxuryOuterAuraAndCreatures(
                    template = template,
                    insetDp = previewInsetDp,
                    cornerRadiusDp = previewCornerDp,
                    isMiniPreview = true,
                    modifier = Modifier.matchParentSize()
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = template.tagline,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FontDownload,
                        contentDescription = null,
                        tint = template.accentGlow,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = template.fontProfile.displayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = template.fontProfile.displayFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            if (isActive) {
                FilledTonalButton(
                    onClick = {},
                    enabled = false
                ) {
                    Text("Terpasang")
                }
            } else {
                val btnColor = when {
                    template.hasNatalFx -> Color(0xFF047857)
                    template.hasNewYearFx -> Color(0xFFB45309)
                    template.hasImlekFx -> Color(0xFF9F1239)
                    template.hasQueenCrown3DFx -> Color(0xFFBE185D)
                    template.hasKingCrown3DFx -> Color(0xFF1D4ED8)
                    template.hasThrone3DFx -> Color(0xFF9F1239)
                    template.hasEagleSupremeFx -> Color(0xFFB7791F)
                    template.hasGalaxyOrbitFx -> Color(0xFF4338CA)
                    template.hasLionSupremeFx -> Color(0xFFB45309)
                    template.hasLibraScales -> Color(0xFF6D28D9)
                    template.level == 12 -> Color(0xFFD4921E)
                    else -> MaterialTheme.colorScheme.primary
                }
                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("apply_theme_${template.id}")
                ) {
                    Text("Pasang")
                }
            }
        }
    }
}
