package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CreditCardOff
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AssetEntity
import com.example.data.model.DebtEntity
import com.example.data.model.DebtStrategy
import com.example.data.model.SavingsGoalEntity
import com.example.ui.components.DonutBreakdownChart
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.theme.DompetKuThemeExtras
import com.example.util.Formatters
import com.example.viewmodel.DompetKuUiState
import com.example.viewmodel.WealthAnalytics
import kotlin.math.ceil

@Composable
fun WealthScreen(
    state: DompetKuUiState,
    debtStrategy: String,
    onChangeDebtStrategy: (String) -> Unit,
    onAddGoal: () -> Unit,
    onEditGoal: (SavingsGoalEntity) -> Unit,
    onAdjustGoal: (SavingsGoalEntity, Boolean) -> Unit, // isDeposit
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
    onAddAsset: () -> Unit,
    onEditAsset: (AssetEntity) -> Unit,
    onDeleteAsset: (AssetEntity) -> Unit,
    onAddDebt: () -> Unit,
    onEditDebt: (DebtEntity) -> Unit,
    onPayDebt: (DebtEntity) -> Unit,
    onDeleteDebt: (DebtEntity) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    val masked = state.settings.privacyMode
    val wealth = DompetKuThemeExtras.wealth

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Mesin Kekayaan",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Bangun aset, capai target besar, dan lunasi utang lebih cepat",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        SegmentedPillBar(
            options = listOf("Tabungan", "Investasi", "Utang"),
            selectedIndex = subTab,
            onSelect = { subTab = it }
        )
        Spacer(Modifier.height(12.dp))

        when (subTab) {
            0 -> GoalsTabContent(
                goals = state.goals,
                masked = masked,
                onAddGoal = onAddGoal,
                onEditGoal = onEditGoal,
                onAdjustGoal = onAdjustGoal,
                onDeleteGoal = onDeleteGoal
            )
            1 -> InvestmentsTabContent(
                assets = state.assets,
                totalValue = state.snapshot.totalInvestments,
                totalCost = state.snapshot.investmentCost,
                masked = masked,
                onAddAsset = onAddAsset,
                onEditAsset = onEditAsset,
                onDeleteAsset = onDeleteAsset
            )
            else -> DebtsTabContent(
                debts = state.debts,
                strategy = debtStrategy,
                masked = masked,
                wealthIncomeColor = wealth.income,
                wealthExpenseColor = wealth.expense,
                onChangeStrategy = onChangeDebtStrategy,
                onAddDebt = onAddDebt,
                onEditDebt = onEditDebt,
                onPayDebt = onPayDebt,
                onDeleteDebt = onDeleteDebt
            )
        }
    }
}

@Composable
private fun GoalsTabContent(
    goals: List<SavingsGoalEntity>,
    masked: Boolean,
    onAddGoal: () -> Unit,
    onEditGoal: (SavingsGoalEntity) -> Unit,
    onAdjustGoal: (SavingsGoalEntity, Boolean) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Total Terkumpul", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.rupiah(goals.sumOf { it.savedAmount }, masked), style = MaterialTheme.typography.headlineSmall, color = wealth.income)
                }
                FilledTonalButton(onClick = onAddGoal) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Buat Goal")
                }
            }
        }
        if (goals.isEmpty()) {
            item {
                SectionCard {
                    EmptyPlaceholder(
                        icon = Icons.Rounded.Savings,
                        title = "Belum ada goal tabungan",
                        tip = "Tentukan target jelas seperti Dana Darurat, DP Rumah, atau Modal Bisnis."
                    )
                }
            }
        } else {
            items(goals, key = { it.id }) { goal ->
                val pct = if (goal.targetAmount > 0L) (goal.savedAmount.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f) else 0f
                val pctDisplay = pct * 100f
                val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0L)
                val accent = Color(goal.colorHex.toInt())

                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(goal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${Formatters.rupiah(goal.savedAmount, masked)} / ${Formatters.rupiah(goal.targetAmount, masked)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onEditGoal(goal) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit goal", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeleteGoal(goal) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Hapus goal", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { pct },
                        color = accent,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                    Spacer(Modifier.height(8.dp))
                    // Milestones 25 / 50 / 75 / 100
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(25, 50, 75, 100).forEach { m ->
                            val done = pctDisplay >= m
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (done) wealth.income.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(1.dp, if (done) wealth.income else Color.Transparent, RoundedCornerShape(8.dp))
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$m%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (done) wealth.income else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    // Safe Deadline & Monthly Savings Calculator (fixes division-by-zero / past-deadline bug)
                    val deadlineInfo = goal.deadlineEpochMillis?.let { dl ->
                        val daysLeft = Formatters.daysUntil(dl)
                        when {
                            remaining <= 0L -> "Target sudah tercapai! Selamat 🎉"
                            daysLeft <= 0 -> "Deadline terlewat (${Formatters.dateShort(dl)}). Perbarui target!"
                            else -> {
                                val monthsLeft = ceil(daysLeft / 30.0).toLong().coerceAtLeast(1L)
                                val perMonth = remaining / monthsLeft
                                "Target ${Formatters.dateShort(dl)} • Nabung ${Formatters.rupiahCompact(perMonth, masked)}/bln ($daysLeft hari lagi)"
                            }
                        }
                    }
                    if (deadlineInfo != null) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = deadlineInfo,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { onAdjustGoal(goal, true) }, modifier = Modifier.weight(1f)) {
                            Text("+ Setor")
                        }
                        OutlinedButton(onClick = { onAdjustGoal(goal, false) }, modifier = Modifier.weight(1f), enabled = goal.savedAmount > 0L) {
                            Text("- Tarik")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InvestmentsTabContent(
    assets: List<AssetEntity>,
    totalValue: Long,
    totalCost: Long,
    masked: Boolean,
    onAddAsset: () -> Unit,
    onEditAsset: (AssetEntity) -> Unit,
    onDeleteAsset: (AssetEntity) -> Unit
) {
    val wealth = DompetKuThemeExtras.wealth
    val profit = totalValue - totalCost
    val returnPct = if (totalCost > 0L) (profit.toDouble() / totalCost) * 100.0 else 0.0
    val byCategory = assets.groupBy { it.category }.mapValues { (_, list) -> list.sumOf { it.currentValue } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Total Nilai Portofolio", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.rupiah(totalValue, masked), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        if (totalCost > 0L) {
                            Text(
                                text = "Imbal hasil: ${Formatters.rupiahSigned(profit, profit >= 0, masked)} (${Formatters.percent(returnPct)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (profit >= 0) wealth.income else wealth.expense
                            )
                        }
                    }
                    FilledTonalButton(onClick = onAddAsset) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Aset")
                    }
                }
                if (byCategory.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    DonutBreakdownChart(data = byCategory, centerLabel = "Alokasi", masked = masked)
                }
            }
        }
        if (assets.isEmpty()) {
            item {
                SectionCard {
                    EmptyPlaceholder(
                        icon = Icons.Rounded.AutoGraph,
                        title = "Belum ada aset investasi",
                        tip = "Catat Reksa Dana, Saham, SBN, Emas, atau Deposito agar uang Anda bekerja untuk Anda."
                    )
                }
            }
        } else {
            items(assets, key = { it.id }) { asset ->
                val gain = asset.currentValue - asset.costBasis
                val gainPct = if (asset.costBasis > 0L) (gain.toDouble() / asset.costBasis) * 100.0 else 0.0
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${asset.category} • Modal ${Formatters.rupiahCompact(asset.costBasis, masked)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.rupiah(asset.currentValue, masked), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = (if (gain >= 0) "+" else "") + Formatters.percent(gainPct),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (gain >= 0) wealth.income else wealth.expense
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = { onEditAsset(asset) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit aset", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeleteAsset(asset) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Hapus aset", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtsTabContent(
    debts: List<DebtEntity>,
    strategy: String,
    masked: Boolean,
    wealthIncomeColor: Color,
    wealthExpenseColor: Color,
    onChangeStrategy: (String) -> Unit,
    onAddDebt: () -> Unit,
    onEditDebt: (DebtEntity) -> Unit,
    onPayDebt: (DebtEntity) -> Unit,
    onDeleteDebt: (DebtEntity) -> Unit
) {
    val sorted = remember(debts, strategy) {
        if (strategy == DebtStrategy.AVALANCHE) {
            debts.sortedWith(compareByDescending<DebtEntity> { it.annualInterestRate }.thenByDescending { it.remainingAmount })
        } else {
            debts.sortedBy { it.remainingAmount }
        }
    }
    val totalRemaining = debts.sumOf { it.remainingAmount }
    val totalMin = debts.sumOf { it.minimumMonthlyPayment }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 84.dp)
    ) {
        item {
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Total Sisa Utang", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.rupiah(totalRemaining, masked), style = MaterialTheme.typography.headlineMedium, color = if (totalRemaining == 0L) wealthIncomeColor else wealthExpenseColor)
                        Text("Cicilan minimum: ${Formatters.rupiah(totalMin, masked)}/bln", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = onAddDebt) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Utang")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = strategy == DebtStrategy.AVALANCHE,
                        onClick = { onChangeStrategy(DebtStrategy.AVALANCHE) },
                        label = { Text("Avalanche (Bunga Tertinggi)") }
                    )
                    FilterChip(
                        selected = strategy == DebtStrategy.SNOWBALL,
                        onClick = { onChangeStrategy(DebtStrategy.SNOWBALL) },
                        label = { Text("Snowball (Terkecil)") }
                    )
                }
            }
        }
        if (sorted.isEmpty()) {
            item {
                SectionCard {
                    EmptyPlaceholder(
                        icon = Icons.Rounded.CreditCardOff,
                        title = "Bebas utang!",
                        tip = "Tidak ada utang aktif. Alihkan surplus kas Anda langsung ke aset produktif."
                    )
                }
            }
        } else {
            items(sorted, key = { it.id }) { debt ->
                val isPriority = sorted.firstOrNull()?.id == debt.id && debt.remainingAmount > 0L
                val estMonths = WealthAnalytics.estimateDebtPayoffMonths(debt)
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(debt.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (isPriority) {
                                    Surface(shape = RoundedCornerShape(99.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(
                                            "PRIORITAS #1",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                "Bunga ${debt.annualInterestRate}%/thn • Cicilan ${Formatters.rupiahCompact(debt.minimumMonthlyPayment, masked)}/bln • JT tgl ${debt.dueDay}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = when {
                                    debt.remainingAmount <= 0L -> "Lunas! 🎉"
                                    estMonths != null -> "Estimasi lunas: ~$estMonths bulan lagi"
                                    else -> "Cicilan belum menutup bunga bulanan"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (debt.remainingAmount <= 0L) wealthIncomeColor else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(Formatters.rupiah(debt.remainingAmount, masked), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = wealthExpenseColor)
                        Row {
                            if (debt.remainingAmount > 0L) {
                                FilledTonalButton(onClick = { onPayDebt(debt) }) {
                                    Text("Bayar")
                                }
                            }
                            IconButton(onClick = { onEditDebt(debt) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit utang", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteDebt(debt) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus utang", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
