package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.ui.components.DonutBreakdownChart
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.components.KpiTile
import com.example.ui.components.MonthlyCashflowBarChart
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.WealthHeroBanner
import com.example.ui.components.walletIcon
import com.example.ui.theme.DompetKuThemeExtras
import com.example.ui.theme.ThemeMode
import com.example.util.Formatters
import com.example.viewmodel.DompetKuUiState

@Composable
fun DashboardScreen(
    state: DompetKuUiState,
    onTogglePrivacy: () -> Unit,
    onToggleTheme: () -> Unit,
    onLoadSampleData: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onNavigateToMoney: () -> Unit,
    onNavigateToInsights: () -> Unit,
    onNavigateToWealth: () -> Unit,
    onOpenThemeStore: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val snap = state.snapshot
    val masked = state.settings.privacyMode
    val walletMap = state.wallets.associateBy { it.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${state.settings.userName}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Skor ${state.healthReport.totalScore}/100 • ${wealth.activeTemplate.name} (Lv.${wealth.activeTemplate.level})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onOpenThemeStore) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Ubah tampilan",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        imageVector = if (wealth.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Ganti tema",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Net Worth Hero Card
        item {
            WealthHeroBanner(
                netWorth = snap.netWorth,
                totalAssets = snap.totalAssets,
                totalDebts = snap.totalDebts,
                masked = masked,
                onTogglePrivacy = onTogglePrivacy
            )
        }

        // Quick Onboarding Card when user has no transactions yet
        if (state.transactions.isEmpty() && state.assets.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Baru mulai?",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Muat contoh data realistis untuk mencoba grafik, portofolio & skor AI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(onClick = onLoadSampleData) {
                            Text("Muat Contoh")
                        }
                    }
                }
            }
        }

        // KPI 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        label = "Pemasukan Bln Ini",
                        value = Formatters.rupiahCompact(snap.monthlyIncome, masked),
                        accentColor = wealth.income,
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Pengeluaran Bln Ini",
                        value = Formatters.rupiahCompact(snap.monthlyExpense, masked),
                        accentColor = wealth.expense,
                        icon = Icons.AutoMirrored.Rounded.TrendingDown,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        label = "Saving Rate",
                        value = Formatters.percent(snap.savingRate),
                        accentColor = wealth.gold,
                        icon = Icons.Rounded.Savings,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Dana Darurat",
                        value = "${String.format("%.1f", snap.emergencyMonths)} bln",
                        accentColor = wealth.info,
                        icon = Icons.Rounded.Shield,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Daily Wealth Radar Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(listOf(wealth.heroDeep, wealth.heroAccent))
                    )
                    .clickable { onNavigateToInsights() }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = Color(0xFFF0B94A),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Batas Aman Belanja Harian",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "${Formatters.rupiah(snap.dailySafeBudget, masked)} / hari",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.healthReport.topAction,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Lihat analisa",
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Wallets Carousel
        item {
            Column {
                SectionHeader(
                    title = "Ringkasan Kantong",
                    subtitle = "${state.wallets.size} akun aktif",
                    trailing = {
                        TextButton(onClick = onNavigateToMoney) {
                            Text("Kelola")
                        }
                    }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.wallets, key = { it.id }) { wallet ->
                        WalletMiniChipCard(wallet, masked, onClick = onNavigateToMoney)
                    }
                }
            }
        }

        // Investment Quick Summary (if any)
        if (snap.totalInvestments > 0L) {
            item {
                SectionCard(
                    modifier = Modifier.clickable { onNavigateToWealth() }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(wealth.gold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoGraph, contentDescription = null, tint = wealth.gold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Portofolio Investasi", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = Formatters.rupiah(snap.totalInvestments, masked),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val profit = snap.investmentProfit
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = (if (profit >= 0) wealth.income else wealth.expense).copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = (if (profit >= 0) "+" else "") + Formatters.percent(snap.investmentReturnPct),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (profit >= 0) wealth.income else wealth.expense,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Donut Expense Chart
        item {
            SectionCard {
                SectionHeader(
                    title = "Pengeluaran per Kategori",
                    subtitle = Formatters.monthLabel(Formatters.monthKey())
                )
                if (snap.categoryExpensesThisMonth.isEmpty()) {
                    EmptyPlaceholder(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "Belum ada pengeluaran bulan ini",
                        tip = "Tekan tombol + untuk mulai mencatat transaksi pertama."
                    )
                } else {
                    DonutBreakdownChart(
                        data = snap.categoryExpensesThisMonth,
                        centerLabel = "Total",
                        masked = masked
                    )
                }
            }
        }

        // 6-Month Cashflow Chart
        item {
            SectionCard {
                SectionHeader(
                    title = "Arus Kas 6 Bulan",
                    subtitle = "Pemasukan vs Pengeluaran (tanpa transfer)"
                )
                MonthlyCashflowBarChart(
                    history = snap.sixMonthHistory,
                    masked = masked
                )
            }
        }

        // Recent Transactions
        item {
            SectionCard {
                SectionHeader(
                    title = "Transaksi Terbaru",
                    trailing = {
                        TextButton(onClick = onNavigateToMoney) {
                            Text("Semua")
                        }
                    }
                )
                val recent = state.transactions.take(5)
                if (recent.isEmpty()) {
                    EmptyPlaceholder(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "Belum ada transaksi",
                        tip = "Semua pemasukan, pengeluaran, dan transfer akan tampil di sini."
                    )
                } else {
                    recent.forEachIndexed { idx, tx ->
                        TransactionRowItem(
                            tx = tx,
                            walletMap = walletMap,
                            masked = masked,
                            onClick = { onEditTransaction(tx) }
                        )
                        if (idx != recent.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun WalletMiniChipCard(
    wallet: WalletEntity,
    masked: Boolean,
    onClick: () -> Unit
) {
    val bgColor = Color(wallet.colorHex.toInt())
    Box(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(bgColor, bgColor.copy(alpha = 0.82f))
                )
            )
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Column {
            Icon(
                imageVector = walletIcon(wallet.type),
                contentDescription = wallet.name,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = wallet.name,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = Formatters.rupiahCompact(wallet.balance, masked),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
