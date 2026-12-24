package com.example.data.business

import androidx.room.withTransaction
import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow

class BusinessRepository(private val db: BusinessDatabase) {
    private val dao = db.dao()

    val profile: Flow<BusinessProfileEntity?> = dao.observeProfile()
    val products: Flow<List<BusinessProductEntity>> = dao.observeProducts()
    val transactions: Flow<List<BusinessTxEntity>> = dao.observeTransactions()

    suspend fun ensureDefaultProfile() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(BusinessProfileEntity())
        }
    }

    suspend fun saveProfile(profile: BusinessProfileEntity) {
        dao.upsertProfile(profile.copy(id = 1))
    }

    suspend fun saveProduct(product: BusinessProductEntity): Long {
        val updated = product.copy(updatedAtMillis = System.currentTimeMillis())
        return if (product.id == 0L) {
            dao.insertProduct(updated)
        } else {
            dao.updateProduct(updated)
            product.id
        }
    }

    suspend fun deleteProduct(product: BusinessProductEntity) {
        dao.deleteProduct(product)
    }

    suspend fun adjustProductStock(product: BusinessProductEntity, deltaQty: Int) {
        val next = (product.stockQty + deltaQty).coerceAtLeast(0)
        dao.updateProduct(product.copy(stockQty = next, updatedAtMillis = System.currentTimeMillis()))
    }

    /**
     * Mencatat transaksi usaha + menyesuaikan stok & snapshot HPP otomatis dalam satu transaksi atomik.
     */
    suspend fun recordTransaction(tx: BusinessTxEntity) {
        db.withTransaction {
            val product = tx.productId?.let { dao.getProductById(it) }
            val qty = tx.quantity.coerceAtLeast(1)

            val finalTx = if (tx.type == BusinessTxType.SALE) {
                val costPerUnit = if (tx.unitCostPrice > 0L) tx.unitCostPrice else (product?.buyPrice ?: 0L)
                val totalCost = if (product != null || tx.unitCostPrice > 0L) costPerUnit * qty else tx.costTotal
                val profit = tx.totalAmount - totalCost
                tx.copy(
                    productName = tx.productName.ifBlank { product?.name ?: "" },
                    unitCostPrice = costPerUnit,
                    costTotal = totalCost,
                    grossProfit = profit
                )
            } else {
                tx.copy(
                    productName = tx.productName.ifBlank { product?.name ?: "" }
                )
            }

            dao.insertTransaction(finalTx)

            if (product != null) {
                when (finalTx.type) {
                    BusinessTxType.SALE -> {
                        val nextQty = (product.stockQty - qty).coerceAtLeast(0)
                        dao.updateProduct(product.copy(stockQty = nextQty, updatedAtMillis = System.currentTimeMillis()))
                    }
                    BusinessTxType.PURCHASE_STOCK -> {
                        val nextQty = product.stockQty + qty
                        val nextBuy = if (finalTx.unitCostPrice > 0L) finalTx.unitCostPrice else product.buyPrice
                        dao.updateProduct(
                            product.copy(
                                stockQty = nextQty,
                                buyPrice = nextBuy,
                                updatedAtMillis = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
        }
    }

    suspend fun markTransactionPaid(tx: BusinessTxEntity) {
        dao.updateTransaction(tx.copy(paymentStatus = BusinessPaymentStatus.PAID))
    }

    suspend fun deleteTransaction(tx: BusinessTxEntity) {
        db.withTransaction {
            val product = tx.productId?.let { dao.getProductById(it) }
            if (product != null) {
                when (tx.type) {
                    BusinessTxType.SALE -> dao.updateProduct(
                        product.copy(stockQty = product.stockQty + tx.quantity.coerceAtLeast(1))
                    )
                    BusinessTxType.PURCHASE_STOCK -> dao.updateProduct(
                        product.copy(stockQty = (product.stockQty - tx.quantity.coerceAtLeast(1)).coerceAtLeast(0))
                    )
                }
            }
            dao.deleteTransaction(tx)
        }
    }

    suspend fun loadSampleBusinessData() {
        db.withTransaction {
            dao.upsertProfile(
                BusinessProfileEntity(
                    id = 1,
                    businessName = "Kedai & Toko Wahyu",
                    category = "Kuliner / F&B",
                    ownerName = "Wahyu",
                    openingCapital = 5_000_000L,
                    note = "Contoh pembukuan usaha siap diedit atau direset."
                )
            )
            dao.clearTransactions()
            dao.clearProducts()

            val p1 = dao.insertProduct(BusinessProductEntity(name = "Kopi Susu Gula Aren", sku = "KP-01", category = "Minuman", unit = "porsi", buyPrice = 8_000L, sellPrice = 18_000L, stockQty = 45, minStockAlert = 10))
            val p2 = dao.insertProduct(BusinessProductEntity(name = "Matcha Latte", sku = "KP-02", category = "Minuman", unit = "porsi", buyPrice = 10_000L, sellPrice = 22_000L, stockQty = 28, minStockAlert = 8))
            val p3 = dao.insertProduct(BusinessProductEntity(name = "Croissant Butter", sku = "SN-01", category = "Snack", unit = "pcs", buyPrice = 12_000L, sellPrice = 25_000L, stockQty = 4, minStockAlert = 6))
            val p4 = dao.insertProduct(BusinessProductEntity(name = "Biji Kopi 250g", sku = "BN-01", category = "Kemasan", unit = "paket", buyPrice = 42_000L, sellPrice = 75_000L, stockQty = 14, minStockAlert = 5))

            val now = System.currentTimeMillis()
            val day = 86_400_000L
            val samples = listOf(
                BusinessTxEntity(type = BusinessTxType.PURCHASE_STOCK, productId = p1, productName = "Kopi Susu Gula Aren", quantity = 30, unitCostPrice = 8_000L, totalAmount = 240_000L, category = "Kulakan Stok", partyName = "Supplier Kopi Jaya", paymentMethod = "Transfer", dateEpochMillis = now - 5 * day),
                BusinessTxEntity(type = BusinessTxType.SALE, productId = p1, productName = "Kopi Susu Gula Aren", quantity = 14, unitSellPrice = 18_000L, unitCostPrice = 8_000L, totalAmount = 252_000L, costTotal = 112_000L, grossProfit = 140_000L, category = "Penjualan Langsung", partyName = "Pelanggan Walk-in", paymentMethod = "QRIS", dateEpochMillis = now - 4 * day),
                BusinessTxEntity(type = BusinessTxType.EXPENSE, totalAmount = 350_000L, category = "Listrik / Air / WiFi", partyName = "PLN & WiFi", paymentMethod = "Transfer", note = "Tagihan bulan ini", dateEpochMillis = now - 3 * day),
                BusinessTxEntity(type = BusinessTxType.SALE, productId = p2, productName = "Matcha Latte", quantity = 10, unitSellPrice = 22_000L, unitCostPrice = 10_000L, totalAmount = 220_000L, costTotal = 100_000L, grossProfit = 120_000L, category = "Order Online", partyName = "Rina & Tim", paymentMethod = "Transfer", dateEpochMillis = now - 2 * day),
                BusinessTxEntity(type = BusinessTxType.SALE, productId = p4, productName = "Biji Kopi 250g", quantity = 6, unitSellPrice = 75_000L, unitCostPrice = 42_000L, totalAmount = 450_000L, costTotal = 252_000L, grossProfit = 198_000L, category = "Grosir", partyName = "Warung Pak Budi", paymentMethod = "Tempo", paymentStatus = BusinessPaymentStatus.UNPAID, note = "Jatuh tempo minggu depan", dateEpochMillis = now - 1 * day),
                BusinessTxEntity(type = BusinessTxType.SALE, productId = p3, productName = "Croissant Butter", quantity = 8, unitSellPrice = 25_000L, unitCostPrice = 12_000L, totalAmount = 200_000L, costTotal = 96_000L, grossProfit = 104_000L, category = "Penjualan Langsung", partyName = "Pelanggan Sore", paymentMethod = "Tunai", dateEpochMillis = now),
                BusinessTxEntity(type = BusinessTxType.EXPENSE, totalAmount = 120_000L, category = "Bahan Baku / Packing", partyName = "Toko Kemasan", paymentMethod = "Tunai", note = "Cup & sedotan", dateEpochMillis = now),
                BusinessTxEntity(type = BusinessTxType.PURCHASE_STOCK, productId = p3, productName = "Croissant Butter", quantity = 10, unitCostPrice = 12_000L, totalAmount = 120_000L, category = "Kulakan Stok", partyName = "Bakery Mitra", paymentMethod = "Tempo", paymentStatus = BusinessPaymentStatus.UNPAID, note = "Bayar akhir pekan", dateEpochMillis = now)
            )
            samples.forEach { dao.insertTransaction(it) }
        }
    }

    suspend fun resetBusinessData() {
        db.withTransaction {
            dao.clearTransactions()
            dao.clearProducts()
            dao.upsertProfile(BusinessProfileEntity())
        }
    }

    suspend fun exportBusinessCsv(): String {
        val txs = dao.getTransactionsOnce()
        val sb = StringBuilder()
        sb.appendLine("Tanggal,Tipe,Produk,Qty,Harga Satuan,Total,HPP/Modal,Laba Kotor,Kategori,Pelanggan/Supplier,Metode,Status,Catatan")
        txs.forEach { tx ->
            val typeLabel = when (tx.type) {
                BusinessTxType.SALE -> "Penjualan"
                BusinessTxType.PURCHASE_STOCK -> "Kulakan Stok"
                BusinessTxType.EXPENSE -> "Beban Operasional"
                BusinessTxType.CAPITAL_IN -> "Modal Masuk"
                BusinessTxType.OWNER_DRAW -> "Prive/Tarik Untung"
                else -> tx.type
            }
            val safeNote = tx.note.replace(",", ";").replace("\n", " ")
            val safeName = tx.productName.replace(",", ";")
            val safeParty = tx.partyName.replace(",", ";")
            sb.appendLine(
                "${Formatters.dateShort(tx.dateEpochMillis)},$typeLabel,$safeName,${tx.quantity},${tx.unitSellPrice},${tx.totalAmount},${tx.costTotal},${tx.grossProfit},${tx.category},$safeParty,${tx.paymentMethod},${tx.paymentStatus},$safeNote"
            )
        }
        return sb.toString()
    }
}
