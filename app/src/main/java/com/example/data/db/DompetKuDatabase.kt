package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AssetEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.ChallengeEntity
import com.example.data.model.DebtEntity
import com.example.data.model.RecurringRuleEntity
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity

@Database(
    entities = [
        WalletEntity::class,
        TransactionEntity::class,
        RecurringRuleEntity::class,
        SavingsGoalEntity::class,
        BudgetEntity::class,
        AssetEntity::class,
        DebtEntity::class,
        ChallengeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DompetKuDatabase : RoomDatabase() {
    abstract fun dao(): DompetKuDao

    companion object {
        @Volatile
        private var INSTANCE: DompetKuDatabase? = null

        fun getInstance(context: Context): DompetKuDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DompetKuDatabase::class.java,
                    "dompetku_wealth.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
