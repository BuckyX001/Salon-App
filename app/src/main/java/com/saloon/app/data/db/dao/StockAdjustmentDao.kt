package com.saloon.app.data.db.dao

import androidx.room.*
import com.saloon.app.data.db.entities.StockAdjustmentEntity

@Dao
interface StockAdjustmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StockAdjustmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<StockAdjustmentEntity>)

    @Query("SELECT * FROM stock_adjustments WHERE transaction_id = :transactionId")
    suspend fun getByTransactionId(transactionId: String): List<StockAdjustmentEntity>

    @Query("DELETE FROM stock_adjustments WHERE transaction_id = :transactionId")
    suspend fun deleteByTransactionId(transactionId: String)

    @Query("SELECT * FROM stock_adjustments WHERE synced = 0")
    suspend fun getUnsynced(): List<StockAdjustmentEntity>

    @Query("UPDATE stock_adjustments SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}
