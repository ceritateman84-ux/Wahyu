package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BudgetEntity
import com.example.data.model.ChallengeEntity
import com.example.ui.components.CompoundGrowthMiniChart
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.components.MenuFontRole
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.StyledMenuHeaderRow
import com.example.ui.theme.DompetKuThemeExtras
import com.example.util.Formatters
import com.example.viewmodel.DompetKuUiState
import com.example.viewmodel.WealthAnalytics

@Composable
fun PlanScreen(
    state: DompetKuUiState,
    onAddBudget: () -> Unit,
    onDeleteBudget: (String) -> Unit,
    onCheckInChallenge: (ChallengeEntity) -> Unit,
    onAddChallenge: () -> Unit,
    onDeleteChallenge: (ChallengeEntity) -> Unit,
    onUpdateGoldPrice: (Long) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        StyledMenuHeaderRow(
            title = "Rencana & Strategi",
            subtitle = "Anggaran 50/30/20, kebiasaan kaya & kalkulator finansial",
            menuRole = MenuFontRole.PLAN
        )
        Spacer(Modifier.height(12.dp))
        SegmentedPillBar(
            options = listOf("Anggaran", "Tantangan", "Kalkulator"),
            selectedIndex = subTab,
            onSelect = { subTab = it }
        )
        Spacer(Modifier.height(12.dp))

        when (subTab) {
            0 -> BudgetsTabContent(
                state = state,
                onAddBudget = onAddBudget,
                onDeleteBudget = onDeleteBudget
            )
            1 -> ChallengesTabContent(
                challenges = state.challenges,
                onCheckIn = onCheckInChallenge,
                onAdd = onAddChallenge,
                onDelete = onDeleteChallenge
            )
            else -> CalculatorsTabContent(state = state, onUpdateGoldPrice = onUpdateGoldPrice)
        }
    }
}

@Composable
private fun BudgetsTabContent(
    state: DompetKuUiState,
    onAddBudget: () -> Unit,
    onDeleteBudget: (String) -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val masked = state.settings.privacyMode
    val split = state.snapshot.split503020

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        // 50/30/20 Rule Card
        item {
            SectionCard {
                SectionHeader(
                    title = "Aturan 50 / 30 / 20 Bulan Ini",
                    subtitle = "Standar emas pembangun kekayaan"
                )
                SplitBarRow("Kebutuhan (Target 50%)", split.needsPct, split.needsSpent, 50.0, wealth.info, masked)
                Spacer(Modifier.height(10.dp))
                SplitBarRow("Keinginan (Target 30%)", split.wantsPct, split.wantsSpent, 30.0, wealth.warning, masked)
                Spacer(Modifier.height(10.dp))
                SplitBarRow("Tabungan & Investasi (≥20%)", split.savingsPct, split.savingsSpent, 20.0, wealth.income, masked)
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Batas per Kategori", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = onAddBudget) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Atur")
                }
            }
        }
        if (state.budgets.isEmpty()) {
            item {
                SectionCard {
                    EmptyPlaceholder(
                        icon = Icons.Rounded.PieChart,
                        title = "Belum ada anggaran kategori",
                        tip = "Tentukan batas untuk Makanan, Kopi, Belanja, dan Hiburan agar uang tidak bocor."
                    )
                }
            }
        } else {
            items(state.budgets, key = { it.category }) { budget ->
                BudgetProgressCard(
                    budget = budget,
                    spent = state.snapshot.categoryExpensesThisMonth[budget.category] ?: 0L,
                    masked = masked,
                    onDelete = { onDeleteBudget(budget.category) }
                )
            }
        }
    }
}

@Composable
private fun SplitBarRow(
    label: String,
    actualPct: Double,
    spent: Long,
    targetPct: Double,
    color: Color,
    masked: Boolean
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "${Formatters.percent(actualPct)} • ${Formatters.rupiahCompact(spent, masked)}",
                style = MaterialTheme.typography.labelMedium,
                color = if (label.startsWith("Tabungan") && actualPct >= targetPct) color else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (actualPct / 100.0).toFloat().coerceIn(0f, 1f) },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp))
        )
    }
}

@Composable
private fun BudgetProgressCard(
    budget: BudgetEntity,
    spent: Long,
    masked: Boolean,
    onDelete: () -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val ratio = if (budget.limitAmount > 0L) spent.toFloat() / budget.limitAmount.toFloat() else 0f
    val statusColor = when {
        ratio > 1f -> wealth.expense
        ratio >= 0.8f -> wealth.warning
        else -> wealth.income
    }
    val statusLabel = when {
        ratio > 1f -> "OVER"
        ratio >= 0.8f -> "WASPADA"
        else -> "AMAN"
    }

    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(budget.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(shape = RoundedCornerShape(99.dp), color = statusColor.copy(alpha = 0.14f)) {
                        Text(
                            statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    "${Formatters.rupiah(spent, masked)} / ${Formatters.rupiah(budget.limitAmount, masked)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Hapus anggaran", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { ratio.coerceIn(0f, 1f) },
            color = statusColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp))
        )
        Spacer(Modifier.height(4.dp))
        val diff = budget.limitAmount - spent
        Text(
            text = if (diff >= 0) "Sisa aman: ${Formatters.rupiah(diff, masked)}" else "Melebihi batas: ${Formatters.rupiah(-diff, masked)}",
            style = MaterialTheme.typography.labelSmall,
            color = if (diff >= 0) MaterialTheme.colorScheme.onSurfaceVariant else wealth.expense
        )
    }
}

@Composable
private fun ChallengesTabContent(
    challenges: List<ChallengeEntity>,
    onCheckIn: (ChallengeEntity) -> Unit,
    onAdd: () -> Unit,
    onDelete: (ChallengeEntity) -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val todayKey = Formatters.dateKey()
    val totalStreakBest = challenges.maxOfOrNull { it.bestStreak } ?: 0
    val totalDaysDone = challenges.sumOf { it.completedDays }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        // Badges Showcase
        item {
            SectionCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Lencana Disiplin Kaya", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Total $totalDaysDone check-in • Rekor streak $totalStreakBest hari", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = onAdd) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Baru")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BadgeTile("Pemula", "1+ hari", totalDaysDone >= 1, Modifier.weight(1f))
                    BadgeTile("Konsisten", "7 hari", totalStreakBest >= 7, Modifier.weight(1f))
                    BadgeTile("Atlet Uang", "21 hari", totalStreakBest >= 21, Modifier.weight(1f))
                    BadgeTile("Sultan", "50+ total", totalDaysDone >= 50, Modifier.weight(1f))
                }
            }
        }
        items(challenges, key = { it.id }) { ch ->
            val checkedToday = ch.lastCheckInDateKey == todayKey
            val progress = if (ch.targetDays > 0) (ch.completedDays.toFloat() / ch.targetDays).coerceIn(0f, 1f) else 0f
            SectionCard {
                Row(verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ch.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(ch.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (ch.dailyRewardNote.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(ch.dailyRewardNote, style = MaterialTheme.typography.labelSmall, color = wealth.gold, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (!ch.isBuiltIn) {
                        IconButton(onClick = { onDelete(ch) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Hapus tantangan", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = wealth.income,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(99.dp), color = wealth.gold.copy(alpha = 0.16f)) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = wealth.gold, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${ch.currentStreak} hari", style = MaterialTheme.typography.labelSmall, color = wealth.gold, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("${ch.completedDays}/${ch.targetDays} hari", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { onCheckIn(ch) },
                        enabled = !checkedToday && ch.completedDays < ch.targetDays
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when {
                                ch.completedDays >= ch.targetDays -> "Tuntas"
                                checkedToday -> "Sudah"
                                else -> "Check-in"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeTile(title: String, sub: String, unlocked: Boolean, modifier: Modifier = Modifier) {
    val wealth = DompetKuThemeExtras.wealth
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (unlocked) wealth.gold.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = title,
            tint = if (unlocked) wealth.gold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun CalculatorsTabContent(
    state: DompetKuUiState,
    onUpdateGoldPrice: (Long) -> Unit
) {
    var calcIdx by remember { mutableIntStateOf(0) }
    val wealth = DompetKuThemeExtras.wealth

    // Compound state
    var cInitial by remember { mutableStateOf(state.snapshot.totalInvestments.takeIf { it > 0 }?.toString() ?: "10000000") }
    var cMonthly by remember { mutableStateOf("1500000") }
    var cRate by remember { mutableStateOf("10") }
    var cYears by remember { mutableStateOf("10") }

    // FIRE state
    var fExpense by remember { mutableStateOf(state.snapshot.monthlyExpense.takeIf { it > 0 }?.toString() ?: "5000000") }
    var fSaving by remember { mutableStateOf(state.snapshot.monthlyCashflow.takeIf { it > 0 }?.toString() ?: "3000000") }
    var fReturn by remember { mutableStateOf("9") }
    var fSwr by remember { mutableStateOf("4") }

    // Emergency fund state
    var eExpense by remember { mutableStateOf(state.snapshot.monthlyExpense.takeIf { it > 0 }?.toString() ?: "5000000") }
    var eMonths by remember { mutableIntStateOf(6) }

    // Zakat state
    var zGoldPrice by remember { mutableStateOf(state.settings.goldPricePerGram.toString()) }

    // Salary Splitter (50/30/20) state
    var sIncome by remember { mutableStateOf(state.snapshot.monthlyIncome.takeIf { it > 0L }?.toString() ?: "6000000") }

    // Affordability Check state
    var pPrice by remember { mutableStateOf("500000") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val names = listOf("Bagi Gaji", "Layak Beli", "Bunga Majemuk", "FIRE", "Dana Darurat", "Zakat Maal")
                items(names.size) { i ->
                    FilterChip(
                        selected = calcIdx == i,
                        onClick = { calcIdx = i },
                        label = { Text(names[i]) }
                    )
                }
            }
        }

        when (calcIdx) {
            0 -> item {
                val income = Formatters.parseLongInput(sIncome)
                val needs = (income * 0.50).toLong()
                val wants = (income * 0.30).toLong()
                val savings = (income * 0.20).toLong()
                val charity = (income * 0.025).toLong()
                SectionCard {
                    SectionHeader("Bagi Gaji Cepat (50 / 30 / 20)", "Bagi penghasilan bulanan otomatis tanpa ribet")
                    OutlinedTextField(
                        value = sIncome,
                        onValueChange = { sIncome = it.filter(Char::isDigit) },
                        label = { Text("Gaji / Pemasukan Bulanan (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    GradientResultBox(
                        title = "Total Penghasilan Dibagi",
                        mainValue = Formatters.rupiah(income),
                        detail = "Sisihkan 20% (${Formatters.rupiahCompact(savings)}) langsung di hari gajian!"
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SalaryBucketRow("Kebutuhan Wajib (50%)", "Makan, kos, listrik, transportasi", needs, wealth.info)
                        SalaryBucketRow("Keinginan & Hiburan (30%)", "Jajan, belanja, nongkrong, hobi", wants, wealth.warning)
                        SalaryBucketRow("Tabungan & Investasi (20%)", "Dana darurat, emas, reksadana", savings, wealth.income)
                        SalaryBucketRow("Opsional Sedekah (2,5%)", "Berbagi sesama & keberkahan", charity, wealth.gold)
                    }
                }
            }

            1 -> item {
                val price = Formatters.parseLongInput(pPrice)
                val liquid = state.snapshot.liquidBalance.coerceAtLeast(0L)
                val dailySafe = state.snapshot.dailySafeBudget.coerceAtLeast(0L)
                val pctOfLiquid = if (liquid > 0L) (price.toDouble() / liquid) * 100.0 else 999.0
                val verdictTitle = when {
                    price <= 0L -> "Masukkan Harga Barang"
                    price <= dailySafe -> "AMAN — Sesuai Batas Harian!"
                    liquid >= price * 3L && state.snapshot.emergencyMonths >= 3.0 -> "CUKUP AMAN — Masih Longgar"
                    liquid >= price -> "HATI-HATI — Tunda 48 Jam Dulu"
                    else -> "BELUM DISARANKAN — Tabung Dulu"
                }
                val daysToSave = if (dailySafe > 0L && price > 0L) kotlin.math.ceil(price.toDouble() / dailySafe).toInt() else null
                val detailMsg = when {
                    price <= 0L -> "Ketik harga barang untuk mengecek aman tidaknya dibanding saldo Anda."
                    liquid <= 0L -> "Saldo kas likuid Anda Rp 0. Sebaiknya hindari utang konsumtif untuk membeli barang ini."
                    else -> "Memakan ${Formatters.percent(pctOfLiquid)} dari saldo kas likuid (${Formatters.rupiahCompact(liquid)})." +
                        (daysToSave?.let { " Setara $it hari batas belanja aman Anda." } ?: "")
                }
                SectionCard {
                    SectionHeader("Tes Layak Beli (Anti-Impulsif)", "Cek sebelum checkout agar tidak menyesal di akhir bulan")
                    OutlinedTextField(
                        value = pPrice,
                        onValueChange = { pPrice = it.filter(Char::isDigit) },
                        label = { Text("Harga Barang / Rencana Beli (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    GradientResultBox(
                        title = verdictTitle,
                        mainValue = Formatters.rupiah(price),
                        detail = detailMsg
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Aturan Emas: Jika bukan kebutuhan pokok, tunggu 48 jam. Kalau setelah 2 hari masih benar-benar perlu dan dananya aman, baru beli!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            2 -> item {
                val res = WealthAnalytics.calculateCompound(
                    initial = Formatters.parseLongInput(cInitial),
                    monthlyContribution = Formatters.parseLongInput(cMonthly),
                    annualRatePercent = Formatters.parseDoubleInput(cRate),
                    years = Formatters.parseLongInput(cYears).toInt().coerceIn(1, 50)
                )
                SectionCard {
                    SectionHeader("Kalkulator Bunga Majemuk", "Keajaiban ke-8 dunia untuk melipatgandakan uang")
                    OutlinedTextField(value = cInitial, onValueChange = { cInitial = it.filter(Char::isDigit) }, label = { Text("Modal Awal (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = cMonthly, onValueChange = { cMonthly = it.filter(Char::isDigit) }, label = { Text("Setoran Rutin / Bulan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = cRate, onValueChange = { cRate = it }, label = { Text("Return %/thn") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cYears, onValueChange = { cYears = it.filter(Char::isDigit) }, label = { Text("Durasi (thn)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    GradientResultBox(
                        title = "Estimasi Nilai Akhir (${Formatters.parseLongInput(cYears).coerceIn(1, 50)} thn)",
                        mainValue = Formatters.rupiah(res.finalValue),
                        detail = "Total Modal: ${Formatters.rupiahCompact(res.totalPrincipal)}  •  Untung Bunga: +${Formatters.rupiahCompact(res.totalInterest)}"
                    )
                    Spacer(Modifier.height(12.dp))
                    CompoundGrowthMiniChart(points = res.yearlyPoints)
                }
            }

            3 -> item {
                val res = WealthAnalytics.calculateFire(
                    monthlyExpense = Formatters.parseLongInput(fExpense),
                    currentNetWorth = state.snapshot.netWorth,
                    monthlySaving = Formatters.parseLongInput(fSaving),
                    expectedReturnPercent = Formatters.parseDoubleInput(fReturn),
                    swrPercent = Formatters.parseDoubleInput(fSwr)
                )
                SectionCard {
                    SectionHeader("Kalkulator FIRE (Bebas Finansial)", "Kapan asetmu bisa membiayai hidup selamanya?")
                    OutlinedTextField(value = fExpense, onValueChange = { fExpense = it.filter(Char::isDigit) }, label = { Text("Pengeluaran Bulanan Target (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = fSaving, onValueChange = { fSaving = it.filter(Char::isDigit) }, label = { Text("Investasi Rutin / Bulan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = fReturn, onValueChange = { fReturn = it }, label = { Text("Return %/thn") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = fSwr, onValueChange = { fSwr = it }, label = { Text("SWR % (4%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    GradientResultBox(
                        title = "Angka FIRE Anda",
                        mainValue = Formatters.rupiah(res.fireNumber),
                        detail = when {
                            res.yearsToFire == 0.0 -> "Selamat! Kekayaan bersih Anda sudah mencapai FIRE!"
                            res.yearsToFire != null -> "Estimasi tercapai dalam ${String.format("%.1f", res.yearsToFire)} tahun • Progres ${Formatters.percent(res.currentProgressPct)}"
                            else -> "Tingkatkan investasi bulanan untuk menghitung estimasi tahun."
                        }
                    )
                    if (res.monthlyGap > 0L) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Tips: Tambah investasi ${Formatters.rupiah(res.monthlyGap)}/bln untuk mencapai FIRE dalam 15 tahun.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            4 -> item {
                val target = Formatters.parseLongInput(eExpense) * eMonths
                val currentLiquid = state.snapshot.liquidBalance.coerceAtLeast(0L)
                val gap = (target - currentLiquid).coerceAtLeast(0L)
                SectionCard {
                    SectionHeader("Kalkulator Dana Darurat", "Benteng finansial sebelum mengejar kekayaan tinggi")
                    OutlinedTextField(value = eExpense, onValueChange = { eExpense = it.filter(Char::isDigit) }, label = { Text("Pengeluaran Wajib / Bulan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 6, 9, 12).forEach { m ->
                            FilterChip(selected = eMonths == m, onClick = { eMonths = m }, label = { Text("${m} bln") })
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    GradientResultBox(
                        title = "Target Dana Darurat ($eMonths bulan)",
                        mainValue = Formatters.rupiah(target),
                        detail = if (gap == 0L) "Dana likuid Anda sudah mencukupi! 🎉" else "Saldo likuid saat ini: ${Formatters.rupiahCompact(currentLiquid)} • Kurang: ${Formatters.rupiah(gap)}"
                    )
                }
            }

            else -> item {
                val goldPrice = Formatters.parseLongInput(zGoldPrice).coerceAtLeast(100_000L)
                val (nisab, wajib, zakat) = WealthAnalytics.calculateZakatMaal(state.snapshot.netWorth, goldPrice)
                SectionCard {
                    SectionHeader("Kalkulator Zakat Maal (2,5%)", "Nisab = 85 gram emas • otomatis dari kekayaan bersih")
                    OutlinedTextField(
                        value = zGoldPrice,
                        onValueChange = { zGoldPrice = it.filter(Char::isDigit) },
                        label = { Text("Harga Emas / gram (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = { onUpdateGoldPrice(goldPrice) }) {
                        Text("Simpan Harga Acuan")
                    }
                    Spacer(Modifier.height(12.dp))
                    GradientResultBox(
                        title = if (wajib) "Status: Wajib Zakat (jika haul 1 tahun)" else "Status: Belum Mencapai Nisab",
                        mainValue = if (wajib) Formatters.rupiah(zakat) else "Rp 0",
                        detail = "Nisab (85g emas): ${Formatters.rupiah(nisab)}  •  Kekayaan Bersih: ${Formatters.rupiah(state.snapshot.netWorth)}"
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Catatan: Perhitungan ini bersifat panduan awal. Konsultasikan dengan lembaga zakat resmi untuk ketentuan haul dan jenis aset.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun GradientResultBox(title: String, mainValue: String, detail: String) {
    val wealth = DompetKuThemeExtras.wealth
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(wealth.heroDeep, wealth.heroAccent)))
            .padding(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
        Spacer(Modifier.height(4.dp))
        Text(mainValue, style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(detail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.88f))
    }
}

@Composable
private fun SalaryBucketRow(
    title: String,
    subtitle: String,
    amount: Long,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = Formatters.rupiah(amount),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}
