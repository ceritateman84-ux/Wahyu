package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AssetCategory
import com.example.data.model.AssetEntity
import com.example.data.model.ChallengeEntity
import com.example.data.model.DebtEntity
import com.example.data.model.RecurrenceFreq
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.ui.components.SegmentedPillBar
import com.example.util.Categories
import com.example.util.Formatters

private val PresetColors = listOf(
    0xFF0B6B4FL, 0xFF0E7C86L, 0xFF10B981L, 0xFFD4921EL,
    0xFF6366F1L, 0xFFD94343L, 0xFFEC4899L, 0xFF475569L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormSheet(
    wallets: List<WalletEntity>,
    initialTx: TransactionEntity? = null,
    initialTransferMode: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (type: String, amount: Long, category: String, walletId: Long, toWalletId: Long?, date: Long, note: String, recurringFreq: String?) -> Unit,
    onUpdate: (TransactionEntity) -> Unit,
    onDelete: (TransactionEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember {
        mutableStateOf(
            when {
                initialTx != null -> initialTx.type
                initialTransferMode -> TransactionType.TRANSFER
                else -> TransactionType.EXPENSE
            }
        )
    }
    var amountText by remember { mutableStateOf(initialTx?.amount?.toString() ?: "") }
    val catList = if (type == TransactionType.INCOME) Categories.income else Categories.expense
    var category by remember { mutableStateOf(initialTx?.category?.takeIf { it in catList } ?: catList.first()) }
    var walletId by remember { mutableLongStateOf(initialTx?.walletId ?: wallets.firstOrNull()?.id ?: 0L) }
    var toWalletId by remember {
        mutableLongStateOf(
            initialTx?.toWalletId ?: wallets.firstOrNull { it.id != walletId }?.id ?: wallets.firstOrNull()?.id ?: 0L
        )
    }
    var dateMillis by remember { mutableLongStateOf(initialTx?.dateEpochMillis ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(initialTx?.note ?: "") }
    var isRecurring by remember { mutableStateOf(false) }
    var freq by remember { mutableStateOf(RecurrenceFreq.MONTHLY) }
    var showDatePicker by remember { mutableStateOf(false) }

    val typeOptions = listOf(TransactionType.EXPENSE, TransactionType.INCOME, TransactionType.TRANSFER)
    val typeIdx = typeOptions.indexOf(type).coerceAtLeast(0)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (initialTx == null) "Catat Transaksi" else "Edit Transaksi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (initialTx != null) {
                    IconButton(onClick = { onDelete(initialTx); onDismiss() }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Hapus transaksi", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            SegmentedPillBar(
                options = listOf("Keluar", "Masuk", "Transfer"),
                selectedIndex = typeIdx,
                onSelect = { idx ->
                    val newType = typeOptions[idx]
                    type = newType
                    if (newType == TransactionType.INCOME && category !in Categories.income) category = Categories.income.first()
                    if (newType == TransactionType.EXPENSE && category !in Categories.expense) category = Categories.expense.first()
                }
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter(Char::isDigit) },
                label = { Text("Jumlah (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Wallet selector
            Text(if (type == TransactionType.TRANSFER) "Dari Kantong" else "Kantong", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(wallets) { w ->
                    FilterChip(
                        selected = walletId == w.id,
                        onClick = {
                            walletId = w.id
                            if (toWalletId == w.id) {
                                toWalletId = wallets.firstOrNull { it.id != w.id }?.id ?: w.id
                            }
                        },
                        label = { Text(w.name) }
                    )
                }
            }

            if (type == TransactionType.TRANSFER) {
                Text("Ke Kantong", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(wallets.filter { it.id != walletId }) { w ->
                        FilterChip(
                            selected = toWalletId == w.id,
                            onClick = { toWalletId = w.id },
                            label = { Text(w.name) }
                        )
                    }
                }
            } else {
                Text("Kategori", style = MaterialTheme.typography.labelMedium)
                val currentCats = if (type == TransactionType.INCOME) Categories.income else Categories.expense
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(currentCats) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tanggal: ${Formatters.dateShort(dateMillis)}", style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ubah")
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan (opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (initialTx == null && type != TransactionType.TRANSFER) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isRecurring, onCheckedChange = { isRecurring = it })
                    Text("Jadikan Transaksi Berulang Otomatis", style = MaterialTheme.typography.bodyMedium)
                }
                if (isRecurring) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(RecurrenceFreq.DAILY, RecurrenceFreq.WEEKLY, RecurrenceFreq.MONTHLY).forEach { f ->
                            FilterChip(selected = freq == f, onClick = { freq = f }, label = { Text(RecurrenceFreq.label(f)) })
                        }
                    }
                }
            }

            val parsedAmount = Formatters.parseLongInput(amountText)
            val validTransfer = type != TransactionType.TRANSFER || (wallets.size >= 2 && toWalletId != walletId)
            Button(
                onClick = {
                    val finalCat = if (type == TransactionType.TRANSFER) "Transfer" else category
                    if (initialTx == null) {
                        onSave(type, parsedAmount, finalCat, walletId, if (type == TransactionType.TRANSFER) toWalletId else null, dateMillis, note, if (isRecurring && type != TransactionType.TRANSFER) freq else null)
                    } else {
                        onUpdate(
                            initialTx.copy(
                                type = type,
                                amount = parsedAmount,
                                category = finalCat,
                                walletId = walletId,
                                toWalletId = if (type == TransactionType.TRANSFER) toWalletId else null,
                                dateEpochMillis = dateMillis,
                                note = note.trim()
                            )
                        )
                    }
                    onDismiss()
                },
                enabled = parsedAmount > 0L && walletId != 0L && validTransfer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (initialTx == null) "Simpan" else "Perbarui")
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = it }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
        ) { DatePicker(state = pickerState) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletFormSheet(
    initialWallet: WalletEntity? = null,
    onDismiss: () -> Unit,
    onSave: (WalletEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialWallet?.name ?: "") }
    var type by remember { mutableStateOf(initialWallet?.type ?: WalletType.BANK) }
    var balanceText by remember { mutableStateOf(initialWallet?.balance?.toString() ?: "0") }
    var colorHex by remember { mutableLongStateOf(initialWallet?.colorHex ?: PresetColors.first()) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (initialWallet == null) "Kantong Baru" else "Edit Kantong", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kantong (mis. BCA, GoPay)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = balanceText, onValueChange = { balanceText = it.filter { c -> c.isDigit() || c == '-' } }, label = { Text("Saldo (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            Text("Tipe", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(WalletType.all) { t ->
                    FilterChip(selected = type == t, onClick = { type = t }, label = { Text(WalletType.label(t)) })
                }
            }
            Text("Warna", style = MaterialTheme.typography.labelMedium)
            ColorPickerRow(selected = colorHex, onSelect = { colorHex = it })
            Button(
                onClick = {
                    val bal = balanceText.toLongOrNull() ?: 0L
                    onSave(
                        initialWallet?.copy(name = name.trim(), type = type, balance = bal, colorHex = colorHex)
                            ?: WalletEntity(name = name.trim(), type = type, balance = bal, colorHex = colorHex)
                    )
                    onDismiss()
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Simpan Kantong") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalFormSheet(
    initialGoal: SavingsGoalEntity? = null,
    onDismiss: () -> Unit,
    onSave: (SavingsGoalEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialGoal?.name ?: "") }
    var targetText by remember { mutableStateOf(initialGoal?.targetAmount?.toString() ?: "") }
    var savedText by remember { mutableStateOf(initialGoal?.savedAmount?.toString() ?: "0") }
    var deadline by remember { mutableStateOf(initialGoal?.deadlineEpochMillis) }
    var colorHex by remember { mutableLongStateOf(initialGoal?.colorHex ?: PresetColors.first()) }
    var showDatePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (initialGoal == null) "Buat Goal Tabungan" else "Edit Goal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Goal (mis. Dana Darurat)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = targetText, onValueChange = { targetText = it.filter(Char::isDigit) }, label = { Text("Target (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = savedText, onValueChange = { savedText = it.filter(Char::isDigit) }, label = { Text("Saldo Saat Ini (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(deadline?.let { "Deadline: ${Formatters.dateShort(it)}" } ?: "Tanpa deadline", style = MaterialTheme.typography.bodyMedium)
                Row {
                    if (deadline != null) TextButton(onClick = { deadline = null }) { Text("Hapus") }
                    OutlinedButton(onClick = { showDatePicker = true }) { Text("Pilih Tanggal") }
                }
            }
            ColorPickerRow(selected = colorHex, onSelect = { colorHex = it })
            val target = Formatters.parseLongInput(targetText)
            Button(
                onClick = {
                    val saved = Formatters.parseLongInput(savedText)
                    onSave(
                        initialGoal?.copy(name = name.trim(), targetAmount = target, savedAmount = saved, deadlineEpochMillis = deadline, colorHex = colorHex)
                            ?: SavingsGoalEntity(name = name.trim(), targetAmount = target, savedAmount = saved, deadlineEpochMillis = deadline, colorHex = colorHex)
                    )
                    onDismiss()
                },
                enabled = name.isNotBlank() && target > 0L,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Simpan Goal") }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = deadline ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    deadline = pickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
fun GoalAdjustDialog(
    goal: SavingsGoalEntity,
    isDeposit: Boolean,
    wallets: List<WalletEntity>,
    onDismiss: () -> Unit,
    onConfirm: (delta: Long, linkedWalletId: Long?) -> Unit
) {
    var amountText by remember { mutableStateOf("250000") }
    var syncWallet by remember { mutableStateOf(false) }
    var selectedWalletId by remember { mutableLongStateOf(wallets.firstOrNull()?.id ?: 0L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isDeposit) "Setor ke ${goal.name}" else "Tarik dari ${goal.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter(Char::isDigit) },
                    label = { Text("Jumlah (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (wallets.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = syncWallet, onCheckedChange = { syncWallet = it })
                        Text(if (isDeposit) "Potong saldo kantong" else "Kembalikan ke kantong", style = MaterialTheme.typography.bodySmall)
                    }
                    if (syncWallet) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(wallets) { w ->
                                FilterChip(selected = selectedWalletId == w.id, onClick = { selectedWalletId = w.id }, label = { Text(w.name) })
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val amt = Formatters.parseLongInput(amountText)
            Button(
                onClick = {
                    onConfirm(if (isDeposit) amt else -amt, if (syncWallet && selectedWalletId != 0L) selectedWalletId else null)
                    onDismiss()
                },
                enabled = amt > 0L
            ) { Text("Konfirmasi") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetFormSheet(
    initialAsset: AssetEntity? = null,
    onDismiss: () -> Unit,
    onSave: (AssetEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialAsset?.name ?: "") }
    var category by remember { mutableStateOf(initialAsset?.category ?: AssetCategory.MUTUAL_FUND) }
    var costText by remember { mutableStateOf(initialAsset?.costBasis?.toString() ?: "") }
    var valText by remember { mutableStateOf(initialAsset?.currentValue?.toString() ?: "") }
    var note by remember { mutableStateOf(initialAsset?.note ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (initialAsset == null) "Tambah Aset Investasi" else "Edit Aset", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Aset (mis. RD Indeks LQ45)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AssetCategory.all) { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                }
            }
            OutlinedTextField(value = costText, onValueChange = { costText = it.filter(Char::isDigit) }, label = { Text("Total Modal / Beli (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = valText, onValueChange = { valText = it.filter(Char::isDigit) }, label = { Text("Nilai Pasar Saat Ini (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            val cur = Formatters.parseLongInput(valText)
            Button(
                onClick = {
                    val cost = Formatters.parseLongInput(costText)
                    onSave(
                        initialAsset?.copy(name = name.trim(), category = category, costBasis = cost, currentValue = cur, note = note.trim())
                            ?: AssetEntity(name = name.trim(), category = category, costBasis = cost, currentValue = cur, note = note.trim())
                    )
                    onDismiss()
                },
                enabled = name.isNotBlank() && cur > 0L,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Simpan Aset") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtFormSheet(
    initialDebt: DebtEntity? = null,
    onDismiss: () -> Unit,
    onSave: (DebtEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialDebt?.name ?: "") }
    var remainingText by remember { mutableStateOf(initialDebt?.remainingAmount?.toString() ?: "") }
    var rateText by remember { mutableStateOf(initialDebt?.annualInterestRate?.toString() ?: "0") }
    var minPayText by remember { mutableStateOf(initialDebt?.minimumMonthlyPayment?.toString() ?: "") }
    var dueDayText by remember { mutableStateOf(initialDebt?.dueDay?.toString() ?: "10") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (initialDebt == null) "Catat Utang / Cicilan" else "Edit Utang", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Utang (mis. KPR, PayLater)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = remainingText, onValueChange = { remainingText = it.filter(Char::isDigit) }, label = { Text("Sisa Pokok Utang (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = rateText, onValueChange = { rateText = it }, label = { Text("Bunga %/thn") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = dueDayText, onValueChange = { dueDayText = it.filter(Char::isDigit) }, label = { Text("Tgl JT (1-31)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = minPayText, onValueChange = { minPayText = it.filter(Char::isDigit) }, label = { Text("Cicilan / Bulan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            val rem = Formatters.parseLongInput(remainingText)
            Button(
                onClick = {
                    val rate = Formatters.parseDoubleInput(rateText)
                    val minPay = Formatters.parseLongInput(minPayText)
                    val dueDay = Formatters.parseLongInput(dueDayText).toInt().coerceIn(1, 31)
                    onSave(
                        initialDebt?.copy(name = name.trim(), remainingAmount = rem, annualInterestRate = rate, minimumMonthlyPayment = minPay, dueDay = dueDay)
                            ?: DebtEntity(name = name.trim(), remainingAmount = rem, annualInterestRate = rate, minimumMonthlyPayment = minPay, dueDay = dueDay)
                    )
                    onDismiss()
                },
                enabled = name.isNotBlank() && rem > 0L,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Simpan Utang") }
        }
    }
}

@Composable
fun PayDebtDialog(
    debt: DebtEntity,
    wallets: List<WalletEntity>,
    onDismiss: () -> Unit,
    onConfirm: (amount: Long, walletId: Long?) -> Unit
) {
    var amountText by remember { mutableStateOf(debt.minimumMonthlyPayment.takeIf { it > 0 }?.toString() ?: debt.remainingAmount.toString()) }
    var syncWallet by remember { mutableStateOf(true) }
    var selectedWalletId by remember { mutableLongStateOf(wallets.firstOrNull()?.id ?: 0L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bayar ${debt.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = amountText, onValueChange = { amountText = it.filter(Char::isDigit) }, label = { Text("Nominal Bayar (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                if (wallets.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = syncWallet, onCheckedChange = { syncWallet = it })
                        Text("Potong saldo kantong & catat transaksi", style = MaterialTheme.typography.bodySmall)
                    }
                    if (syncWallet) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(wallets) { w ->
                                FilterChip(selected = selectedWalletId == w.id, onClick = { selectedWalletId = w.id }, label = { Text(w.name) })
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val amt = Formatters.parseLongInput(amountText)
            Button(
                onClick = {
                    onConfirm(amt, if (syncWallet && selectedWalletId != 0L) selectedWalletId else null)
                    onDismiss()
                },
                enabled = amt > 0L
            ) { Text("Bayar Sekarang") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun BudgetDialog(
    onDismiss: () -> Unit,
    onSave: (category: String, limit: Long) -> Unit
) {
    var category by remember { mutableStateOf(Categories.expense.first()) }
    var limitText by remember { mutableStateOf("1500000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur Anggaran Bulanan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(Categories.allBudgetable) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(value = limitText, onValueChange = { limitText = it.filter(Char::isDigit) }, label = { Text("Batas Anggaran (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            val amt = Formatters.parseLongInput(limitText)
            Button(onClick = { onSave(category, amt); onDismiss() }, enabled = amt > 0L) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun ChallengeDialog(
    onDismiss: () -> Unit,
    onSave: (ChallengeEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var daysText by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tantangan Kaya Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Tantangan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Deskripsi Singkat") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = daysText, onValueChange = { daysText = it.filter(Char::isDigit) }, label = { Text("Target Hari") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            val d = Formatters.parseLongInput(daysText).toInt().coerceIn(1, 365)
            Button(
                onClick = {
                    onSave(ChallengeEntity(title = title.trim(), description = desc.trim().ifBlank { "Kebiasaan membangun kekayaan." }, targetDays = d))
                    onDismiss()
                },
                enabled = title.isNotBlank()
            ) { Text("Buat") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun EditNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Nama Pengguna") },
        text = {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        },
        confirmButton = { Button(onClick = { onSave(name); onDismiss() }, enabled = name.isNotBlank()) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun ConfirmResetDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset Semua Data?") },
        text = { Text("Semua transaksi, kantong, target tabungan, investasi, utang, dan anggaran akan dihapus. Koleksi tampilan & progres iklan Anda TETAP TERSIMPAN permanen.") },
        confirmButton = {
            Button(
                onClick = { onConfirm(); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Reset") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun ColorPickerRow(selected: Long, onSelect: (Long) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(PresetColors) { hex ->
            val isSelected = selected == hex
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(hex.toInt()))
                    .border(if (isSelected) 3.dp else 0.dp, if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
