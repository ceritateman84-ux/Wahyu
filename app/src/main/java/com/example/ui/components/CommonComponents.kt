package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.ui.theme.DompetKuThemeExtras
import com.example.util.Formatters

fun categoryIcon(category: String): ImageVector = when (category) {
    "Gaji" -> Icons.Rounded.Work
    "Bonus" -> Icons.Rounded.Bolt
    "Side Hustle" -> Icons.AutoMirrored.Rounded.TrendingUp
    "Dividen", "Investasi" -> Icons.AutoMirrored.Rounded.TrendingUp
    "Hadiah" -> Icons.Rounded.CardGiftcard
    "Makanan" -> Icons.Rounded.Restaurant
    "Transportasi" -> Icons.Rounded.DirectionsCar
    "Kos / Rumah" -> Icons.Rounded.Home
    "Tagihan" -> Icons.Rounded.ReceiptLong
    "Belanja" -> Icons.Rounded.ShoppingBag
    "Kopi / Nongkrong" -> Icons.Rounded.LocalCafe
    "Hiburan" -> Icons.Rounded.Movie
    "Kesehatan" -> Icons.Rounded.MedicalServices
    "Pendidikan" -> Icons.Rounded.School
    "Keluarga" -> Icons.Rounded.FamilyRestroom
    "Travel" -> Icons.Rounded.Flight
    "Tabungan" -> Icons.Rounded.Savings
    "Transfer" -> Icons.Rounded.SwapHoriz
    else -> Icons.Rounded.Payments
}

fun walletIcon(type: String): ImageVector = when (type) {
    WalletType.CASH -> Icons.Rounded.Payments
    WalletType.BANK -> Icons.Rounded.AccountBalance
    WalletType.EWALLET -> Icons.Rounded.Smartphone
    WalletType.INVESTMENT -> Icons.AutoMirrored.Rounded.TrendingUp
    WalletType.CREDIT -> Icons.Rounded.CreditCard
    else -> Icons.Rounded.AccountBalanceWallet
}

@Composable
fun WealthHeroBanner(
    netWorth: Long,
    totalAssets: Long,
    totalDebts: Long,
    masked: Boolean,
    onTogglePrivacy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wealth = DompetKuThemeExtras.wealth
    val tpl = wealth.activeTemplate
    val shimmerBrush = rememberHeroShimmerBrush(tpl)
    val hasOuterFx = tpl.hasOuterAura || tpl.hasMovingDragon || tpl.hasMovingButterfly ||
        tpl.hasOrbitingDiamonds || tpl.hasLibraScales || tpl.hasLionSupremeFx ||
        tpl.hasGalaxyOrbitFx || tpl.hasEagleSupremeFx ||
        tpl.hasThrone3DFx || tpl.hasKingCrown3DFx || tpl.hasQueenCrown3DFx
    val insetDp = when {
        tpl.hasQueenCrown3DFx -> 14.dp
        tpl.hasKingCrown3DFx -> 13.dp
        tpl.hasThrone3DFx -> 12.dp
        tpl.hasEagleSupremeFx -> 12.dp
        tpl.hasGalaxyOrbitFx || tpl.hasLionSupremeFx -> 11.dp
        tpl.hasLibraScales -> 10.dp
        hasOuterFx -> 8.dp
        else -> 0.dp
    }
    val cornerRadiusDp = if (hasOuterFx) 22.dp else 24.dp
    val borderWidth = when {
        tpl.level >= 18 -> 2.8.dp
        tpl.level >= 17 -> 2.6.dp
        tpl.level >= 15 -> 2.4.dp
        tpl.level >= 13 -> 2.2.dp
        tpl.level >= 11 -> 2.dp
        tpl.level >= 7 -> 1.5.dp
        else -> 1.dp
    }
    val balanceShimmer = rememberLevelTextShimmerBrush(tpl, Color.White)

    // True 3D perspective breathing tilt for Level 15–19 (stronger depth each level!)
    val depth = tpl.depthIntensity
    val tiltInfinite = if (depth > 0f) rememberInfiniteTransition(label = "hero_3d_${tpl.id}") else null
    val tiltPhase = tiltInfinite?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (tpl.level >= 18) 5400 else 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tilt_phase"
    )?.value ?: 0f
    val rotX = if (depth > 0f) kotlin.math.sin(tiltPhase * 2f * kotlin.math.PI.toFloat()) * (3.2f * depth) else 0f
    val rotY = if (depth > 0f) kotlin.math.cos(tiltPhase * 2f * kotlin.math.PI.toFloat()) * (4.6f * depth) else 0f

    // Outer Box MUST remain unclipped so the aura and animated dragon/butterflies/diamonds/crowns travel outside the card border.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (depth > 0f) {
                    rotationX = rotX
                    rotationY = rotY
                    cameraDistance = 12f * density
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(insetDp)
                .clip(RoundedCornerShape(cornerRadiusDp))
                .border(
                    width = borderWidth,
                    brush = shimmerBrush,
                    shape = RoundedCornerShape(cornerRadiusDp)
                )
        ) {
            // 1. Base gradient layer
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            listOf(tpl.heroStart, tpl.heroMid, tpl.heroEnd)
                        )
                    )
            )

            // 2. Luxury artwork layer with progressive 1D -> 2D -> 3D living motion!
            tpl.heroArtRes?.let { artRes ->
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .livingArtworkMotion(template = tpl, isMiniPreview = false)
                )
                tpl.artTint?.let { tintColor ->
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
                                    tpl.heroStart.copy(alpha = if (tpl.level == 1) 0.85f else 0.88f),
                                    tpl.heroStart.copy(alpha = if (tpl.level == 1) 0.55f else 0.48f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // 3. Engraved filigree / zodiac ring / royal sunburst halo
            CardEngravingOverlay(
                template = tpl,
                modifier = Modifier.matchParentSize()
            )

            // 4. Offline ambient light/particle animations scaling with level
            ThemeAmbientBackground(
                template = tpl,
                modifier = Modifier.matchParentSize()
            )

            // 5. Foreground balance & KPI content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = if (tpl.hasLibraScales || tpl.hasLionSupremeFx) 22.dp else 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(tpl.accentGlow)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "KEKAYAAN BERSIH • LVL ${tpl.level} (${tpl.animationDimension.badge})",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE8F1EE).copy(alpha = 0.94f)
                        )
                    }
                    IconButton(onClick = onTogglePrivacy) {
                        Icon(
                            imageVector = if (masked) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (masked) "Tampilkan saldo" else "Sembunyikan saldo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                val balanceStyle = MaterialTheme.typography.displayMedium
                Text(
                    text = Formatters.rupiah(netWorth, masked),
                    style = if (balanceShimmer != null) balanceStyle.copy(brush = balanceShimmer) else balanceStyle.copy(color = Color.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeroMiniStat("Total Aset", Formatters.rupiahCompact(totalAssets, masked), Modifier.weight(1f))
                    HeroMiniStat("Total Utang", Formatters.rupiahCompact(totalDebts, masked), Modifier.weight(1f))
                }
            }
        }

        // 6. Unclipped outer radiating aura + moving dragon, butterflies, diamonds, Libra crest & Supreme Lion Crown
        if (hasOuterFx) {
            LuxuryOuterAuraAndCreatures(
                template = tpl,
                insetDp = insetDp,
                cornerRadiusDp = cornerRadiusDp,
                isMiniPreview = false,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

@Composable
private fun HeroMiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.28f))
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.84f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, wealth.subtleBorder.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            val tpl = DompetKuThemeExtras.wealth.activeTemplate
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = tpl.fontProfile.headlineFamily
                ),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun KpiTile(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val wealth = DompetKuThemeExtras.wealth
    Surface(
        modifier = modifier.border(1.dp, wealth.subtleBorder.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SegmentedPillBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { idx, label ->
                val active = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { onSelect(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionRowItem(
    tx: TransactionEntity,
    walletMap: Map<Long, WalletEntity>,
    masked: Boolean,
    onClick: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val isIncome = tx.type == TransactionType.INCOME
    val isTransfer = tx.type == TransactionType.TRANSFER
    val tint = when {
        isTransfer -> wealth.info
        isIncome -> wealth.income
        else -> wealth.expense
    }
    val fromWallet = walletMap[tx.walletId]?.name ?: "Kantong"
    val toWallet = tx.toWalletId?.let { walletMap[it]?.name }
    val subtitle = if (isTransfer && toWallet != null) {
        "$fromWallet → $toWallet • ${Formatters.dateShort(tx.dateEpochMillis)}"
    } else {
        "$fromWallet • ${Formatters.dateShort(tx.dateEpochMillis)}"
    }
    val title = tx.note.ifBlank { if (isTransfer) "Transfer Antar Kantong" else tx.category }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = categoryIcon(if (isTransfer) "Transfer" else tx.category),
                contentDescription = tx.category,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = when {
                isTransfer -> Formatters.rupiah(tx.amount, masked)
                isIncome -> Formatters.rupiahSigned(tx.amount, true, masked)
                else -> Formatters.rupiahSigned(tx.amount, false, masked)
            },
            style = MaterialTheme.typography.titleSmall,
            color = tint,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun EmptyPlaceholder(
    icon: ImageVector,
    title: String,
    tip: String,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = tip,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(Modifier.height(12.dp))
            action()
        }
    }
}
