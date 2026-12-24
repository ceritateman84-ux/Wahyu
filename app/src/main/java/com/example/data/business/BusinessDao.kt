package com.example.data.business

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessDao {
    // Profile
    @Query("SELECT * FROM business_profile WHERE id = 1")
    fun observeProfile(): Flow<BusinessProfileEntity?>

    @Query("SELECT * FROM business_profile WHERE id = 1")
    suspend fun getProfileOnce(): BusinessProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: BusinessProfileEntity)

    // Products
    @Query("SELECT * FROM business_products ORDER BY name ASC")
    fun observeProducts(): Flow<List<BusinessProductEntity>>

    @Query("SELECT * FROM business_products WHERE id = :id")
    suspend fun getProductById(id: Long): BusinessProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: BusinessProductEntity): Long

    @Update
    suspend fun updateProduct(product: BusinessProductEntity)

    @Delete
    suspend fun deleteProduct(product: BusinessProductEntity)

    // Business Transactions
    @Query("SELECT * FROM business_transactions ORDER BY dateEpochMillis DESC, id DESC")
    fun observeTransactions(): Flow<List<BusinessTxEntity>>

    @Query("SELECT * FROM business_transactions ORDER BY dateEpochMillis DESC, id DESC")
    suspend fun getTransactionsOnce(): List<BusinessTxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: BusinessTxEntity): Long

    @Update
    suspend fun updateTransaction(tx: BusinessTxEntity)

    @Delete
    suspend fun deleteTransaction(tx: BusinessTxEntity)

    @Query("DELETE FROM business_transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM business_products")
    suspend fun clearProducts()
}
