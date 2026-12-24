package com.example.data.business

import com.example.util.Formatters
import java.util.Calendar

enum class BusinessPeriod(val label: String) {
    TODAY("Hari Ini"),
    WEEK("7 Hari"),
    MONTH("Bulan Ini"),
    ALL("Semua")
}

data class DailyBusinessBar(
    val label: String,
    val revenue: Long,
    val outflow: Long
)

data class ProductProfitRank(
    val productName: String,
    val qtySold: Int,
    val revenue: Long,
    val totalCost: Long,
    val grossProfit: Long
) {
    val marginPct: Double
        get() = if (revenue > 0L) (grossProfit.toDouble() / revenue) * 100.0 else 0.0
}

data class BusinessSnapshot(
    val periodRevenue: Long,
    val periodCogs: Long,             // Total HPP barang terjual
    val periodGrossProfit: Long,      // Omzet - HPP
    val grossMarginPct: Double,
    val periodOpExpense: Long,        // Beban operasional (listrik, sewa, dll)
    val periodNetProfit: Long,        // Laba Kotor - Beban Operasional (bisa minus = RUGI!)
    val netMarginPct: Double,
    val periodStockPurchase: Long,    // Uang untuk kulakan stok
    val periodCapitalIn: Long,
    val periodOwnerDraw: Long,
    val cashInPaid: Long,             // Semua uang benar-benar masuk
    val cashOutPaid: Long,            // Semua uang benar-benar keluar
    val businessCashBalance: Long,    // Saldo kas usaha (all-time: Modal Awal + Masuk - Keluar)
    val receivableUnpaid: Long,       // Piutang pelanggan belum bayar
    val payableUnpaid: Long,          // Hutang supplier belum lunas
    val totalTransactionsInPeriod: Int,
    val totalUnitsSoldInPeriod: Int,
    val inventoryCostValue: Long,     // Nilai aset stok di gudang (harga modal)
    val inventoryPotentialSales: Long,// Potensi omzet jika semua stok terjual
    val lowStockProducts: List<BusinessProductEntity>,
    val expenseByCategory: Map<String, Long>,
    val topProducts: List<ProductProfitRank>,
    val last7Days: List<DailyBusinessBar>
)

object BusinessAnalytics {
    fun buildSnapshot(
        profile: BusinessProfileEntity,
        products: List<BusinessProductEntity>,
        allTransactions: List<BusinessTxEntity>,
        period: BusinessPeriod
    ): BusinessSnapshot {
        val now = System.currentTimeMillis()
        val startOfToday = Formatters.startOfTodayMillis()
        val currentMonthKey = Formatters.monthKey(now)
        val filtered = when (period) {
            BusinessPeriod.TODAY -> allTransactions.filter { it.dateEpochMillis >= startOfToday }
            BusinessPeriod.WEEK -> allTransactions.filter { it.dateEpochMillis >= startOfToday - 6L * 86_400_000L }
            BusinessPeriod.MONTH -> allTransactions.filter { Formatters.monthKey(it.dateEpochMillis) == currentMonthKey }
            BusinessPeriod.ALL -> allTransactions
        }

        val sales = filtered.filter { it.type == BusinessTxType.SALE }
        val revenue = sales.sumOf { it.totalAmount }
        val cogs = sales.sumOf { it.costTotal }
        val grossProfit = revenue - cogs
        val grossMargin = if (revenue > 0L) (grossProfit.toDouble() / revenue) * 100.0 else 0.0

        val opExpense = filtered.filter { it.type == BusinessTxType.EXPENSE }.sumOf { it.totalAmount }
        val netProfit = grossProfit - opExpense
        val netMargin = if (revenue > 0L) (netProfit.toDouble() / revenue) * 100.0 else 0.0

        val stockPurchase = filtered.filter { it.type == BusinessTxType.PURCHASE_STOCK }.sumOf { it.totalAmount }
        val capitalIn = filtered.filter { it.type == BusinessTxType.CAPITAL_IN }.sumOf { it.totalAmount }
        val ownerDraw = filtered.filter { it.type == BusinessTxType.OWNER_DRAW }.sumOf { it.totalAmount }

        val cashInPaid = filtered
            .filter { it.paymentStatus == BusinessPaymentStatus.PAID && (it.type == BusinessTxType.SALE || it.type == BusinessTxType.CAPITAL_IN) }
            .sumOf { it.totalAmount }
        val cashOutPaid = filtered
            .filter { it.paymentStatus == BusinessPaymentStatus.PAID && (it.type == BusinessTxType.PURCHASE_STOCK || it.type == BusinessTxType.EXPENSE || it.type == BusinessTxType.OWNER_DRAW) }
            .sumOf { it.totalAmount }

        // Saldo kas usaha sepanjang waktu (tidak terpengaruh filter periode)
        val allInPaid = allTransactions
            .filter { it.paymentStatus == BusinessPaymentStatus.PAID && (it.type == BusinessTxType.SALE || it.type == BusinessTxType.CAPITAL_IN) }
            .sumOf { it.totalAmount }
        val allOutPaid = allTransactions
            .filter { it.paymentStatus == BusinessPaymentStatus.PAID && (it.type == BusinessTxType.PURCHASE_STOCK || it.type == BusinessTxType.EXPENSE || it.type == BusinessTxType.OWNER_DRAW) }
            .sumOf { it.totalAmount }
        val businessCashBalance = profile.openingCapital + allInPaid - allOutPaid

        // Piutang & Hutang usaha aktif (all-time unpaid)
        val receivableUnpaid = allTransactions
            .filter { it.type == BusinessTxType.SALE && it.paymentStatus == BusinessPaymentStatus.UNPAID }
            .sumOf { it.totalAmount }
        val payableUnpaid = allTransactions
            .filter { (it.type == BusinessTxType.PURCHASE_STOCK || it.type == BusinessTxType.EXPENSE) && it.paymentStatus == BusinessPaymentStatus.UNPAID }
            .sumOf { it.totalAmount }

        // Nilai stok gudang
        val invCost = products.sumOf { it.buyPrice * it.stockQty }
        val invSell = products.sumOf { it.sellPrice * it.stockQty }
        val lowStock = products.filter { it.stockQty <= it.minStockAlert }.sortedBy { it.stockQty }

        val expenseByCategory = filtered
            .filter { it.type == BusinessTxType.EXPENSE }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.totalAmount } }

        val topProducts = sales
            .filter { it.productName.isNotBlank() }
            .groupBy { it.productName }
            .map { (name, list) ->
                ProductProfitRank(
                    productName = name,
                    qtySold = list.sumOf { it.quantity },
                    revenue = list.sumOf { it.totalAmount },
                    totalCost = list.sumOf { it.costTotal },
                    grossProfit = list.sumOf { it.grossProfit }
                )
            }
            .sortedByDescending { it.grossProfit }

        // Grafik 7 hari terakhir (Omzet vs Uang Keluar)
        val cal = Calendar.getInstance()
        val last7Days = (6 downTo 0).map { offset ->
            cal.timeInMillis = startOfToday - offset * 86_400_000L
            val dayKey = Formatters.dateKey(cal.timeInMillis)
            val label = "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}"
            val dayTxs = allTransactions.filter { Formatters.dateKey(it.dateEpochMillis) == dayKey }
            val dayRev = dayTxs.filter { it.type == BusinessTxType.SALE }.sumOf { it.totalAmount }
            val dayOut = dayTxs.filter { it.type == BusinessTxType.EXPENSE || it.type == BusinessTxType.PURCHASE_STOCK }.sumOf { it.totalAmount }
            DailyBusinessBar(label = label, revenue = dayRev, outflow = dayOut)
        }

        return BusinessSnapshot(
            periodRevenue = revenue,
            periodCogs = cogs,
            periodGrossProfit = grossProfit,
            grossMarginPct = grossMargin,
            periodOpExpense = opExpense,
            periodNetProfit = netProfit,
            netMarginPct = netMargin,
            periodStockPurchase = stockPurchase,
            periodCapitalIn = capitalIn,
            periodOwnerDraw = ownerDraw,
            cashInPaid = cashInPaid,
            cashOutPaid = cashOutPaid,
            businessCashBalance = businessCashBalance,
            receivableUnpaid = receivableUnpaid,
            payableUnpaid = payableUnpaid,
            totalTransactionsInPeriod = filtered.size,
            totalUnitsSoldInPeriod = sales.sumOf { it.quantity },
            inventoryCostValue = invCost,
            inventoryPotentialSales = invSell,
            lowStockProducts = lowStock,
            expenseByCategory = expenseByCategory,
            topProducts = topProducts,
            last7Days = last7Days
        )
    }
}
