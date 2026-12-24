package com.example.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.business.BusinessCategories
import com.example.data.business.BusinessPaymentStatus
import com.example.data.business.BusinessProductEntity
import com.example.data.business.BusinessProfileEntity
import com.example.data.business.BusinessTxEntity
import com.example.data.business.BusinessTxType
import com.example.util.Formatters

@Composable
fun BusinessProfileDialog(
    current: BusinessProfileEntity,
    onDismiss: () -> Unit,
    onSave: (BusinessProfileEntity) -> Unit
) {
    var name by remember { mutableStateOf(current.businessName) }
    var owner by remember { mutableStateOf(current.ownerName) }
    var category by remember { mutableStateOf(current.category) }
    var capital by remember { mutableStateOf(current.openingCapital.takeIf { it > 0L }?.toString() ?: "") }
    var note by remember { mutableStateOf(current.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profil & Modal Awal Usaha") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Usaha / Toko") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = owner,
                    onValueChange = { owner = it },
                    label = { Text("Nama Pemilik") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Jenis Usaha", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(BusinessCategories.businessTypes) { t ->
                        FilterChip(
                            selected = category == t,
                            onClick = { category = t },
                            label = { Text(t) }
                        )
                    }
                }
                OutlinedTextField(
                    value = capital,
                    onValueChange = { capital = it.filter(Char::isDigit) },
                    label = { Text("Modal Awal Kas Usaha (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan Singkat (Opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        current.copy(
                            businessName = name.trim().ifBlank { "Usaha Saya" },
                            ownerName = owner.trim().ifBlank { "Wahyu" },
                            category = category,
                            openingCapital = Formatters.parseLongInput(capital),
                            note = note.trim()
                        )
                    )
                    onDismiss()
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessProductSheet(
    initial: BusinessProductEntity?,
    onDismiss: () -> Unit,
    onSave: (BusinessProductEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var sku by remember { mutableStateOf(initial?.sku ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Produk Utama") }
    var unit by remember { mutableStateOf(initial?.unit ?: "pcs") }
    var buyPrice by remember { mutableStateOf(initial?.buyPrice?.takeIf { it > 0L }?.toString() ?: "") }
    var sellPrice by remember { mutableStateOf(initial?.sellPrice?.takeIf { it > 0L }?.toString() ?: "") }
    var stockQty by remember { mutableStateOf(initial?.stockQty?.toString() ?: "0") }
    var minAlert by remember { mutableStateOf(initial?.minStockAlert?.toString() ?: "5") }

    val buyVal = Formatters.parseLongInput(buyPrice)
    val sellVal = Formatters.parseLongInput(sellPrice)
    val marginPerUnit = sellVal - buyVal
    val marginPct = if (sellVal > 0L) (marginPerUnit.toDouble() / sellVal) * 100.0 else 0.0

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .paddingHorizontalBottomSheet(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (initial == null) "Tambah Produk / Barang" else "Edit Produk",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Produk / Layanan *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("Kode SKU") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Kategori") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Text("Satuan", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(BusinessCategories.units) { u ->
                    FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = buyPrice,
                    onValueChange = { buyPrice = it.filter(Char::isDigit) },
                    label = { Text("Harga Modal / HPP") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sellPrice,
                    onValueChange = { sellPrice = it.filter(Char::isDigit) },
                    label = { Text("Harga Jual") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            if (sellVal > 0L) {
                Text(
                    text = if (marginPerUnit >= 0L) {
                        "Untung per $unit: ${Formatters.rupiah(marginPerUnit)} (${Formatters.percent(marginPct)})"
                    } else {
                        "PERINGATAN RUGI per $unit: ${Formatters.rupiah(marginPerUnit)}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (marginPerUnit >= 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = stockQty,
                    onValueChange = { stockQty = it.filter(Char::isDigit) },
                    label = { Text("Stok Saat Ini") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = minAlert,
                    onValueChange = { minAlert = it.filter(Char::isDigit) },
                    label = { Text("Batas Alert Stok") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    onSave(
                        BusinessProductEntity(
                            id = initial?.id ?: 0L,
                            name = name.trim(),
                            sku = sku.trim(),
                            category = category.trim().ifBlank { "Produk Utama" },
                            unit = unit,
                            buyPrice = buyVal,
                            sellPrice = sellVal,
                            stockQty = stockQty.toIntOrNull() ?: 0,
                            minStockAlert = minAlert.toIntOrNull() ?: 5
                        )
                    )
                    onDismiss()
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (initial == null) "Simpan Produk" else "Perbarui Produk")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessTransactionSheet(
    initialType: String,
    products: List<BusinessProductEntity>,
    onDismiss: () -> Unit,
    onSave: (BusinessTxEntity) -> Unit
) {
    var txType by remember { mutableStateOf(initialType) }
    var selectedProduct by remember { mutableStateOf<BusinessProductEntity?>(null) }
    var qtyText by remember { mutableStateOf("1") }
    var unitPriceText by remember { mutableStateOf("") }
    var unitCostText by remember { mutableStateOf("") }
    var totalOverrideText by remember { mutableStateOf("") }
    var category by remember {
        mutableStateOf(
            when (initialType) {
                BusinessTxType.SALE -> BusinessCategories.saleCategories.first()
                BusinessTxType.EXPENSE -> BusinessCategories.expenseCategories.first()
                BusinessTxType.PURCHASE_STOCK -> "Kulakan Stok"
                BusinessTxType.CAPITAL_IN -> "Tambah Modal"
                else -> "Tarik Untung (Prive)"
            }
        )
    }
    var partyName by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Tunai") }
    var isUnpaid by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    val qty = qtyText.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val unitSell = Formatters.parseLongInput(unitPriceText)
    val unitCost = Formatters.parseLongInput(unitCostText)
    val computedTotal = when {
        totalOverrideText.isNotBlank() -> Formatters.parseLongInput(totalOverrideText)
        txType == BusinessTxType.SALE -> unitSell * qty
        txType == BusinessTxType.PURCHASE_STOCK -> unitCost * qty
        else -> 0L
    }
    val estProfit = if (txType == BusinessTxType.SALE) computedTotal - (unitCost * qty) else 0L

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .paddingHorizontalBottomSheet(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Catat Transaksi Usaha", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            // Type selector
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val options = listOf(
                    BusinessTxType.SALE to "Penjualan",
                    BusinessTxType.PURCHASE_STOCK to "Kulakan Stok",
                    BusinessTxType.EXPENSE to "Beban Biaya",
                    BusinessTxType.CAPITAL_IN to "Modal Masuk",
                    BusinessTxType.OWNER_DRAW to "Prive / Tarik"
                )
                items(options) { (key, label) ->
                    FilterChip(
                        selected = txType == key,
                        onClick = {
                            txType = key
                            isUnpaid = false
                            category = when (key) {
                                BusinessTxType.SALE -> BusinessCategories.saleCategories.first()
                                BusinessTxType.EXPENSE -> BusinessCategories.expenseCategories.first()
                                BusinessTxType.PURCHASE_STOCK -> "Kulakan Stok"
                                BusinessTxType.CAPITAL_IN -> "Tambah Modal"
                                else -> "Tarik Untung (Prive)"
                            }
                        },
                        label = { Text(label) }
                    )
                }
            }

            // Product quick picker for Sale & Purchase Stock
            if ((txType == BusinessTxType.SALE || txType == BusinessTxType.PURCHASE_STOCK) && products.isNotEmpty()) {
                Text("Pilih Produk (Otomatis HPP & Stok)", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(products, key = { it.id }) { p ->
                        FilterChip(
                            selected = selectedProduct?.id == p.id,
                            onClick = {
                                selectedProduct = p
                                unitPriceText = p.sellPrice.toString()
                                unitCostText = p.buyPrice.toString()
                                totalOverrideText = ""
                            },
                            label = { Text("${p.name} (Stok ${p.stockQty})") }
                        )
                    }
                }
            }

            if (txType == BusinessTxType.SALE || txType == BusinessTxType.PURCHASE_STOCK) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit) },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.6f)
                    )
                    if (txType == BusinessTxType.SALE) {
                        OutlinedTextField(
                            value = unitPriceText,
                            onValueChange = {
                                unitPriceText = it.filter(Char::isDigit)
                                totalOverrideText = ""
                            },
                            label = { Text("Harga Jual/unit") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                    OutlinedTextField(
                        value = unitCostText,
                        onValueChange = {
                            unitCostText = it.filter(Char::isDigit)
                            if (txType == BusinessTxType.PURCHASE_STOCK) totalOverrideText = ""
                        },
                        label = { Text(if (txType == BusinessTxType.SALE) "Modal/unit" else "Harga Beli/unit") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }

            OutlinedTextField(
                value = totalOverrideText,
                onValueChange = { totalOverrideText = it.filter(Char::isDigit) },
                label = {
                    Text(
                        if (txType == BusinessTxType.SALE || txType == BusinessTxType.PURCHASE_STOCK) {
                            "Total Manual (Opsional • Otomatis: ${Formatters.rupiah(computedTotal)})"
                        } else {
                            "Nominal Total (Rp) *"
                        }
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (txType == BusinessTxType.SALE && computedTotal > 0L) {
                Text(
                    text = if (estProfit >= 0L) {
                        "Estimasi Laba Kotor: +${Formatters.rupiah(estProfit)}"
                    } else {
                        "Estimasi RUGI Kotor: ${Formatters.rupiah(estProfit)}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (estProfit >= 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            // Category chips for Sale / Expense
            if (txType == BusinessTxType.SALE || txType == BusinessTxType.EXPENSE) {
                val cats = if (txType == BusinessTxType.SALE) BusinessCategories.saleCategories else BusinessCategories.expenseCategories
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = partyName,
                    onValueChange = { partyName = it },
                    label = {
                        Text(
                            when (txType) {
                                BusinessTxType.SALE -> "Pelanggan (Opsional)"
                                BusinessTxType.PURCHASE_STOCK -> "Supplier (Opsional)"
                                else -> "Pihak Terkait"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Metode Pembayaran", style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(BusinessCategories.paymentMethods) { m ->
                    FilterChip(
                        selected = paymentMethod == m,
                        onClick = {
                            paymentMethod = m
                            if (m == "Tempo") isUnpaid = true
                        },
                        label = { Text(m) }
                    )
                }
            }

            if (txType == BusinessTxType.SALE || txType == BusinessTxType.PURCHASE_STOCK || txType == BusinessTxType.EXPENSE) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (txType == BusinessTxType.SALE) "Belum Dibayar (Catat sebagai Piutang)" else "Belum Lunas (Catat sebagai Hutang)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Nanti bisa ditandai Lunas 1 ketukan di tab Hutang/Piutang",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = isUnpaid, onCheckedChange = { isUnpaid = it })
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan (Opsional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val finalCostTotal = if (txType == BusinessTxType.SALE) unitCost * qty else 0L
                    onSave(
                        BusinessTxEntity(
                            type = txType,
                            productId = selectedProduct?.id,
                            productName = selectedProduct?.name ?: "",
                            quantity = qty,
                            unitSellPrice = unitSell,
                            unitCostPrice = unitCost,
                            totalAmount = computedTotal,
                            costTotal = finalCostTotal,
                            grossProfit = if (txType == BusinessTxType.SALE) computedTotal - finalCostTotal else 0L,
                            category = category,
                            partyName = partyName.trim(),
                            paymentMethod = paymentMethod,
                            paymentStatus = if (isUnpaid) BusinessPaymentStatus.UNPAID else BusinessPaymentStatus.PAID,
                            note = note.trim()
                        )
                    )
                    onDismiss()
                },
                enabled = computedTotal > 0L,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Transaksi Usaha")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun ConfirmBusinessResetDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset Semua Data Usaha?") },
        text = { Text("Seluruh produk, stok, transaksi jual/beli, dan catatan hutang/piutang usaha akan dihapus. Keuangan PRIBADI & semua tampilan tetap 100% AMAN.") },
        confirmButton = {
            Button(
                onClick = { onConfirm(); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Reset Usaha") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

private fun Modifier.paddingHorizontalBottomSheet(): Modifier =
    this.padding(horizontal = 20.dp)
