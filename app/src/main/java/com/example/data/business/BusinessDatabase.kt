package com.example.data.business

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Database khusus USAHA / DAGANGAN yang terpisah 100% dari dompetku_wealth.db (keuangan pribadi).
 * Menjaga data pribadi & usaha tidak pernah tercampur, sekaligus menjaga kompatibilitas update APK.
 */
@Database(
    entities = [
        BusinessProfileEntity::class,
        BusinessProductEntity::class,
        BusinessTxEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BusinessDatabase : RoomDatabase() {
    abstract fun dao(): BusinessDao

    companion object {
        @Volatile
        private var INSTANCE: BusinessDatabase? = null

        fun getInstance(context: Context): BusinessDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BusinessDatabase::class.java,
                    "dompetku_business.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
