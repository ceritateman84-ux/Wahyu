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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Lock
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
import com.example.util.DetectedCalendarEvent

@Composable
fun ThemeStoreScreen(
    activeTemplateId: String,
    todayEvent: DetectedCalendarEvent? = null,
    onBack: () -> Unit,
    onSelectTemplate: (AppTemplate) -> Unit
) {
    val activeTemplate = AppTemplates.byId(activeTemplateId)
    val regularCount = AppTemplates.all.count { !it.isExclusiveCalendarEvent }
    val eventCount = AppTemplates.all.count { it.isExclusiveCalendarEvent }
    val liveEventTemplate = todayEvent?.let { evt ->
        AppTemplates.all.firstOrNull { it.id == evt.templateId }
    }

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
                    text = "$regularCount tema gratis • $eventCount edisi acara eksklusif",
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
                                text = "$regularCount Tema Reguler Gratis • $eventCount Tema Acara Eksklusif",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tema acara kalender (Imlek, Tahun Baru, Natal, Valentine, Nyepi, Idul Fitri & Idul Adha) didesain super eksklusif — terbuka otomatis 1 hari saat peringatan & terkunci kembali setelah acara berakhir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Highlight today's live exclusive calendar event at the very top!
            if (liveEventTemplate != null && todayEvent != null) {
                item(key = "live_event_spotlight") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = liveEventTemplate.accentGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "ACARA HARI INI • TERBUKA EKSKLUSIF 1 HARI",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = liveEventTemplate.accentGlow
                            )
                        }
                        TemplateLevelCard(
                            template = liveEventTemplate,
                            isActive = liveEventTemplate.id == activeTemplateId,
                            isLocked = false,
                            isLiveToday = true,
                            onSelect = { onSelectTemplate(liveEventTemplate) }
                        )
                    }
                }
            }

            // Regular permanently-free themes
            item(key = "header_regular") {
                Text(
                    text = "KOLEKSI REGULER ($regularCount TEMA GRATIS)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(AppTemplates.all.filter { !it.isExclusiveCalendarEvent }, key = { it.id }) { tpl ->
                TemplateLevelCard(
                    template = tpl,
                    isActive = tpl.id == activeTemplateId,
                    isLocked = false,
                    isLiveToday = false,
                    onSelect = { onSelectTemplate(tpl) }
                )
            }

            // Exclusive time-limited calendar event themes
            item(key = "header_exclusive_events") {
                Text(
                    text = "EDISI EKSKLUSIF ACARA KALENDER ($eventCount TEMA)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
            items(AppTemplates.all.filter { it.isExclusiveCalendarEvent }, key = { "evt_${it.id}" }) { tpl ->
                val isLive = todayEvent?.templateId == tpl.id
                TemplateLevelCard(
                    template = tpl,
                    isActive = tpl.id == activeTemplateId,
                    isLocked = !isLive,
                    isLiveToday = isLive,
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
                        text = "DompetKu v9.0 • Exclusive Calendar Edition • by.wahyu",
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
    isLocked: Boolean = false,
    isLiveToday: Boolean = false,
    onSelect: () -> Unit
) {
    val shimmerBorder = if (!isLocked && (template.level >= 9 || isActive || isLiveToday)) {
        rememberHeroShimmerBrush(template)
    } else if (isLocked) {
        Brush.linearGradient(
            listOf(
                template.accentGlow.copy(alpha = 0.45f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.colorScheme.outlineVariant
            )
        )
    }

    val hasOuterFx = !isLocked && (template.hasOuterAura || template.hasMovingDragon || template.hasMovingButterfly ||
        template.hasOrbitingDiamonds || template.hasLibraScales || template.hasLionSupremeFx ||
        template.hasGalaxyOrbitFx || template.hasEagleSupremeFx ||
        template.hasThrone3DFx || template.hasKingCrown3DFx || template.hasQueenCrown3DFx ||
        template.hasImlekFx || template.hasNewYearFx || template.hasNatalFx ||
        template.hasValentineFx || template.hasNyepiFx || template.hasIdulFitriFx ||
        template.hasIdulAdhaFx || template.hasLadyJusticeFx || template.hasConstellationFx)
    val previewInsetDp = when {
        isLocked -> 0.dp
        template.level >= 28 || isLiveToday -> 16.dp
        template.level >= 27 -> 14.dp
        template.level >= 25 -> 12.dp
        template.level >= 23 -> 11.dp
        template.level >= 20 -> 10.dp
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
        HeroMotif.IMLEK_ROYAL_LANTERN -> "Eksklusif Imlek • Aura Istana 10 Lapis"
        HeroMotif.NEW_YEAR_GALA -> "Eksklusif Tahun Baru • Aura Gala 10 Lapis"
        HeroMotif.NATAL_ROYAL_EVE -> "Eksklusif Natal • Aura Katedral 10 Lapis"
        HeroMotif.VALENTINE_ROYAL_HEART -> "Eksklusif Valentine • Aura Velvet 10 Lapis"
        HeroMotif.NYEPI_SACRED_SILENCE -> "Eksklusif Nyepi • Aura Sakral 10 Lapis"
        HeroMotif.IDUL_FITRI_ROYAL -> "Eksklusif Idul Fitri • Aura Istana 10 Lapis"
        HeroMotif.IDUL_ADHA_SUPREME -> "Eksklusif Idul Adha • Aura Agung 10 Lapis"
        HeroMotif.LADY_JUSTICE_SOVEREIGN -> "Dewi Keadilan + Timbangan Bergerak • Aura 9 Lapis"
        HeroMotif.CELESTIAL_CONSTELLATION -> "Rasi Bintang + Astrolabe • Aura 10 Lapis"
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
                        template.level >= 28 -> 160.dp
                        template.level >= 27 -> 152.dp
                        template.level >= 25 -> 144.dp
                        template.level >= 23 -> 138.dp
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
                                    0.0f to template.heroStart.copy(alpha = 0.95f),
                                    0.45f to template.heroStart.copy(alpha = 0.86f),
                                    0.62f to template.heroStart.copy(alpha = 0.28f),
                                    1.0f to Color.Transparent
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

                // Frosted dark obsidian lock veil over inactive calendar event previews so art stays gorgeous yet clearly exclusive
                if (isLocked) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.42f))
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .border(1.dp, template.accentGlow.copy(alpha = 0.85f), RoundedCornerShape(99.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Terkunci",
                                tint = template.accentGlow,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "TERKUNCI • EKSKLUSIF",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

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
                            color = when {
                                isActive -> Color(0xFF10B981)
                                isLiveToday -> Color(0xFFD97706)
                                isLocked -> Color.Black.copy(alpha = 0.68f)
                                else -> Color.White.copy(alpha = 0.24f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        isActive -> Icons.Rounded.CheckCircle
                                        isLocked -> Icons.Rounded.Lock
                                        else -> Icons.Rounded.AutoAwesome
                                    },
                                    contentDescription = null,
                                    tint = if (isLocked) template.accentGlow else Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = when {
                                        isActive -> "AKTIF"
                                        isLiveToday -> "LIVE 1 HARI"
                                        isLocked -> "ACARA"
                                        else -> "GRATIS"
                                    },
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

        template.calendarEventLabel?.let { eventLabel ->
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = template.accentGlow.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = template.accentGlow,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Kalender: $eventLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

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
            } else if (isLocked) {
                FilledTonalButton(
                    onClick = onSelect,
                    modifier = Modifier.testTag("locked_theme_${template.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = template.accentGlow,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Terkunci")
                }
            } else {
                val btnColor = when {
                    isLiveToday -> Color(0xFFD97706)
                    template.hasConstellationFx -> Color(0xFF0284C7)
                    template.hasLadyJusticeFx -> Color(0xFF9F1239)
                    template.hasIdulAdhaFx -> Color(0xFFB45309)
                    template.hasIdulFitriFx -> Color(0xFF047857)
                    template.hasNyepiFx -> Color(0xFF4338CA)
                    template.hasValentineFx -> Color(0xFFBE185D)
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
                    Text(if (isLiveToday) "Pakai 1 Hari" else "Pasang")
                }
            }
        }
    }
}
