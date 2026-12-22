package com.example.data.repo

import androidx.room.withTransaction
import com.example.data.db.DompetKuDatabase
import com.example.data.model.AssetCategory
import com.example.data.model.AssetEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.ChallengeEntity
import com.example.data.model.DebtEntity
import com.example.data.model.RecurrenceFreq
import com.example.data.model.RecurringRuleEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.model.WalletEntity
import com.example.data.model.WalletType
import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class FinanceRepository(private val db: DompetKuDatabase) {
    private val dao = db.dao()

    val wallets: Flow<List<WalletEntity>> = dao.observeWallets()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val recurringRules: Flow<List<RecurringRuleEntity>> = dao.observeRecurringRules()
    val goals: Flow<List<SavingsGoalEntity>> = dao.observeGoals()
    val budgets: Flow<List<BudgetEntity>> = dao.observeBudgets()
    val assets: Flow<List<AssetEntity>> = dao.observeAssets()
    val debts: Flow<List<DebtEntity>> = dao.observeDebts()
    val challenges: Flow<List<ChallengeEntity>> = dao.observeChallenges()

    suspend fun ensureDefaultData() {
        val existingWallets = dao.getAllWallets()
        if (existingWallets.isEmpty()) {
            dao.insertWallet(
                WalletEntity(
                    name = "Dompet Tunai",
                    type = WalletType.CASH,
                    balance = 0L,
                    colorHex = 0xFF0B6B4FL
                )
            )
            dao.insertWallet(
                WalletEntity(
                    name = "Rekening Bank",
                    type = WalletType.BANK,
                    balance = 0L,
                    colorHex = 0xFF0E7C86L
                )
            )
        }
        val existingChallenges = dao.getAllChallenges()
        if (existingChallenges.isEmpty()) {
            dao.insertChallenges(defaultWealthChallenges())
        }
    }

    private fun defaultWealthChallenges(): List<ChallengeEntity> = listOf(
        ChallengeEntity(
            title = "No-Spend Day",
            description = "Lewati 1 hari tanpa belanja konsumtif di luar kebutuhan wajib.",
            targetDays = 21,
            dailyRewardNote = "Hemat rata-rata Rp 50rb–150rb/hari",
            isBuiltIn = true
        ),
        ChallengeEntity(
            title = "Nabung Otomatis Harian",
            description = "Sisihkan minimal Rp 20.000/hari ke tabungan atau RDPU.",
            targetDays = 30,
            dailyRewardNote = "Terkumpul Rp 600.000+ dalam sebulan!",
            isBuiltIn = true
        ),
        ChallengeEntity(
            title = "Catat Setiap Rupiah",
            description = "Catat semua pemasukan & pengeluaran hari ini tanpa terkecuali.",
            targetDays = 30,
            dailyRewardNote = "Yang tidak dicatat, tidak terkendali",
            isBuiltIn = true
        ),
        ChallengeEntity(
            title = "Anti Kopi & Jajan Impulsif",
            description = "Bawa bekal / seduh sendiri dan hindari jajan impulsif.",
            targetDays = 14,
            dailyRewardNote = "Latte factor bisa jadi modal investasi!",
            isBuiltIn = true
        )
    )

    // Wallets
    suspend fun saveWallet(wallet: WalletEntity) {
        if (wallet.id == 0L) {
            dao.insertWallet(wallet)
        } else {
            dao.updateWallet(wallet)
        }
    }

    suspend fun deleteWallet(wallet: WalletEntity) {
        db.withTransaction {
            dao.deleteTransactionsForWallet(wallet.id)
            dao.deleteWallet(wallet)
        }
    }

    // Atomic Transaction Operations (fixes transfer double-counting & stale balance bugs)
    suspend fun addTransaction(
        type: String,
        amount: Long,
        category: String,
        walletId: Long,
        toWalletId: Long? = null,
        dateEpochMillis: Long,
        note: String,
        recurringFreq: String? = null
    ) {
        if (amount <= 0L) return
        db.withTransaction {
            dao.insertTransaction(
                TransactionEntity(
                    type = type,
                    amount = amount,
                    category = category,
                    walletId = walletId,
                    toWalletId = if (type == TransactionType.TRANSFER) toWalletId else null,
                    dateEpochMillis = dateEpochMillis,
                    note = note.trim()
                )
            )
            applyBalanceEffect(type, amount, walletId, toWalletId, revert = false)

            if (recurringFreq != null && type != TransactionType.TRANSFER) {
                dao.insertRecurringRule(
                    RecurringRuleEntity(
                        type = type,
                        amount = amount,
                        category = category,
                        walletId = walletId,
                        note = note.trim(),
                        frequency = recurringFreq,
                        nextDueEpochMillis = Formatters.advanceDate(dateEpochMillis, recurringFreq),
                        active = true
                    )
                )
            }
        }
    }

    suspend fun updateTransaction(updated: TransactionEntity) {
        if (updated.amount <= 0L) return
        db.withTransaction {
            val old = dao.getTransactionById(updated.id)
            if (old != null) {
                applyBalanceEffect(old.type, old.amount, old.walletId, old.toWalletId, revert = true)
            }
            dao.updateTransaction(updated)
            applyBalanceEffect(
                updated.type,
                updated.amount,
                updated.walletId,
                updated.toWalletId,
                revert = false
            )
        }
    }

    suspend fun deleteTransaction(tx: TransactionEntity) {
        db.withTransaction {
            applyBalanceEffect(tx.type, tx.amount, tx.walletId, tx.toWalletId, revert = true)
            dao.deleteTransaction(tx)
        }
    }

    private suspend fun applyBalanceEffect(
        type: String,
        amount: Long,
        walletId: Long,
        toWalletId: Long?,
        revert: Boolean
    ) {
        val factor = if (revert) -1L else 1L
        when (type) {
            TransactionType.INCOME -> dao.adjustWalletBalance(walletId, amount * factor)
            TransactionType.EXPENSE -> dao.adjustWalletBalance(walletId, -amount * factor)
            TransactionType.TRANSFER -> {
                dao.adjustWalletBalance(walletId, -amount * factor)
                if (toWalletId != null) {
                    dao.adjustWalletBalance(toWalletId, amount * factor)
                }
            }
        }
    }

    // Auto-post due recurring transactions safely (capped to prevent runaway loops)
    suspend fun processDueRecurringRules(): Int {
        val now = Formatters.startOfTodayMillis() + (23L * 3600_000L)
        var postedCount = 0
        db.withTransaction {
            val rules = dao.getActiveRecurringRules()
            for (rule in rules) {
                var nextDue = rule.nextDueEpochMillis
                var iterations = 0
                while (nextDue <= now && iterations < 12) {
                    dao.insertTransaction(
                        TransactionEntity(
                            type = rule.type,
                            amount = rule.amount,
                            category = rule.category,
                            walletId = rule.walletId,
                            dateEpochMillis = nextDue,
                            note = if (rule.note.isNotBlank()) "${rule.note} (otomatis)" else "Transaksi berulang"
                        )
                    )
                    applyBalanceEffect(rule.type, rule.amount, rule.walletId, null, revert = false)
                    nextDue = Formatters.advanceDate(nextDue, rule.frequency)
                    postedCount++
                    iterations++
                }
                if (iterations > 0) {
                    dao.updateRecurringRule(rule.copy(nextDueEpochMillis = nextDue))
                }
            }
        }
        return postedCount
    }

    suspend fun toggleRecurringRule(rule: RecurringRuleEntity) {
        dao.updateRecurringRule(rule.copy(active = !rule.active))
    }

    suspend fun deleteRecurringRule(rule: RecurringRuleEntity) {
        dao.deleteRecurringRule(rule)
    }

    // Goals
    suspend fun saveGoal(goal: SavingsGoalEntity) {
        if (goal.id == 0L) dao.insertGoal(goal) else dao.updateGoal(goal)
    }

    suspend fun adjustGoalSaved(goal: SavingsGoalEntity, delta: Long, linkedWalletId: Long? = null) {
        db.withTransaction {
            val newSaved = (goal.savedAmount + delta).coerceAtLeast(0L)
            val actualDelta = newSaved - goal.savedAmount
            dao.updateGoal(goal.copy(savedAmount = newSaved))
            if (linkedWalletId != null && actualDelta != 0L) {
                // Depositing to goal subtracts from wallet; withdrawing returns to wallet
                dao.adjustWalletBalance(linkedWalletId, -actualDelta)
                dao.insertTransaction(
                    TransactionEntity(
                        type = if (actualDelta > 0) TransactionType.EXPENSE else TransactionType.INCOME,
                        amount = kotlin.math.abs(actualDelta),
                        category = "Tabungan",
                        walletId = linkedWalletId,
                        dateEpochMillis = System.currentTimeMillis(),
                        note = if (actualDelta > 0) "Setor goal: ${goal.name}" else "Tarik goal: ${goal.name}"
                    )
                )
            }
        }
    }

    suspend fun deleteGoal(goal: SavingsGoalEntity) {
        dao.deleteGoal(goal)
    }

    // Budgets
    suspend fun saveBudget(category: String, limitAmount: Long) {
        if (limitAmount <= 0L) return
        dao.upsertBudget(BudgetEntity(category = category, limitAmount = limitAmount))
    }

    suspend fun deleteBudget(category: String) {
        dao.deleteBudget(category)
    }

    // Assets / Investments
    suspend fun saveAsset(asset: AssetEntity) {
        val updated = asset.copy(updatedAt = System.currentTimeMillis())
        if (updated.id == 0L) dao.insertAsset(updated) else dao.updateAsset(updated)
    }

    suspend fun deleteAsset(asset: AssetEntity) {
        dao.deleteAsset(asset)
    }

    // Debts
    suspend fun saveDebt(debt: DebtEntity) {
        if (debt.id == 0L) dao.insertDebt(debt) else dao.updateDebt(debt)
    }

    suspend fun payDebt(debt: DebtEntity, amount: Long, walletId: Long?) {
        if (amount <= 0L) return
        db.withTransaction {
            val paid = amount.coerceAtMost(debt.remainingAmount)
            val remaining = (debt.remainingAmount - paid).coerceAtLeast(0L)
            dao.updateDebt(debt.copy(remainingAmount = remaining))
            if (walletId != null && paid > 0L) {
                dao.adjustWalletBalance(walletId, -paid)
                dao.insertTransaction(
                    TransactionEntity(
                        type = TransactionType.EXPENSE,
                        amount = paid,
                        category = "Tagihan",
                        walletId = walletId,
                        dateEpochMillis = System.currentTimeMillis(),
                        note = "Bayar utang: ${debt.name}"
                    )
                )
            }
        }
    }

    suspend fun deleteDebt(debt: DebtEntity) {
        dao.deleteDebt(debt)
    }

    // Challenges
    suspend fun saveChallenge(challenge: ChallengeEntity) {
        if (challenge.id == 0L) dao.insertChallenge(challenge) else dao.updateChallenge(challenge)
    }

    suspend fun checkInChallenge(challenge: ChallengeEntity): Boolean {
        val today = Formatters.dateKey()
        if (challenge.lastCheckInDateKey == today) return false
        val yesterday = Formatters.yesterdayDateKey()
        val newStreak = if (challenge.lastCheckInDateKey == yesterday) challenge.currentStreak + 1 else 1
        val newBest = maxOf(challenge.bestStreak, newStreak)
        val newCompleted = (challenge.completedDays + 1).coerceAtMost(challenge.targetDays)
        dao.updateChallenge(
            challenge.copy(
                completedDays = newCompleted,
                currentStreak = newStreak,
                bestStreak = newBest,
                lastCheckInDateKey = today
            )
        )
        return true
    }

    suspend fun deleteChallenge(challenge: ChallengeEntity) {
        dao.deleteChallenge(challenge)
    }

    // Sample Wealth Data (optional one-tap demo loader from Settings / Empty Dashboard)
    suspend fun loadSampleWealthData() {
        db.withTransaction {
            dao.clearTransactions()
            dao.clearRecurringRules()
            dao.clearGoals()
            dao.clearBudgets()
            dao.clearAssets()
            dao.clearDebts()
            dao.clearWallets()

            val cashId = dao.insertWallet(WalletEntity(name = "Dompet Tunai", type = WalletType.CASH, balance = 1_250_000L, colorHex = 0xFF0B6B4FL))
            val bankId = dao.insertWallet(WalletEntity(name = "BCA Utama", type = WalletType.BANK, balance = 18_500_000L, colorHex = 0xFF0E7C86L))
            val ewalletId = dao.insertWallet(WalletEntity(name = "GoPay / QRIS", type = WalletType.EWALLET, balance = 1_850_000L, colorHex = 0xFF10B981L))
            val investId = dao.insertWallet(WalletEntity(name = "RDN Investasi", type = WalletType.INVESTMENT, balance = 6_400_000L, colorHex = 0xFFD4921EL))

            val cal = Calendar.getInstance()
            fun daysAgo(days: Int): Long {
                val c = Calendar.getInstance()
                c.add(Calendar.DAY_OF_MONTH, -days)
                return c.timeInMillis
            }
            fun monthsAgo(months: Int, day: Int): Long {
                val c = Calendar.getInstance()
                c.add(Calendar.MONTH, -months)
                c.set(Calendar.DAY_OF_MONTH, day.coerceAtMost(c.getActualMaximum(Calendar.DAY_OF_MONTH)))
                return c.timeInMillis
            }

            // Current month transactions
            val txList = listOf(
                TransactionEntity(type = TransactionType.INCOME, amount = 12_500_000L, category = "Gaji", walletId = bankId, dateEpochMillis = monthsAgo(0, 1), note = "Gaji Bulanan"),
                TransactionEntity(type = TransactionType.INCOME, amount = 2_400_000L, category = "Side Hustle", walletId = bankId, dateEpochMillis = daysAgo(4), note = "Proyek Desain Freelance"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 2_500_000L, category = "Kos / Rumah", walletId = bankId, dateEpochMillis = daysAgo(12), note = "Sewa tempat tinggal"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 3_000_000L, category = "Investasi", walletId = investId, dateEpochMillis = daysAgo(10), note = "Auto-debit Reksa Dana Indeks"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 850_000L, category = "Makanan", walletId = ewalletId, dateEpochMillis = daysAgo(6), note = "Belanja dapur & makan"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 450_000L, category = "Transportasi", walletId = ewalletId, dateEpochMillis = daysAgo(5), note = "BBM & e-Toll"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 620_000L, category = "Tagihan", walletId = bankId, dateEpochMillis = daysAgo(3), note = "Listrik, WiFi & Air"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 285_000L, category = "Kopi / Nongkrong", walletId = cashId, dateEpochMillis = daysAgo(2), note = "Kopi & makan luar"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 420_000L, category = "Belanja", walletId = ewalletId, dateEpochMillis = daysAgo(1), note = "Buku & perlengkapan kerja"),
                TransactionEntity(type = TransactionType.TRANSFER, amount = 1_500_000L, category = "Transfer", walletId = bankId, toWalletId = ewalletId, dateEpochMillis = daysAgo(7), note = "Top up saldo bulanan"),
                // Previous 3 months for 6-month chart
                TransactionEntity(type = TransactionType.INCOME, amount = 12_000_000L, category = "Gaji", walletId = bankId, dateEpochMillis = monthsAgo(1, 1), note = "Gaji"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 7_400_000L, category = "Makanan", walletId = bankId, dateEpochMillis = monthsAgo(1, 15), note = "Total kebutuhan"),
                TransactionEntity(type = TransactionType.INCOME, amount = 11_800_000L, category = "Gaji", walletId = bankId, dateEpochMillis = monthsAgo(2, 1), note = "Gaji"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 8_100_000L, category = "Tagihan", walletId = bankId, dateEpochMillis = monthsAgo(2, 14), note = "Total kebutuhan"),
                TransactionEntity(type = TransactionType.INCOME, amount = 11_500_000L, category = "Gaji", walletId = bankId, dateEpochMillis = monthsAgo(3, 1), note = "Gaji"),
                TransactionEntity(type = TransactionType.EXPENSE, amount = 6_900_000L, category = "Kos / Rumah", walletId = bankId, dateEpochMillis = monthsAgo(3, 10), note = "Total kebutuhan")
            )
            txList.forEach { dao.insertTransaction(it) }

            // Budgets
            dao.upsertBudget(BudgetEntity("Makanan", 2_000_000L))
            dao.upsertBudget(BudgetEntity("Transportasi", 750_000L))
            dao.upsertBudget(BudgetEntity("Kopi / Nongkrong", 400_000L))
            dao.upsertBudget(BudgetEntity("Belanja", 1_000_000L))
            dao.upsertBudget(BudgetEntity("Tagihan", 1_200_000L))

            // Savings Goals
            cal.add(Calendar.MONTH, 8)
            dao.insertGoal(SavingsGoalEntity(name = "Dana Darurat 6 Bulan", targetAmount = 48_000_000L, savedAmount = 22_000_000L, deadlineEpochMillis = cal.timeInMillis, colorHex = 0xFF0B6B4FL))
            cal.add(Calendar.MONTH, 16)
            dao.insertGoal(SavingsGoalEntity(name = "DP Rumah Pertama", targetAmount = 120_000_000L, savedAmount = 35_000_000L, deadlineEpochMillis = cal.timeInMillis, colorHex = 0xFFD4921EL))

            // Assets / Investments
            dao.insertAsset(AssetEntity(name = "Reksa Dana Indeks LQ45", category = AssetCategory.MUTUAL_FUND, costBasis = 20_000_000L, currentValue = 23_400_000L, note = "Auto-invest bulanan"))
            dao.insertAsset(AssetEntity(name = "SBN Ritel ST012", category = AssetCategory.BOND, costBasis = 15_000_000L, currentValue = 15_450_000L, note = "Kupon bulanan pasif"))
            dao.insertAsset(AssetEntity(name = "Emas Antam (12g)", category = AssetCategory.GOLD, costBasis = 14_200_000L, currentValue = 18_600_000L, note = "Lindung nilai inflasi"))
            dao.insertAsset(AssetEntity(name = "Saham Blue-Chip BBCA", category = AssetCategory.STOCKS, costBasis = 9_500_000L, currentValue = 11_200_000L, note = "Dividen & growth"))

            // Debts
            dao.insertDebt(DebtEntity(name = "Cicilan Laptop Produktif", remainingAmount = 4_800_000L, annualInterestRate = 0.0, minimumMonthlyPayment = 800_000L, dueDay = 25, note = "0% bunga, 6 bln tersisa"))
            dao.insertDebt(DebtEntity(name = "KTA Renovasi Kecil", remainingAmount = 9_500_000L, annualInterestRate = 11.5, minimumMonthlyPayment = 950_000L, dueDay = 5, note = "Prioritas Avalanche"))

            // Recurring Rule
            dao.insertRecurringRule(
                RecurringRuleEntity(
                    type = TransactionType.EXPENSE,
                    amount = 2_500_000L,
                    category = "Kos / Rumah",
                    walletId = bankId,
                    note = "Sewa bulanan",
                    frequency = RecurrenceFreq.MONTHLY,
                    nextDueEpochMillis = monthsAgo(-1, 1),
                    active = true
                )
            )
        }
    }

    suspend fun resetAllData() {
        db.withTransaction {
            dao.clearTransactions()
            dao.clearRecurringRules()
            dao.clearGoals()
            dao.clearBudgets()
            dao.clearAssets()
            dao.clearDebts()
            dao.clearChallenges()
            dao.clearWallets()
        }
        ensureDefaultData()
    }

    // Export CSV (Play-policy safe via SAF CreateDocument)
    suspend fun exportTransactionsCsv(): String {
        val walletsMap = dao.getAllWallets().associateBy { it.id }
        val txs = dao.getAllTransactions()
        val sb = StringBuilder()
        sb.appendLine("Tanggal,Tipe,Kategori,Jumlah,Kantong,KantongTujuan,Catatan")
        for (tx in txs) {
            val fromName = walletsMap[tx.walletId]?.name.orEmpty().replace(",", " ")
            val toName = tx.toWalletId?.let { walletsMap[it]?.name.orEmpty().replace(",", " ") }.orEmpty()
            val note = tx.note.replace(",", " ").replace("\n", " ")
            sb.appendLine("${Formatters.dateKey(tx.dateEpochMillis)},${tx.type},${tx.category},${tx.amount},$fromName,$toName,$note")
        }
        return sb.toString()
    }

    // Export full JSON backup
    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("version", 4)
        root.put("exportedAt", System.currentTimeMillis())

        val walletsArr = JSONArray()
        dao.getAllWallets().forEach { w ->
            walletsArr.put(JSONObject().apply {
                put("id", w.id); put("name", w.name); put("type", w.type)
                put("balance", w.balance); put("colorHex", w.colorHex); put("createdAt", w.createdAt)
            })
        }
        root.put("wallets", walletsArr)

        val txArr = JSONArray()
        dao.getAllTransactions().forEach { t ->
            txArr.put(JSONObject().apply {
                put("type", t.type); put("amount", t.amount); put("category", t.category)
                put("walletId", t.walletId); put("toWalletId", t.toWalletId ?: JSONObject.NULL)
                put("dateEpochMillis", t.dateEpochMillis); put("note", t.note); put("createdAt", t.createdAt)
            })
        }
        root.put("transactions", txArr)

        val goalArr = JSONArray()
        dao.getAllGoals().forEach { g ->
            goalArr.put(JSONObject().apply {
                put("name", g.name); put("targetAmount", g.targetAmount); put("savedAmount", g.savedAmount)
                put("deadlineEpochMillis", g.deadlineEpochMillis ?: JSONObject.NULL)
                put("colorHex", g.colorHex); put("createdAt", g.createdAt)
            })
        }
        root.put("goals", goalArr)

        val budgetArr = JSONArray()
        dao.getAllBudgets().forEach { b ->
            budgetArr.put(JSONObject().apply {
                put("category", b.category); put("limitAmount", b.limitAmount)
            })
        }
        root.put("budgets", budgetArr)

        val assetArr = JSONArray()
        dao.getAllAssets().forEach { a ->
            assetArr.put(JSONObject().apply {
                put("name", a.name); put("category", a.category); put("costBasis", a.costBasis)
                put("currentValue", a.currentValue); put("note", a.note)
            })
        }
        root.put("assets", assetArr)

        val debtArr = JSONArray()
        dao.getAllDebts().forEach { d ->
            debtArr.put(JSONObject().apply {
                put("name", d.name); put("remainingAmount", d.remainingAmount)
                put("annualInterestRate", d.annualInterestRate)
                put("minimumMonthlyPayment", d.minimumMonthlyPayment)
                put("dueDay", d.dueDay); put("note", d.note)
            })
        }
        root.put("debts", debtArr)

        val challengeArr = JSONArray()
        dao.getAllChallenges().forEach { c ->
            challengeArr.put(JSONObject().apply {
                put("title", c.title); put("description", c.description); put("targetDays", c.targetDays)
                put("completedDays", c.completedDays); put("currentStreak", c.currentStreak)
                put("bestStreak", c.bestStreak); put("lastCheckInDateKey", c.lastCheckInDateKey)
                put("dailyRewardNote", c.dailyRewardNote); put("isBuiltIn", c.isBuiltIn)
            })
        }
        root.put("challenges", challengeArr)

        return root.toString(2)
    }

    // Safe JSON backup restore with wallet ID remapping (fixes ID collision bugs!)
    suspend fun importBackupJson(jsonString: String): Result<String> = runCatching {
        val root = JSONObject(jsonString)
        db.withTransaction {
            dao.clearTransactions()
            dao.clearRecurringRules()
            dao.clearGoals()
            dao.clearBudgets()
            dao.clearAssets()
            dao.clearDebts()
            dao.clearChallenges()
            dao.clearWallets()

            val walletIdMap = mutableMapOf<Long, Long>()
            val walletsArr = root.optJSONArray("wallets") ?: JSONArray()
            for (i in 0 until walletsArr.length()) {
                val obj = walletsArr.getJSONObject(i)
                val oldId = obj.optLong("id", (i + 1).toLong())
                val newId = dao.insertWallet(
                    WalletEntity(
                        name = obj.getString("name"),
                        type = obj.optString("type", WalletType.BANK),
                        balance = obj.optLong("balance", 0L),
                        colorHex = obj.optLong("colorHex", 0xFF0B6B4FL),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
                walletIdMap[oldId] = newId
            }

            val fallbackWalletId = walletIdMap.values.firstOrNull()
                ?: dao.insertWallet(WalletEntity(name = "Dompet Utama", type = WalletType.BANK))

            val txArr = root.optJSONArray("transactions") ?: JSONArray()
            for (i in 0 until txArr.length()) {
                val obj = txArr.getJSONObject(i)
                val mappedWallet = walletIdMap[obj.optLong("walletId")] ?: fallbackWalletId
                val rawTo = if (obj.isNull("toWalletId")) null else obj.optLong("toWalletId")
                val mappedTo = rawTo?.let { walletIdMap[it] }
                dao.insertTransaction(
                    TransactionEntity(
                        type = obj.getString("type"),
                        amount = obj.getLong("amount"),
                        category = obj.optString("category", "Lainnya"),
                        walletId = mappedWallet,
                        toWalletId = mappedTo,
                        dateEpochMillis = obj.optLong("dateEpochMillis", System.currentTimeMillis()),
                        note = obj.optString("note", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            val goalArr = root.optJSONArray("goals") ?: JSONArray()
            for (i in 0 until goalArr.length()) {
                val obj = goalArr.getJSONObject(i)
                dao.insertGoal(
                    SavingsGoalEntity(
                        name = obj.getString("name"),
                        targetAmount = obj.optLong("targetAmount", 1_000_000L),
                        savedAmount = obj.optLong("savedAmount", 0L),
                        deadlineEpochMillis = if (obj.isNull("deadlineEpochMillis")) null else obj.optLong("deadlineEpochMillis"),
                        colorHex = obj.optLong("colorHex", 0xFF0B6B4FL)
                    )
                )
            }

            val budgetArr = root.optJSONArray("budgets") ?: JSONArray()
            for (i in 0 until budgetArr.length()) {
                val obj = budgetArr.getJSONObject(i)
                dao.upsertBudget(
                    BudgetEntity(
                        category = obj.getString("category"),
                        limitAmount = obj.optLong("limitAmount", 0L)
                    )
                )
            }

            val assetArr = root.optJSONArray("assets") ?: JSONArray()
            for (i in 0 until assetArr.length()) {
                val obj = assetArr.getJSONObject(i)
                dao.insertAsset(
                    AssetEntity(
                        name = obj.getString("name"),
                        category = obj.optString("category", AssetCategory.OTHER),
                        costBasis = obj.optLong("costBasis", 0L),
                        currentValue = obj.optLong("currentValue", 0L),
                        note = obj.optString("note", "")
                    )
                )
            }

            val debtArr = root.optJSONArray("debts") ?: JSONArray()
            for (i in 0 until debtArr.length()) {
                val obj = debtArr.getJSONObject(i)
                dao.insertDebt(
                    DebtEntity(
                        name = obj.getString("name"),
                        remainingAmount = obj.optLong("remainingAmount", 0L),
                        annualInterestRate = obj.optDouble("annualInterestRate", 0.0),
                        minimumMonthlyPayment = obj.optLong("minimumMonthlyPayment", 0L),
                        dueDay = obj.optInt("dueDay", 1),
                        note = obj.optString("note", "")
                    )
                )
            }

            val chArr = root.optJSONArray("challenges") ?: JSONArray()
            if (chArr.length() > 0) {
                for (i in 0 until chArr.length()) {
                    val obj = chArr.getJSONObject(i)
                    dao.insertChallenge(
                        ChallengeEntity(
                            title = obj.getString("title"),
                            description = obj.optString("description", ""),
                            targetDays = obj.optInt("targetDays", 30),
                            completedDays = obj.optInt("completedDays", 0),
                            currentStreak = obj.optInt("currentStreak", 0),
                            bestStreak = obj.optInt("bestStreak", 0),
                            lastCheckInDateKey = obj.optString("lastCheckInDateKey", ""),
                            dailyRewardNote = obj.optString("dailyRewardNote", ""),
                            isBuiltIn = obj.optBoolean("isBuiltIn", false)
                        )
                    )
                }
            } else {
                dao.insertChallenges(defaultWealthChallenges())
            }
        }
        "Backup berhasil dipulihkan!"
    }
}
