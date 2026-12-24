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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.ui.components.DonutBreakdownChart
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.components.KpiTile
import com.example.ui.components.MenuFontRole
import com.example.ui.components.MonthlyCashflowBarChart
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StyledMenuHeaderRow
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.WealthHeroBanner
import com.example.ui.components.walletIcon
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.NotificationsActive
import com.example.ui.theme.AppTemplates
import com.example.ui.theme.DompetKuThemeExtras
import com.example.ui.theme.ThemeMode
import com.example.util.CalendarNotificationHelper
import com.example.util.DetectedCalendarEvent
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
    onOpenThemeStore: () -> Unit,
    onAddTransaction: () -> Unit = {},
    onTransfer: () -> Unit = {},
    onOpenBusiness: () -> Unit = {},
    todayEvent: DetectedCalendarEvent? = null,
    onApplyEventTheme: (String) -> Unit = {},
    onRestorePreEventTheme: () -> Unit = {},
    onDismissPostEventNotice: () -> Unit = {}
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
        // Greeting Header with per-level/menu font effect & by.wahyu creator badge
        item {
            StyledMenuHeaderRow(
                title = "Halo, ${state.settings.userName}",
                subtitle = "Skor ${state.healthReport.totalScore}/100 • ${wealth.activeTemplate.name} (Lv.${wealth.activeTemplate.level})",
                menuRole = MenuFontRole.DASHBOARD,
                showCreatorBadge = true,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
            )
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

        // Calendar Event Theme Recommendation Banner (shown when today matches a special holiday/event)
        if (todayEvent != null) {
            item {
                val eventTpl = todayEvent.template
                val isAlreadyActive = state.settings.activeTemplateId == todayEvent.templateId
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = eventTpl.accentGlow.copy(alpha = 0.55f),
                            shape = MaterialTheme.shapes.large
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(eventTpl.accentGlow.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = eventTpl.accentGlow,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = todayEvent.greeting,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = eventTpl.fontProfile.headlineFamily
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${todayEvent.sourceLabel} • Rekomendasi: ${eventTpl.name} (Lv.${eventTpl.level})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = {
                                if (isAlreadyActive) onOpenThemeStore()
                                else onApplyEventTheme(todayEvent.templateId)
                            },
                            modifier = Modifier.testTag("calendar_event_theme_btn")
                        ) {
                            Text(
                                text = if (isAlreadyActive) "Ganti Tema" else "Pakai Tema",
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Post-Event Calendar Notification Banner (muncul setelah 1 hari acara, hilang otomatis dalam 1 hari)
        val postEventKey = state.settings.postEventNotifEventKey
        val postEventExpiresAt = state.settings.postEventNotifExpiresAtMillis
        val nowMillis = System.currentTimeMillis()
        if (postEventKey.isNotBlank() && postEventExpiresAt > nowMillis) {
            item {
                val remainingText = CalendarNotificationHelper.formatRemainingShort(postEventExpiresAt - nowMillis)
                val hasPreTheme = state.settings.preEventTemplateId.isNotBlank() &&
                    state.settings.preEventTemplateId in AppTemplates.allIds
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = wealth.gold.copy(alpha = 0.55f),
                            shape = MaterialTheme.shapes.large
                        )
                        .testTag("post_event_calendar_notice")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Notifikasi kalender",
                                tint = wealth.gold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "1 hari memperingati ${state.settings.postEventNotifTitle} selesai",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Notifikasi hilang otomatis dalam $remainingText.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onDismissPostEventNotice,
                                modifier = Modifier.testTag("post_event_notice_dismiss")
                            ) {
                                Text("Tutup")
                            }
                            if (hasPreTheme) {
                                Spacer(Modifier.width(6.dp))
                                FilledTonalButton(
                                    onClick = onRestorePreEventTheme,
                                    modifier = Modifier.testTag("post_event_notice_restore")
                                ) {
                                    Text("Tema Awal")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Menu Bar (1-tap shortcuts)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Rounded.Add,
                    label = "Catat",
                    accent = wealth.income,
                    testTag = "qa_add_tx",
                    onClick = onAddTransaction,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Rounded.SwapHoriz,
                    label = "Transfer",
                    accent = wealth.info,
                    testTag = "qa_transfer",
                    onClick = onTransfer,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Rounded.Storefront,
                    label = "Usaha",
                    accent = wealth.gold,
                    testTag = "qa_business",
                    onClick = onOpenBusiness,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Rounded.Palette,
                    label = "Tema (${AppTemplates.all.size})",
                    accent = MaterialTheme.colorScheme.primary,
                    testTag = "qa_themes",
                    onClick = onOpenThemeStore,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Dedicated Business / Dagangan Workspace Banner (strictly separated from personal funds)
        item {
            Surface(
                onClick = onOpenBusiness,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_business_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(wealth.gold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = "Mode Usaha",
                            tint = wealth.gold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pembukuan Usaha & Dagangan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Menu terpisah • Laba/Rugi, HPP, Stok, Hutang & Piutang",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Buka menu usaha",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Compact Daily Summary Strip
        item {
            val daysLeft = Formatters.daysRemainingInMonth()
            val surplus = snap.monthlyCashflow
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DailyMetricPill(
                        label = "Sisa Bulan",
                        value = "$daysLeft hari",
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    DailyMetricPill(
                        label = "Aman/Hari",
                        value = Formatters.rupiahCompact(snap.dailySafeBudget, masked),
                        valueColor = wealth.gold,
                        modifier = Modifier.weight(1f)
                    )
                    DailyMetricPill(
                        label = "Surplus Bln Ini",
                        value = Formatters.rupiahCompact(surplus, masked),
                        valueColor = if (surplus >= 0L) wealth.income else wealth.expense,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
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
                            tint = wealth.gold,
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

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DailyMetricPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
