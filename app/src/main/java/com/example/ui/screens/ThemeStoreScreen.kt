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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.RewardedAdStatus
import com.example.ui.components.CardEngravingOverlay
import com.example.ui.components.LuxuryOuterAuraAndCreatures
import com.example.ui.components.ThemeAmbientBackground
import com.example.ui.components.rememberHeroShimmerBrush
import com.example.ui.theme.AppTemplate
import com.example.ui.theme.AppTemplates
import com.example.ui.theme.DompetKuThemeExtras
import com.example.ui.theme.HeroMotif

@Composable
fun ThemeStoreScreen(
    activeTemplateId: String,
    unlockedIds: Set<String>,
    adProgress: Map<String, Int>,
    adStatus: RewardedAdStatus,
    onBack: () -> Unit,
    onSelectTemplate: (AppTemplate) -> Unit,
    onWatchAdForTemplate: (AppTemplate) -> Unit,
    onReloadAd: () -> Unit
) {
    val activeTemplate = AppTemplates.byId(activeTemplateId)
    val wealth = DompetKuThemeExtras.wealth
    val unlockedCount = unlockedIds.size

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
                Text(
                    text = "Ubah Tampilan",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "12 level tema • $unlockedCount/12 sudah terbuka",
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
            // Permanent unlock guarantee banner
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
                        Text(
                            text = "Tampilan yang sudah terbuka disimpan permanen. Saat Anda Reset Semua Data keuangan, semua tema & progres iklan tidak ikut hilang.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // AdMob Rewarded Ad status bar
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, wealth.subtleBorder, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (adStatus) {
                            is RewardedAdStatus.Loading -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Menyiapkan iklan Rewarded...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            is RewardedAdStatus.Ready -> {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(wealth.income)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Iklan siap ditonton (Mode Test AdMob aktif)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            is RewardedAdStatus.Error -> {
                                Text(
                                    text = adStatus.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = wealth.warning,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onReloadAd) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Muat ulang iklan",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            is RewardedAdStatus.Idle -> {
                                Text(
                                    text = "Ketuk Muat untuk menyiapkan iklan Rewarded.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onReloadAd) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Muat iklan")
                                }
                            }
                        }
                    }
                }
            }

            // All 12 Progressive Templates
            items(AppTemplates.all, key = { it.id }) { tpl ->
                val isUnlocked = tpl.id in unlockedIds
                val isActive = tpl.id == activeTemplateId
                val watched = (adProgress[tpl.id] ?: 0).coerceAtMost(tpl.requiredAds)

                TemplateLevelCard(
                    template = tpl,
                    isUnlocked = isUnlocked,
                    isActive = isActive,
                    watchedAds = watched,
                    adReady = adStatus is RewardedAdStatus.Ready,
                    onSelect = { onSelectTemplate(tpl) },
                    onWatchAd = { onWatchAdForTemplate(tpl) }
                )
            }
        }
    }
}

@Composable
private fun TemplateLevelCard(
    template: AppTemplate,
    isUnlocked: Boolean,
    isActive: Boolean,
    watchedAds: Int,
    adReady: Boolean,
    onSelect: () -> Unit,
    onWatchAd: () -> Unit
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

    val hasOuterFx = template.hasOuterAura || template.hasMovingDragon || template.hasMovingButterfly || template.hasOrbitingDiamonds
    val previewInsetDp = if (hasOuterFx) 6.dp else 0.dp
    val previewCornerDp = 16.dp

    val effectLabel = when (template.motif) {
        HeroMotif.STANDARD_EMERALD -> "Klasik Zamrud + Kilau Halus"
        HeroMotif.WAVE_FILIGREE -> "Ukiran Ombak Perbankan"
        HeroMotif.MANDALA_ARCH -> "Ukiran Mandala Emas + Kilau Sudut"
        HeroMotif.BOTANICAL_FILIGREE -> "Ukiran Sulur Botani + Cahaya Lembut"
        HeroMotif.WATCH_GUILLOCHE -> "Ukiran Jam Swiss + Aurora"
        HeroMotif.AURORA_RIBBON -> "Pita Aurora + Bintang Bling"
        HeroMotif.ROSE_BUTTERFLY -> "Art Kupu-Kupu + Animasi Terbang"
        HeroMotif.PRISM_DIAMOND -> "Art Berlian Neon + Aura Keluar"
        HeroMotif.PLATINUM_DIAMOND -> "Art Berlian Platinum + Kilau Logam"
        HeroMotif.ROYAL_EMERALD_BUTTERFLY -> "Zamrud Istana + 2 Kupu-Kupu & Aura"
        HeroMotif.CRYSTAL_DRAGON_DIAMOND -> "Art Berlian + Naga Kristal & Aura"
        HeroMotif.IMPERIAL_GOLDEN_DRAGON -> "Naga Emas 24K + Aura Api & Keliling"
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
            .clickable { if (isUnlocked) onSelect() else onWatchAd() }
            .padding(12.dp)
    ) {
        // Unclipped outer container so radiating aura and moving dragon/butterflies/diamonds travel around the preview card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (hasOuterFx) 114.dp else 102.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(previewInsetDp)
                    .clip(RoundedCornerShape(previewCornerDp))
                    .border(
                        width = if (template.level >= 11) 1.5.dp else 0.8.dp,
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
                                        template.heroStart.copy(alpha = 0.50f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                // Engraved filigree / royal corner brackets
                CardEngravingOverlay(
                    template = template,
                    modifier = Modifier.matchParentSize()
                )

                // Live offline ambient effect preview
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
                            color = Color.Black.copy(alpha = 0.45f)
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
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Active / Unlocked / Locked status chip
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = when {
                                isActive -> Color(0xFF10B981)
                                isUnlocked -> Color.White.copy(alpha = 0.25f)
                                else -> Color.Black.copy(alpha = 0.55f)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        isActive -> Icons.Rounded.CheckCircle
                                        isUnlocked -> Icons.Rounded.AutoAwesome
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = when {
                                        isActive -> "AKTIF"
                                        isUnlocked -> "TERBUKA"
                                        else -> "$watchedAds/${template.requiredAds} IKLAN"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Mini swatch dots + template title & live effect label
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = template.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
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

        if (!isUnlocked) {
            val frac = if (template.requiredAds > 0) watchedAds.toFloat() / template.requiredAds else 1f
            LinearProgressIndicator(
                progress = { frac.coerceIn(0f, 1f) },
                color = template.accentGlow,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
            )
            Spacer(Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    template.requiredAds == 0 -> "Gratis bawaan"
                    isUnlocked -> "Tersimpan permanen"
                    else -> "Tonton ${template.requiredAds - watchedAds} iklan lagi untuk membuka"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            when {
                isActive -> {
                    FilledTonalButton(
                        onClick = {},
                        enabled = false
                    ) {
                        Text("Terpasang")
                    }
                }
                isUnlocked -> {
                    Button(
                        onClick = onSelect,
                        modifier = Modifier.testTag("apply_theme_${template.id}")
                    ) {
                        Text("Pasang")
                    }
                }
                else -> {
                    Button(
                        onClick = onWatchAd,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (template.level == 12) Color(0xFFD4921E) else MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("unlock_theme_${template.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (adReady) "Tonton Iklan" else "Buka (Iklan)")
                    }
                }
            }
        }
    }
}
