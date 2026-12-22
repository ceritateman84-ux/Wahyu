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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.data.model.RecurrenceFreq
import com.example.data.model.RecurringRuleEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.ui.components.EmptyPlaceholder
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.TransactionRowItem
import com.example.ui.components.walletIcon
import com.example.ui.theme.DompetKuThemeExtras
import com.example.util.Formatters
import com.example.viewmodel.DompetKuUiState

@Composable
fun MoneyScreen(
    state: DompetKuUiState,
    onAddTransaction: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onToggleRecurring: (RecurringRuleEntity) -> Unit,
    onDeleteRecurring: (RecurringRuleEntity) -> Unit,
    onAddWallet: () -> Unit,
    onEditWallet: (WalletEntity) -> Unit,
    onDeleteWallet: (WalletEntity) -> Unit,
    onTransfer: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("all") }
    var selectedMonth by remember { mutableStateOf("all") }

    val walletMap = state.wallets.associateBy { it.id }
    val masked = state.settings.privacyMode
    val wealth = DompetKuThemeExtras.wealth

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Uang & Kantong",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Catat transaksi, rutinitas & multi-kantong bebas salah hitung",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        SegmentedPillBar(
            options = listOf("Transaksi", "Berulang", "Kantong"),
            selectedIndex = subTab,
            onSelect = { subTab = it }
        )
        Spacer(Modifier.height(12.dp))

        when (subTab) {
            0 -> {
                val filtered = remember(state.transactions, searchQuery, selectedType, selectedMonth) {
                    state.transactions.filter { tx ->
                        val matchType = selectedType == "all" || tx.type == selectedType
                        val matchMonth = selectedMonth == "all" || Formatters.monthKey(tx.dateEpochMillis) == selectedMonth
                        val q = searchQuery.trim().lowercase()
                        val matchQuery = q.isEmpty() || tx.category.lowercase().contains(q) || tx.note.lowercase().contains(q)
                        matchType && matchMonth && matchQuery
                    }
                }
                val filteredIncome = filtered.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val filteredExpense = filtered.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari catatan atau kategori...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedType == "all",
                                    onClick = { selectedType = "all" },
                                    label = { Text("Semua") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedType == TransactionType.EXPENSE,
                                    onClick = { selectedType = TransactionType.EXPENSE },
                                    label = { Text("Pengeluaran") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedType == TransactionType.INCOME,
                                    onClick = { selectedType = TransactionType.INCOME },
                                    label = { Text("Pemasukan") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = selectedType == TransactionType.TRANSFER,
                                    onClick = { selectedType = TransactionType.TRANSFER },
                                    label = { Text("Transfer") }
                                )
                            }
                        }
                    }
                    if (state.availableMonths.size > 1) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedMonth == "all",
                                        onClick = { selectedMonth = "all" },
                                        label = { Text("Semua Bulan") }
                                    )
                                }
                                items(state.availableMonths) { mk ->
                                    FilterChip(
                                        selected = selectedMonth == mk,
                                        onClick = { selectedMonth = mk },
                                        label = { Text(Formatters.monthLabel(mk)) }
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SectionCard(modifier = Modifier.weight(1f)) {
                                Text("Masuk", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.rupiahCompact(filteredIncome, masked), style = MaterialTheme.typography.titleMedium, color = wealth.income, fontWeight = FontWeight.Bold)
                            }
                            SectionCard(modifier = Modifier.weight(1f)) {
                                Text("Keluar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.rupiahCompact(filteredExpense, masked), style = MaterialTheme.typography.titleMedium, color = wealth.expense, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    item {
                        SectionCard {
                            if (filtered.isEmpty()) {
                                EmptyPlaceholder(
                                    icon = Icons.Rounded.ReceiptLong,
                                    title = "Tidak ada transaksi ditemukan",
                                    tip = "Ubah filter atau tekan tombol + untuk menambahkan transaksi baru.",
                                    action = {
                                        FilledTonalButton(onClick = onAddTransaction) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Catat Transaksi")
                                        }
                                    }
                                )
                            } else {
                                filtered.forEachIndexed { idx, tx ->
                                    TransactionRowItem(
                                        tx = tx,
                                        walletMap = walletMap,
                                        masked = masked,
                                        onClick = { onEditTransaction(tx) }
                                    )
                                    if (idx != filtered.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    if (state.recurringRules.isEmpty()) {
                        item {
                            SectionCard {
                                EmptyPlaceholder(
                                    icon = Icons.Rounded.Repeat,
                                    title = "Belum ada transaksi berulang",
                                    tip = "Aktifkan opsi 'Jadikan Berulang' saat menambah gaji, sewa kos, listrik, atau auto-invest bulanan.",
                                    action = {
                                        FilledTonalButton(onClick = onAddTransaction) {
                                            Text("Tambah Jadwal")
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        items(state.recurringRules, key = { it.id }) { rule ->
                            SectionCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rule.note.ifBlank { rule.category },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${RecurrenceFreq.label(rule.frequency)} • ${Formatters.rupiah(rule.amount, masked)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (rule.type == TransactionType.INCOME) wealth.income else wealth.expense
                                        )
                                        Text(
                                            text = "Jadwal berikutnya: ${Formatters.dateShort(rule.nextDueEpochMillis)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = rule.active,
                                        onCheckedChange = { onToggleRecurring(rule) }
                                    )
                                    IconButton(onClick = { onDeleteRecurring(rule) }) {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            contentDescription = "Hapus jadwal",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onAddWallet,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Kantong Baru")
                            }
                            OutlinedButton(
                                onClick = onTransfer,
                                enabled = state.wallets.size >= 2,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Transfer")
                            }
                        }
                    }
                    if (state.wallets.isEmpty()) {
                        item {
                            SectionCard {
                                EmptyPlaceholder(
                                    icon = Icons.Rounded.AccountBalanceWallet,
                                    title = "Belum ada kantong",
                                    tip = "Buat kantong seperti Tunai, BCA, GoPay, atau RDN Investasi."
                                )
                            }
                        }
                    } else {
                        items(state.wallets, key = { it.id }) { wallet ->
                            val bg = Color(wallet.colorHex.toInt())
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Brush.linearGradient(listOf(bg, bg.copy(alpha = 0.8f))))
                                    .clickable { onEditWallet(wallet) }
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = walletIcon(wallet.type),
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = wallet.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = WalletType.label(wallet.type),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.82f)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = Formatters.rupiah(wallet.balance, masked),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White
                                        )
                                    }
                                    Column {
                                        IconButton(onClick = { onEditWallet(wallet) }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit kantong", tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                        if (state.wallets.size > 1) {
                                            IconButton(onClick = { onDeleteWallet(wallet) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus kantong", tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
