package com.example.viewmodel

import com.example.data.model.AssetEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.DebtEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.util.Categories
import com.example.util.Formatters
import kotlin.math.ln
import kotlin.math.pow

data class MonthlySummary(
    val monthKey: String,
    val label: String,
    val income: Long,
    val expense: Long
)

data class BudgetBreakdown503020(
    val needsSpent: Long,
    val wantsSpent: Long,
    val savingsSpent: Long,
    val needsPct: Double,
    val wantsPct: Double,
    val savingsPct: Double
)

data class WealthSnapshot(
    val liquidBalance: Long,
    val totalInvestments: Long,
    val investmentCost: Long,
    val totalGoalSaved: Long,
    val totalDebts: Long,
    val totalAssets: Long,
    val netWorth: Long,
    val monthlyIncome: Long,
    val monthlyExpense: Long,
    val monthlyCashflow: Long,
    val savingRate: Double,
    val dailySafeBudget: Long,
    val emergencyMonths: Double,
    val categoryExpensesThisMonth: Map<String, Long>,
    val sixMonthHistory: List<MonthlySummary>,
    val split503020: BudgetBreakdown503020,
    val debts: List<DebtEntity>,
    val assets: List<AssetEntity>
) {
    val investmentProfit: Long get() = totalInvestments - investmentCost
    val investmentReturnPct: Double
        get() = if (investmentCost > 0L) (investmentProfit.toDouble() / investmentCost) * 100.0 else 0.0
}

data class HealthPillar(
    val title: String,
    val score: Int,
    val detail: String
)

enum class InsightSeverity { GOOD, INFO, WARN, BAD }

data class FinancialInsight(
    val title: String,
    val detail: String,
    val severity: InsightSeverity
)

data class FinancialHealthReport(
    val totalScore: Int,
    val grade: String,
    val pillars: List<HealthPillar>,
    val insights: List<FinancialInsight>,
    val topAction: String
)

data class CompoundResult(
    val finalValue: Long,
    val totalPrincipal: Long,
    val totalInterest: Long,
    val yearlyPoints: List<Pair<Int, Long>>
)

data class FireResult(
    val fireNumber: Long,
    val currentProgressPct: Double,
    val yearsToFire: Double?,
    val monthlyGap: Long
)

object WealthAnalytics {

    fun buildSnapshot(
        wallets: List<WalletEntity>,
        transactions: List<TransactionEntity>,
        goals: List<SavingsGoalEntity>,
        assets: List<AssetEntity>,
        debts: List<DebtEntity>,
        currentMonthKey: String = Formatters.monthKey()
    ): WealthSnapshot {
        val liquidBalance = wallets.sumOf { it.balance }
        val totalInvestments = assets.sumOf { it.currentValue }
        val investmentCost = assets.sumOf { it.costBasis }
        val totalGoalSaved = goals.sumOf { it.savedAmount }
        val totalDebts = debts.sumOf { it.remainingAmount }
        val totalAssets = liquidBalance + totalInvestments
        val netWorth = totalAssets - totalDebts

        var monthlyIncome = 0L
        var monthlyExpense = 0L
        var needs = 0L
        var wants = 0L
        var savings = 0L
        val catExp = mutableMapOf<String, Long>()

        val sixMonths = Formatters.lastNMonthKeys(6)
        val monthIncomeMap = mutableMapOf<String, Long>()
        val monthExpenseMap = mutableMapOf<String, Long>()

        for (tx in transactions) {
            if (tx.type == TransactionType.TRANSFER) continue
            val mk = Formatters.monthKey(tx.dateEpochMillis)
            if (tx.type == TransactionType.INCOME) {
                monthIncomeMap[mk] = (monthIncomeMap[mk] ?: 0L) + tx.amount
                if (mk == currentMonthKey) monthlyIncome += tx.amount
            } else if (tx.type == TransactionType.EXPENSE) {
                monthExpenseMap[mk] = (monthExpenseMap[mk] ?: 0L) + tx.amount
                if (mk == currentMonthKey) {
                    monthlyExpense += tx.amount
                    catExp[tx.category] = (catExp[tx.category] ?: 0L) + tx.amount
                    when (Categories.bucketOf(tx.category)) {
                        "Tabungan & Investasi" -> savings += tx.amount
                        "Kebutuhan" -> needs += tx.amount
                        else -> wants += tx.amount
                    }
                }
            }
        }

        val pureCashflow = monthlyIncome - monthlyExpense
        val effectiveSavings = (pureCashflow.coerceAtLeast(0L)) + savings
        val savingRate = if (monthlyIncome > 0L) {
            ((effectiveSavings.toDouble() / monthlyIncome) * 100.0).coerceIn(-100.0, 100.0)
        } else 0.0

        val remainingDays = Formatters.daysRemainingInMonth()
        val dailySafe = if (monthlyIncome > 0L) {
            val targetSave = (monthlyIncome * 0.20).toLong()
            val spendable = (monthlyIncome - targetSave - monthlyExpense).coerceAtLeast(0L)
            spendable / remainingDays
        } else 0L

        // Base emergency runway on monthly expenses or average of past 3 active months
        val activeExpMonths = monthExpenseMap.values.filter { it > 0L }
        val avgMonthlyExp = if (activeExpMonths.isNotEmpty()) activeExpMonths.average().toLong() else 0L
        val emergencyMonths = if (avgMonthlyExp > 0L) {
            (liquidBalance.coerceAtLeast(0L).toDouble() / avgMonthlyExp).coerceAtMost(99.0)
        } else 0.0

        val history = sixMonths.map { mk ->
            MonthlySummary(
                monthKey = mk,
                label = Formatters.monthLabelShort(mk),
                income = monthIncomeMap[mk] ?: 0L,
                expense = monthExpenseMap[mk] ?: 0L
            )
        }

        val totalBase = monthlyIncome.coerceAtLeast(needs + wants + savings).coerceAtLeast(1L)
        val split = BudgetBreakdown503020(
            needsSpent = needs,
            wantsSpent = wants,
            savingsSpent = effectiveSavings,
            needsPct = (needs.toDouble() / totalBase) * 100.0,
            wantsPct = (wants.toDouble() / totalBase) * 100.0,
            savingsPct = (effectiveSavings.toDouble() / totalBase) * 100.0
        )

        return WealthSnapshot(
            liquidBalance = liquidBalance,
            totalInvestments = totalInvestments,
            investmentCost = investmentCost,
            totalGoalSaved = totalGoalSaved,
            totalDebts = totalDebts,
            totalAssets = totalAssets,
            netWorth = netWorth,
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            monthlyCashflow = pureCashflow,
            savingRate = savingRate,
            dailySafeBudget = dailySafe,
            emergencyMonths = emergencyMonths,
            categoryExpensesThisMonth = catExp.entries.sortedByDescending { it.value }.associate { it.key to it.value },
            sixMonthHistory = history,
            split503020 = split,
            debts = debts,
            assets = assets
        )
    }

    fun evaluateHealth(
        snapshot: WealthSnapshot,
        budgets: List<BudgetEntity>
    ): FinancialHealthReport {
        val insights = mutableListOf<FinancialInsight>()

        // 1. Saving Rate Pillar (0-100)
        val savingScore = when {
            snapshot.monthlyIncome == 0L -> 50
            snapshot.savingRate >= 30 -> 100
            snapshot.savingRate >= 20 -> 85
            snapshot.savingRate >= 10 -> 65
            snapshot.savingRate > 0 -> 45
            else -> 15
        }
        if (snapshot.monthlyIncome > 0L) {
            if (snapshot.savingRate >= 25) {
                insights.add(
                    FinancialInsight(
                        "Saving Rate Sangat Sehat (${Formatters.percent(snapshot.savingRate)})",
                        "Anda menyisihkan lebih dari 25% penghasilan. Jalur cepat menuju kebebasan finansial!",
                        InsightSeverity.GOOD
                    )
                )
            } else if (snapshot.savingRate < 10) {
                insights.add(
                    FinancialInsight(
                        "Saving Rate Masih Rendah (${Formatters.percent(snapshot.savingRate)})",
                        "Coba terapkan metode Bayar Diri Sendiri Dulu: auto-transfer 20% saat gajian sebelum dipakai belanja.",
                        InsightSeverity.WARN
                    )
                )
            }
        }

        // 2. Emergency Fund Runway Pillar
        val emergencyScore = when {
            snapshot.liquidBalance <= 0L -> 10
            snapshot.monthlyExpense == 0L && snapshot.liquidBalance > 0L -> 70
            snapshot.emergencyMonths >= 6.0 -> 100
            snapshot.emergencyMonths >= 3.0 -> 75
            snapshot.emergencyMonths >= 1.0 -> 45
            else -> 20
        }
        if (snapshot.emergencyMonths < 3.0 && snapshot.monthlyExpense > 0L) {
            insights.add(
                FinancialInsight(
                    "Dana Darurat Baru ${String.format("%.1f", snapshot.emergencyMonths)} Bulan",
                    "Ideal minimal 6 bulan pengeluaran. Prioritaskan simpan di rekening terpisah / RDPU sebelum investasi agresif.",
                    InsightSeverity.BAD
                )
            )
        }

        // 3. Budget Discipline Pillar
        val overBudgets = budgets.filter { b ->
            (snapshot.categoryExpensesThisMonth[b.category] ?: 0L) > b.limitAmount
        }
        val budgetScore = when {
            budgets.isEmpty() -> 55
            overBudgets.isEmpty() -> 100
            overBudgets.size == 1 -> 70
            overBudgets.size == 2 -> 45
            else -> 20
        }
        if (overBudgets.isNotEmpty()) {
            val names = overBudgets.joinToString(", ") { it.category }
            insights.add(
                FinancialInsight(
                    "Anggaran Terlewati: $names",
                    "Ada ${overBudgets.size} kategori yang melebihi batas bulan ini. Evaluasi kembali sebelum akhir bulan.",
                    InsightSeverity.WARN
                )
            )
        }

        // 4. Debt Ratio Pillar (DTI)
        val totalMinPayment = snapshot.debts.sumOf { it.minimumMonthlyPayment }
        val dtiPct = if (snapshot.monthlyIncome > 0L) {
            (totalMinPayment.toDouble() / snapshot.monthlyIncome) * 100.0
        } else 0.0
        val debtScore = when {
            snapshot.totalDebts <= 0L -> 100
            dtiPct <= 15 -> 85
            dtiPct <= 30 -> 60
            else -> 25
        }
        if (snapshot.totalDebts > 0L) {
            val highest = snapshot.debts.maxByOrNull { it.annualInterestRate }
            if (highest != null && highest.annualInterestRate >= 10.0) {
                insights.add(
                    FinancialInsight(
                        "Waspada Bunga Tinggi: ${highest.name}",
                        "Bunga ${highest.annualInterestRate}%/thn menggerus kekayaan. Lunasi dengan strategi Avalanche secepatnya.",
                        InsightSeverity.BAD
                    )
                )
            }
        }

        // 5. Investment & Growth Pillar
        val investRatio = if (snapshot.totalAssets > 0L) {
            (snapshot.totalInvestments.toDouble() / snapshot.totalAssets) * 100.0
        } else 0.0
        val investScore = when {
            investRatio >= 50 -> 100
            investRatio >= 30 -> 82
            investRatio >= 10 -> 60
            snapshot.totalInvestments > 0L -> 40
            else -> 20
        }
        if (snapshot.totalInvestments <= 0L && snapshot.liquidBalance > 5_000_000L) {
            insights.add(
                FinancialInsight(
                    "Uang Diam Terancam Inflasi",
                    "Saldo kas Anda cukup baik, tapi belum ada aset investasi produktif. Pertimbangkan SBN atau Reksa Dana Indeks.",
                    InsightSeverity.INFO
                )
            )
        } else if (snapshot.investmentProfit > 0L) {
            insights.add(
                FinancialInsight(
                    "Portofolio Bertumbuh Positif",
                    "Investasi Anda mencetak keuntungan ${Formatters.rupiah(snapshot.investmentProfit)} (${Formatters.percent(snapshot.investmentReturnPct)}). Pertahankan konsistensi DCA!",
                    InsightSeverity.GOOD
                )
            )
        }

        val totalScore = (savingScore * 0.25 + emergencyScore * 0.20 + budgetScore * 0.15 + debtScore * 0.20 + investScore * 0.20).toInt()
        val grade = when {
            totalScore >= 85 -> "Sangat Sehat"
            totalScore >= 70 -> "Sehat & Stabil"
            totalScore >= 50 -> "Perlu Penguatan"
            else -> "Mode Pemulihan"
        }

        val pillars = listOf(
            HealthPillar("Saving Rate", savingScore, Formatters.percent(snapshot.savingRate)),
            HealthPillar("Dana Darurat", emergencyScore, "${String.format("%.1f", snapshot.emergencyMonths)} bln"),
            HealthPillar("Disiplin Anggaran", budgetScore, if (budgets.isEmpty()) "Belum diatur" else "${budgets.size - overBudgets.size}/${budgets.size} aman"),
            HealthPillar("Rasio Utang", debtScore, if (snapshot.totalDebts == 0L) "Bebas utang" else Formatters.percent(dtiPct)),
            HealthPillar("Investasi", investScore, Formatters.percent(investRatio))
        )

        val weakest = pillars.minByOrNull { it.score }
        val topAction = when (weakest?.title) {
            "Saving Rate" -> "Tingkatkan saving rate minimal 20% dengan memangkas pengeluaran keinginan."
            "Dana Darurat" -> "Fokus isi dana darurat hingga minimal 3–6 bulan pengeluaran."
            "Disiplin Anggaran" -> "Atur dan patuhi batas anggaran kategori pengeluaran terbesar."
            "Rasio Utang" -> "Fokus melunasi utang berbunga tertinggi terlebih dahulu (Avalanche)."
            else -> "Mulai alokasikan dana dingin rutin ke aset produktif seperti RDPU/Indeks/Emas."
        }

        if (insights.isEmpty()) {
            insights.add(
                FinancialInsight(
                    "Mulai Catat Perjalanan Kekayaan",
                    "Tambahkan pemasukan, pengeluaran, aset investasi, dan target tabungan agar analisa menjadi semakin akurat.",
                    InsightSeverity.INFO
                )
            )
        }

        return FinancialHealthReport(
            totalScore = totalScore,
            grade = grade,
            pillars = pillars,
            insights = insights,
            topAction = topAction
        )
    }

    fun calculateCompound(
        initial: Long,
        monthlyContribution: Long,
        annualRatePercent: Double,
        years: Int
    ): CompoundResult {
        val safeYears = years.coerceIn(1, 50)
        val r = (annualRatePercent.coerceIn(0.0, 50.0) / 100.0) / 12.0
        var balance = initial.toDouble().coerceAtLeast(0.0)
        val points = mutableListOf<Pair<Int, Long>>()

        for (y in 1..safeYears) {
            repeat(12) {
                balance = balance * (1.0 + r) + monthlyContribution.coerceAtLeast(0L)
            }
            points.add(y to balance.toLong())
        }

        val totalPrincipal = initial.coerceAtLeast(0L) + (monthlyContribution.coerceAtLeast(0L) * 12L * safeYears)
        val finalValue = balance.toLong()
        return CompoundResult(
            finalValue = finalValue,
            totalPrincipal = totalPrincipal,
            totalInterest = (finalValue - totalPrincipal).coerceAtLeast(0L),
            yearlyPoints = points
        )
    }

    fun calculateFire(
        monthlyExpense: Long,
        currentNetWorth: Long,
        monthlySaving: Long,
        expectedReturnPercent: Double,
        swrPercent: Double = 4.0
    ): FireResult {
        val safeSwr = swrPercent.coerceIn(2.0, 8.0) / 100.0
        val fireNumber = ((monthlyExpense.coerceAtLeast(100_000L) * 12.0) / safeSwr).toLong()
        val progress = ((currentNetWorth.coerceAtLeast(0L).toDouble() / fireNumber) * 100.0).coerceIn(0.0, 999.0)

        if (currentNetWorth >= fireNumber) {
            return FireResult(fireNumber, progress, 0.0, 0L)
        }

        val r = (expectedReturnPercent.coerceIn(0.1, 30.0) / 100.0) / 12.0
        val p = currentNetWorth.coerceAtLeast(0L).toDouble()
        val c = monthlySaving.coerceAtLeast(0L).toDouble()
        val target = fireNumber.toDouble()

        val years: Double? = if (c <= 0.0 && p <= 0.0) {
            null
        } else {
            val numerator = target * r + c
            val denominator = p * r + c
            if (denominator <= 0.0 || numerator <= denominator) null
            else (ln(numerator / denominator) / ln(1.0 + r)) / 12.0
        }

        // Monthly saving needed to reach in 15 years
        val n = 15 * 12
        val fvPrincipal = p * (1.0 + r).pow(n)
        val neededFromContrib = (target - fvPrincipal).coerceAtLeast(0.0)
        val annuityFactor = ((1.0 + r).pow(n) - 1.0) / r
        val neededMonthly = if (annuityFactor > 0) (neededFromContrib / annuityFactor).toLong() else 0L

        return FireResult(
            fireNumber = fireNumber,
            currentProgressPct = progress,
            yearsToFire = years?.coerceAtMost(80.0),
            monthlyGap = (neededMonthly - monthlySaving).coerceAtLeast(0L)
        )
    }

    fun calculateZakatMaal(netAssets: Long, goldPricePerGram: Long): Triple<Long, Boolean, Long> {
        val nisab = 85L * goldPricePerGram.coerceAtLeast(100_000L)
        val wajib = netAssets >= nisab
        val zakat = if (wajib) (netAssets * 0.025).toLong() else 0L
        return Triple(nisab, wajib, zakat)
    }

    fun estimateDebtPayoffMonths(debt: DebtEntity, extraMonthly: Long = 0L): Int? {
        val payment = debt.minimumMonthlyPayment + extraMonthly
        if (debt.remainingAmount <= 0L) return 0
        if (payment <= 0L) return null
        val monthlyRate = (debt.annualInterestRate / 100.0) / 12.0
        var balance = debt.remainingAmount.toDouble()
        var months = 0
        while (balance > 1.0 && months < 600) {
            val interest = balance * monthlyRate
            if (payment <= interest) return null
            balance = balance + interest - payment
            months++
        }
        return months
    }
}
