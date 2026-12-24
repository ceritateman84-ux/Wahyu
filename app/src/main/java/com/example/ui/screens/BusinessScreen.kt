package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.business.BusinessPaymentStatus
import com.example.data.business.BusinessPeriod
import com.example.data.business.BusinessProductEntity
import com.example.data.business.BusinessTxEntity
import com.example.data.business.BusinessTxType
import com.example.data.business.DailyBusinessBar
import com.example.ui.components.ByWahyuBadge
import com.example.ui.components.DonutBreakdownChart
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.components.MenuFontRole
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.StyledMenuTitle
import com.example.ui.theme.DompetKuThemeExtras
import com.example.util.Formatters
import com.example.viewmodel.BusinessUiState

@Composable
fun BusinessScreen(
    state: BusinessUiState,
    onBack: () -> Unit,
    onSetPeriod: (BusinessPeriod) -> Unit,
    onOpenProfile: () -> Unit,
    onAddTransaction: (String) -> Unit,
    onDeleteTransaction: (BusinessTxEntity) -> Unit,
    onMarkPaid: (BusinessTxEntity) -> Unit,
    onAddProduct: () -> Unit,
    onEditProduct: (BusinessProductEntity) -> Unit,
    onDeleteProduct: (BusinessProductEntity) -> Unit,
    onAdjustStock: (BusinessProductEntity, Int) -> Unit,
    onLoadSample: () -> Unit,
    onExportCsv: () -> Unit,
    onRequestReset: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    val wealth = DompetKuThemeExtras.wealth

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Dedicated Business Header (clearly separated from Personal mode!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("business_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali ke Pribadi"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StyledMenuTitle(
                        text = state.profile.businessName,
                        menuRole = MenuFontRole.BUSINESS,
                        fontSizeSp = 20f,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = wealth.gold.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "USAHA",
                            style = MaterialTheme.typography.labelSmall,
                            color = wealth.gold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${state.profile.category} • Buku Terpisah dari Pribadi",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onOpenProfile, modifier = Modifier.testTag("business_profile_btn")) {
                Icon(Icons.Rounded.Settings, contentDescription = "Pengaturan usaha")
            }
        }

        Spacer(Modifier.height(10.dp))

        SegmentedPillBar(
            options = listOf("Ringkas", "Arus", "Produk", "Tempo"),
            selectedIndex = subTab,
            onSelect = { subTab = it }
        )

        Spacer(Modifier.height(10.dp))

        when (subTab) {
            0 -> BusinessOverviewTab(
                state = state,
                onSetPeriod = onSetPeriod,
                onAddTransaction = onAddTransaction,
                onLoadSample = onLoadSample,
                onExportCsv = onExportCsv,
                onOpenProfile = onOpenProfile,
                onRequestReset = onRequestReset
            )
            1 -> BusinessLedgerTab(
                state = state,
                onAddTransaction = onAddTransaction,
                onDeleteTransaction = onDeleteTransaction,
                onMarkPaid = onMarkPaid
            )
            2 -> BusinessProductsTab(
                state = state,
                onAddProduct = onAddProduct,
                onEditProduct = onEditProduct,
                onDeleteProduct = onDeleteProduct,
                onAdjustStock = onAdjustStock
            )
            else -> BusinessDebtsTab(
                state = state,
                onMarkPaid = onMarkPaid
            )
        }
    }
}

@Composable
private fun BusinessOverviewTab(
    state: BusinessUiState,
    onSetPeriod: (BusinessPeriod) -> Unit,
    onAddTransaction: (String) -> Unit,
    onLoadSample: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenProfile: () -> Unit,
    onRequestReset: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val snap = state.snapshot
    val netPositive = snap.periodNetProfit > 0L
    val netNegative = snap.periodNetProfit < 0L
    val statusText = when {
        netPositive -> "UNTUNG"
        netNegative -> "RUGI"
        else -> "IMPAS"
    }
    val statusColor = when {
        netPositive -> Color(0xFF4ADE80)
        netNegative -> Color(0xFFFF6B6B)
        else -> Color(0xFFFFE599)
    }

    // BEP & Pricing Calculator local states
    var bepFixed by remember { mutableStateOf("1000000") }
    var bepCost by remember { mutableStateOf("10000") }
    var bepMargin by remember { mutableStateOf("40") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // Period Filter
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BusinessPeriod.entries) { p ->
                    FilterChip(
                        selected = state.period == p,
                        onClick = { onSetPeriod(p) },
                        label = { Text(p.label) }
                    )
                }
            }
        }

        // Business Cash & Profit/Loss Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(wealth.heroDeep, wealth.heroAccent)))
                    .border(1.2.dp, wealth.gold.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LABA / RUGI BERSIH • ${state.period.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = statusColor.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = (if (snap.periodNetProfit > 0L) "+" else "") + Formatters.rupiah(snap.periodNetProfit),
                        style = MaterialTheme.typography.displayMedium,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Margin Bersih: ${Formatters.percent(snap.netMarginPct)}  •  Saldo Kas Usaha: ${Formatters.rupiahCompact(snap.businessCashBalance)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        BusinessHeroMini("Omzet", Formatters.rupiahCompact(snap.periodRevenue), Modifier.weight(1f))
                        BusinessHeroMini("HPP Modal", Formatters.rupiahCompact(snap.periodCogs), Modifier.weight(1f))
                        BusinessHeroMini("Beban Ops", Formatters.rupiahCompact(snap.periodOpExpense), Modifier.weight(1f))
                    }
                }
            }
        }

        // Quick 1-Tap Cash Register Actions
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BusinessQuickBtn(Icons.Rounded.PointOfSale, "+ Jual", wealth.income, Modifier.weight(1f)) {
                    onAddTransaction(BusinessTxType.SALE)
                }
                BusinessQuickBtn(Icons.Rounded.AddShoppingCart, "+ Kulakan", wealth.info, Modifier.weight(1f)) {
                    onAddTransaction(BusinessTxType.PURCHASE_STOCK)
                }
                BusinessQuickBtn(Icons.AutoMirrored.Rounded.TrendingDown, "+ Beban", wealth.expense, Modifier.weight(1f)) {
                    onAddTransaction(BusinessTxType.EXPENSE)
                }
                BusinessQuickBtn(Icons.Rounded.Paid, "Modal/Prive", wealth.gold, Modifier.weight(1f)) {
                    onAddTransaction(BusinessTxType.CAPITAL_IN)
                }
            }
        }

        // Onboarding Card when empty
        if (state.transactions.isEmpty() && state.products.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Buku Usaha Masih Kosong", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Muat contoh kedai/toko lengkap dengan stok, penjualan, HPP, utang & piutang.", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(onClick = onLoadSample) { Text("Contoh") }
                    }
                }
            }
        }

        // Detailed Profit & Loss Statement (Laporan Laba Rugi)
        item {
            SectionCard {
                SectionHeader("Rincian Untung / Rugi (${state.period.label})", "Perhitungan otomatis omzet, HPP modal & arus kas")
                StatementRow("Omzet Penjualan (${snap.totalUnitsSoldInPeriod} unit)", Formatters.rupiah(snap.periodRevenue), wealth.income)
                StatementRow("− HPP / Modal Barang Terjual", Formatters.rupiah(snap.periodCogs), wealth.expense)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                StatementRow(
                    "= Laba Kotor (${Formatters.percent(snap.grossMarginPct)})",
                    Formatters.rupiah(snap.periodGrossProfit),
                    if (snap.periodGrossProfit >= 0L) wealth.income else wealth.expense,
                    isBold = true
                )
                StatementRow("− Beban Operasional (Listrik, Sewa, dll)", Formatters.rupiah(snap.periodOpExpense), wealth.expense)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                StatementRow(
                    "= LABA / RUGI BERSIH",
                    (if (snap.periodNetProfit > 0L) "+" else "") + Formatters.rupiah(snap.periodNetProfit),
                    if (snap.periodNetProfit >= 0L) wealth.income else wealth.expense,
                    isBold = true
                )
                Spacer(Modifier.height(10.dp))
                SectionHeader("Arus Kas Keluar / Masuk")
                StatementRow("Uang Benar-Benar Masuk (Lunas)", Formatters.rupiah(snap.cashInPaid), wealth.income)
                StatementRow("Uang Benar-Benar Keluar (Lunas)", Formatters.rupiah(snap.cashOutPaid), wealth.expense)
                StatementRow("Belanja Kulakan Stok", Formatters.rupiah(snap.periodStockPurchase), MaterialTheme.colorScheme.onSurfaceVariant)
                StatementRow("Tambah Modal Usaha", Formatters.rupiah(snap.periodCapitalIn), wealth.info)
                StatementRow("Prive / Tarik Untung Pribadi", Formatters.rupiah(snap.periodOwnerDraw), wealth.warning)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                StatementRow("Piutang Pelanggan (Belum Dibayar)", Formatters.rupiah(snap.receivableUnpaid), wealth.info)
                StatementRow("Hutang Supplier (Belum Lunas)", Formatters.rupiah(snap.payableUnpaid), wealth.warning)
                StatementRow("Nilai Stok Gudang (Modal HPP)", Formatters.rupiah(snap.inventoryCostValue), wealth.gold)
                StatementRow("Potensi Omzet Stok Saat Ini", Formatters.rupiah(snap.inventoryPotentialSales), wealth.income)
            }
        }

        // Low Stock Alert Card
        if (snap.lowStockProducts.isNotEmpty()) {
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = wealth.warning)
                        Spacer(Modifier.width(8.dp))
                        Text("Peringatan Stok Menipis (${snap.lowStockProducts.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    snap.lowStockProducts.take(4).forEach { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(p.name, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "Sisa ${p.stockQty} ${p.unit} (batas ${p.minStockAlert})",
                                style = MaterialTheme.typography.labelSmall,
                                color = wealth.expense,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 7-Day Revenue vs Outflow Chart
        item {
            SectionCard {
                SectionHeader("Grafik 7 Hari Terakhir", "Hijau = Omzet Penjualan • Merah = Kulakan & Beban")
                Business7DayChart(bars = snap.last7Days)
            }
        }

        // Top Profitable Products
        if (snap.topProducts.isNotEmpty()) {
            item {
                SectionCard {
                    SectionHeader("Produk Paling Untung", "Diurutkan berdasarkan laba kotor terbesar")
                    snap.topProducts.take(5).forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = wealth.gold.copy(alpha = 0.16f),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${idx + 1}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = wealth.gold)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.productName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${item.qtySold} terjual • Omzet ${Formatters.rupiahCompact(item.revenue)} • Modal ${Formatters.rupiahCompact(item.totalCost)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${Formatters.rupiahCompact(item.grossProfit)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (item.grossProfit >= 0L) wealth.income else wealth.expense,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Margin ${Formatters.percent(item.marginPct)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (idx != snap.topProducts.take(5).lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        // Expense Breakdown Donut
        if (snap.expenseByCategory.isNotEmpty()) {
            item {
                SectionCard {
                    SectionHeader("Beban Operasional per Kategori", state.period.label)
                    DonutBreakdownChart(
                        data = snap.expenseByCategory,
                        centerLabel = "Beban",
                        masked = false
                    )
                }
            }
        }

        // BEP & Smart Selling Price Calculator
        item {
            val fixed = Formatters.parseLongInput(bepFixed)
            val cost = Formatters.parseLongInput(bepCost)
            val marginPct = Formatters.parseDoubleInput(bepMargin).coerceIn(5.0, 90.0)
            val suggestedPrice = (cost / (1.0 - marginPct / 100.0)).toLong()
            val profitPerUnit = (suggestedPrice - cost).coerceAtLeast(1L)
            val bepUnits = if (fixed > 0L) kotlin.math.ceil(fixed.toDouble() / profitPerUnit).toInt() else 0
            SectionCard {
                SectionHeader("Kalkulator Harga Jual & BEP", "Hitung kapan balik modal & berapa untung ideal per barang")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bepCost,
                        onValueChange = { bepCost = it.filter(Char::isDigit) },
                        label = { Text("HPP/Unit") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bepMargin,
                        onValueChange = { bepMargin = it },
                        label = { Text("Untung %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = bepFixed,
                    onValueChange = { bepFixed = it.filter(Char::isDigit) },
                    label = { Text("Biaya Tetap/Bulan (Sewa, Listrik, Gaji)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Harga Jual Disarankan: ${Formatters.rupiah(suggestedPrice)} / unit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Untung Kotor per Unit: +${Formatters.rupiah(profitPerUnit)}", style = MaterialTheme.typography.bodySmall, color = wealth.income, fontWeight = FontWeight.SemiBold)
                        Text("Target Balik Modal (BEP): Minimal $bepUnits unit / bulan", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Export & Manage Business Data
        item {
            SectionCard {
                SectionHeader("Laporan & Pengelolaan Buku Usaha")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(onClick = onExportCsv, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor CSV")
                    }
                    OutlinedButton(onClick = onOpenProfile, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Profil Toko")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onRequestReset,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Data Usaha (Pribadi Aman)")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ByWahyuBadge()
                Spacer(Modifier.width(8.dp))
                Text("Buku Usaha Terpisah • 100% Offline", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun BusinessLedgerTab(
    state: BusinessUiState,
    onAddTransaction: (String) -> Unit,
    onDeleteTransaction: (BusinessTxEntity) -> Unit,
    onMarkPaid: (BusinessTxEntity) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    val filtered = remember(state.transactions, filter) {
        if (filter == "all") state.transactions else state.transactions.filter { it.type == filter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Riwayat Kas & Jualan (${filtered.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = { onAddTransaction(BusinessTxType.SALE) }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Catat")
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val chips = listOf(
                    "all" to "Semua",
                    BusinessTxType.SALE to "Penjualan",
                    BusinessTxType.PURCHASE_STOCK to "Kulakan",
                    BusinessTxType.EXPENSE to "Beban",
                    BusinessTxType.CAPITAL_IN to "Modal",
                    BusinessTxType.OWNER_DRAW to "Prive"
                )
                items(chips) { (key, label) ->
                    FilterChip(selected = filter == key, onClick = { filter = key }, label = { Text(label) })
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                SectionCard {
                    EmptyPlaceholder(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "Belum ada catatan usaha",
                        tip = "Catat penjualan, kulakan stok, atau beban usaha untuk menghitung untung-rugi otomatis."
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { tx ->
                BusinessTxRow(tx = tx, onDelete = { onDeleteTransaction(tx) }, onMarkPaid = { onMarkPaid(tx) })
            }
        }
    }
}

@Composable
private fun BusinessProductsTab(
    state: BusinessUiState,
    onAddProduct: () -> Unit,
    onEditProduct: (BusinessProductEntity) -> Unit,
    onDeleteProduct: (BusinessProductEntity) -> Unit,
    onAdjustStock: (BusinessProductEntity, Int) -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val snap = state.snapshot

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item {
            SectionCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nilai Stok Gudang (HPP)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.rupiah(snap.inventoryCostValue), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Potensi Omzet: ${Formatters.rupiahCompact(snap.inventoryPotentialSales)} • Est. Untung: +${Formatters.rupiahCompact(snap.inventoryPotentialSales - snap.inventoryCostValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = wealth.income
                        )
                    }
                    FilledTonalButton(onClick = onAddProduct) {
                        Icon(Icons.Rounded.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Produk")
                    }
                }
            }
        }

        if (state.products.isEmpty()) {
            item {
                SectionCard {
                    EmptyPlaceholder(
                        icon = Icons.Rounded.Inventory2,
                        title = "Belum ada daftar produk",
                        tip = "Tambahkan produk dengan modal (HPP) & harga jual agar stok & keuntungan terhitung otomatis."
                    )
                }
            }
        } else {
            items(state.products, key = { it.id }) { p ->
                val isLow = p.stockQty <= p.minStockAlert
                val margin = p.sellPrice - p.buyPrice
                val pct = if (p.sellPrice > 0L) (margin.toDouble() / p.sellPrice) * 100.0 else 0.0
                SectionCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (isLow) {
                                    Surface(shape = RoundedCornerShape(99.dp), color = wealth.expense.copy(alpha = 0.14f)) {
                                        Text("TIPIS", style = MaterialTheme.typography.labelSmall, color = wealth.expense, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                    }
                                }
                            }
                            Text(
                                "${p.category}${if (p.sku.isNotBlank()) " • ${p.sku}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "HPP ${Formatters.rupiah(p.buyPrice)}  →  Jual ${Formatters.rupiah(p.sellPrice)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Untung/${p.unit}: ${if (margin >= 0L) "+" else ""}${Formatters.rupiah(margin)} (${Formatters.percent(pct)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (margin >= 0L) wealth.income else wealth.expense,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row {
                            IconButton(onClick = { onEditProduct(p) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit produk", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteProduct(p) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus produk", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Stok: ${p.stockQty} ${p.unit}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isLow) wealth.expense else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onAdjustStock(p, -1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Kurangi stok", modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { onAdjustStock(p, 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Tambah stok", tint = wealth.income, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessDebtsTab(
    state: BusinessUiState,
    onMarkPaid: (BusinessTxEntity) -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val receivables = remember(state.transactions) {
        state.transactions.filter { it.type == BusinessTxType.SALE && it.paymentStatus == BusinessPaymentStatus.UNPAID }
    }
    val payables = remember(state.transactions) {
        state.transactions.filter {
            (it.type == BusinessTxType.PURCHASE_STOCK || it.type == BusinessTxType.EXPENSE) &&
                it.paymentStatus == BusinessPaymentStatus.UNPAID
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SectionCard(modifier = Modifier.weight(1f)) {
                    Text("Piutang Pelanggan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.rupiahCompact(state.snapshot.receivableUnpaid), style = MaterialTheme.typography.titleLarge, color = wealth.info, fontWeight = FontWeight.Bold)
                    Text("${receivables.size} nota belum dibayar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SectionCard(modifier = Modifier.weight(1f)) {
                    Text("Hutang Supplier", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.rupiahCompact(state.snapshot.payableUnpaid), style = MaterialTheme.typography.titleLarge, color = wealth.warning, fontWeight = FontWeight.Bold)
                    Text("${payables.size} nota belum lunas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Text("Piutang Pelanggan (Belum Bayar)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (receivables.isEmpty()) {
            item {
                SectionCard {
                    Text("Semua pembayaran pelanggan sudah lunas! 🎉", style = MaterialTheme.typography.bodySmall, color = wealth.income)
                }
            }
        } else {
            items(receivables, key = { "ar_${it.id}" }) { tx ->
                UnpaidItemCard(tx = tx, isReceivable = true, onMarkPaid = { onMarkPaid(tx) })
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text("Hutang Supplier / Beban (Tempo)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (payables.isEmpty()) {
            item {
                SectionCard {
                    Text("Tidak ada hutang usaha yang tertunda.", style = MaterialTheme.typography.bodySmall, color = wealth.income)
                }
            }
        } else {
            items(payables, key = { "ap_${it.id}" }) { tx ->
                UnpaidItemCard(tx = tx, isReceivable = false, onMarkPaid = { onMarkPaid(tx) })
            }
        }
    }
}

@Composable
private fun UnpaidItemCard(
    tx: BusinessTxEntity,
    isReceivable: Boolean,
    onMarkPaid: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    SectionCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.partyName.ifBlank { if (isReceivable) "Pelanggan" else "Supplier" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${tx.productName.ifBlank { tx.category }} • ${Formatters.dateShort(tx.dateEpochMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = Formatters.rupiah(tx.totalAmount),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isReceivable) wealth.info else wealth.warning,
                    fontWeight = FontWeight.Bold
                )
            }
            FilledTonalButton(onClick = onMarkPaid) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Lunas")
            }
        }
    }
}

@Composable
private fun BusinessTxRow(
    tx: BusinessTxEntity,
    onDelete: () -> Unit,
    onMarkPaid: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val isInflow = tx.type == BusinessTxType.SALE || tx.type == BusinessTxType.CAPITAL_IN
    val accent = when (tx.type) {
        BusinessTxType.SALE -> wealth.income
        BusinessTxType.CAPITAL_IN -> wealth.info
        BusinessTxType.PURCHASE_STOCK -> wealth.gold
        BusinessTxType.OWNER_DRAW -> wealth.warning
        else -> wealth.expense
    }
    val typeLabel = when (tx.type) {
        BusinessTxType.SALE -> "Penjualan"
        BusinessTxType.PURCHASE_STOCK -> "Kulakan Stok"
        BusinessTxType.EXPENSE -> "Beban"
        BusinessTxType.CAPITAL_IN -> "Modal Masuk"
        else -> "Prive"
    }

    SectionCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isInflow) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                    contentDescription = typeLabel,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.productName.ifBlank { tx.category },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$typeLabel • ${if (tx.productName.isNotBlank()) "${tx.quantity} unit • " else ""}${tx.paymentMethod} • ${Formatters.dateShort(tx.dateEpochMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (tx.partyName.isNotBlank() || tx.note.isNotBlank()) {
                    Text(
                        text = listOf(tx.partyName, tx.note).filter { it.isNotBlank() }.joinToString(" — "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (tx.type == BusinessTxType.SALE) {
                    Text(
                        text = "Modal HPP ${Formatters.rupiahCompact(tx.costTotal)} • Laba Kotor ${if (tx.grossProfit >= 0L) "+" else ""}${Formatters.rupiahCompact(tx.grossProfit)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tx.grossProfit >= 0L) wealth.income else wealth.expense,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (tx.paymentStatus == BusinessPaymentStatus.UNPAID) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(99.dp), color = wealth.warning.copy(alpha = 0.16f)) {
                            Text("BELUM LUNAS", style = MaterialTheme.typography.labelSmall, color = wealth.warning, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                        Text(
                            text = "Tandai Lunas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onMarkPaid() }
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.rupiahSigned(tx.totalAmount, isInflow),
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus transaksi", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun BusinessHeroMini(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f), maxLines = 1)
            Text(value, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun BusinessQuickBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StatementRow(label: String, value: String, valueColor: Color, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = valueColor,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun Business7DayChart(bars: List<DailyBusinessBar>) {
    val wealth = DompetKuThemeExtras.wealth
    val maxVal = bars.maxOfOrNull { maxOf(it.revenue, it.outflow) }?.coerceAtLeast(1L) ?: 1L
    val revColor = wealth.income
    val outColor = wealth.expense

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val slotW = size.width / bars.size.coerceAtLeast(1)
            val barW = slotW * 0.28f
            val baseLine = size.height - 6.dp.toPx()
            val maxH = size.height - 14.dp.toPx()

            bars.forEachIndexed { idx, b ->
                val cx = slotW * idx + slotW / 2f
                val revH = (b.revenue.toFloat() / maxVal) * maxH
                val outH = (b.outflow.toFloat() / maxVal) * maxH
                drawRoundRect(
                    color = revColor,
                    topLeft = Offset(cx - barW - 2.dp.toPx(), baseLine - revH),
                    size = Size(barW, revH.coerceAtLeast(if (b.revenue > 0L) 3.dp.toPx() else 0f)),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawRoundRect(
                    color = outColor,
                    topLeft = Offset(cx + 2.dp.toPx(), baseLine - outH),
                    size = Size(barW, outH.coerceAtLeast(if (b.outflow > 0L) 3.dp.toPx() else 0f)),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            bars.forEach { b ->
                Text(b.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
