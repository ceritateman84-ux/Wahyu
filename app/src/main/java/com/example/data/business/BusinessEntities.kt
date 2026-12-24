package com.example.data.business

import androidx.room.Entity
import androidx.room.PrimaryKey

object BusinessTxType {
    const val SALE = "sale"                   // Penjualan (omzet + HPP otomatis!)
    const val PURCHASE_STOCK = "purchase_stock" // Kulakan / Restok barang
    const val EXPENSE = "expense"             // Biaya operasional (sewa, listrik, gaji, ongkir, dll)
    const val CAPITAL_IN = "capital_in"       // Tambah modal usaha
    const val OWNER_DRAW = "owner_draw"       // Prive / tarik untung pribadi
}

object BusinessPaymentStatus {
    const val PAID = "paid"
    const val UNPAID = "unpaid" // Piutang pelanggan (untuk sale) atau Hutang supplier (untuk kulakan/beban)
}

@Entity(tableName = "business_profile")
data class BusinessProfileEntity(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "Usaha Saya",
    val category: String = "Toko / Retail",
    val ownerName: String = "Wahyu",
    val openingCapital: Long = 0L,
    val note: String = ""
)

@Entity(tableName = "business_products")
data class BusinessProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val sku: String = "",
    val category: String = "Produk Utama",
    val unit: String = "pcs",
    val buyPrice: Long = 0L,     // Harga modal / HPP per unit
    val sellPrice: Long = 0L,    // Harga jual per unit
    val stockQty: Int = 0,
    val minStockAlert: Int = 5,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "business_transactions")
data class BusinessTxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,                    // BusinessTxType.*
    val productId: Long? = null,         // Referensi produk (jika jual / kulakan produk terdaftar)
    val productName: String = "",
    val quantity: Int = 1,
    val unitSellPrice: Long = 0L,
    val unitCostPrice: Long = 0L,        // Snapshot HPP saat transaksi terjadi
    val totalAmount: Long,               // Total uang masuk/keluar transaksi
    val costTotal: Long = 0L,            // Total HPP untuk transaksi penjualan
    val grossProfit: Long = 0L,          // totalAmount - costTotal untuk penjualan
    val category: String = "Penjualan",
    val partyName: String = "",          // Nama pelanggan / supplier
    val paymentMethod: String = "Tunai", // Tunai, Transfer, QRIS, Tempo
    val paymentStatus: String = BusinessPaymentStatus.PAID,
    val note: String = "",
    val dateEpochMillis: Long = System.currentTimeMillis()
)

object BusinessCategories {
    val businessTypes = listOf(
        "Toko / Retail",
        "Kuliner / F&B",
        "Online Shop / Reseller",
        "Jasa / Servis",
        "Konter / Pulsa",
        "Produksi / Kerajinan",
        "Warung / Sembako",
        "Lainnya"
    )

    val saleCategories = listOf(
        "Penjualan Langsung",
        "Order Online",
        "Grosir",
        "Jasa / Servis",
        "Pendapatan Lain"
    )

    val expenseCategories = listOf(
        "Bahan Baku / Packing",
        "Sewa Tempat",
        "Listrik / Air / WiFi",
        "Gaji / Upah",
        "Ongkir & Transport",
        "Promosi / Iklan",
        "Peralatan",
        "Admin / Pajak",
        "Biaya Lainnya"
    )

    val paymentMethods = listOf("Tunai", "QRIS", "Transfer", "Tempo")

    val units = listOf("pcs", "box", "kg", "gram", "liter", "porsi", "paket", "jasa")
}
