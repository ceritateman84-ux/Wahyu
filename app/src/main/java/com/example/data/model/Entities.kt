package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

object WalletType {
    const val CASH = "cash"
    const val BANK = "bank"
    const val EWALLET = "ewallet"
    const val INVESTMENT = "investment"
    const val CREDIT = "credit"
    const val OTHER = "other"

    val all = listOf(CASH, BANK, EWALLET, INVESTMENT, CREDIT, OTHER)

    fun label(type: String): String = when (type) {
        CASH -> "Tunai"
        BANK -> "Bank"
        EWALLET -> "E-Wallet"
        INVESTMENT -> "Investasi"
        CREDIT -> "Kartu Kredit"
        else -> "Lainnya"
    }
}

object TransactionType {
    const val EXPENSE = "expense"
    const val INCOME = "income"
    const val TRANSFER = "transfer"
}

object AssetCategory {
    const val MUTUAL_FUND = "Reksa Dana"
    const val STOCKS = "Saham"
    const val BOND = "SBN / Obligasi"
    const val GOLD = "Emas"
    const val DEPOSIT = "Deposito"
    const val CRYPTO = "Kripto"
    const val PROPERTY = "Properti"
    const val OTHER = "Lainnya"

    val all = listOf(MUTUAL_FUND, STOCKS, BOND, GOLD, DEPOSIT, CRYPTO, PROPERTY, OTHER)
}

object RecurrenceFreq {
    const val DAILY = "daily"
    const val WEEKLY = "weekly"
    const val MONTHLY = "monthly"

    fun label(freq: String): String = when (freq) {
        DAILY -> "Harian"
        WEEKLY -> "Mingguan"
        else -> "Bulanan"
    }
}

object DebtStrategy {
    const val AVALANCHE = "avalanche"
    const val SNOWBALL = "snowball"
}

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = WalletType.BANK,
    val balance: Long = 0L,
    val colorHex: Long = 0xFF0B6B4FL,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // income, expense, transfer
    val amount: Long,
    val category: String,
    val walletId: Long,
    val toWalletId: Long? = null,
    val dateEpochMillis: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring_rules")
data class RecurringRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // income or expense
    val amount: Long,
    val category: String,
    val walletId: Long,
    val note: String = "",
    val frequency: String = RecurrenceFreq.MONTHLY,
    val nextDueEpochMillis: Long,
    val active: Boolean = true
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Long,
    val savedAmount: Long = 0L,
    val deadlineEpochMillis: Long? = null,
    val colorHex: Long = 0xFF0B6B4FL,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val category: String,
    val limitAmount: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val costBasis: Long,
    val currentValue: Long,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val remainingAmount: Long,
    val annualInterestRate: Double = 0.0,
    val minimumMonthlyPayment: Long = 0L,
    val dueDay: Int = 1,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val targetDays: Int = 30,
    val completedDays: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastCheckInDateKey: String = "",
    val dailyRewardNote: String = "",
    val isBuiltIn: Boolean = false
)
