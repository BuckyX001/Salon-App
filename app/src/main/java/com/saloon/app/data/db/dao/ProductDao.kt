package com.saloon.app.data.db.dao

import androidx.room.*
import com.saloon.app.data.db.entities.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM products WHERE is_deleted = 0 ORDER BY name ASC")
    fun getAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProductEntity)

    @Update
    suspend fun update(entity: ProductEntity)

    @Query(
        "UPDATE products SET is_deleted = 1, updated_at = :timestamp, synced = 0 WHERE id = :id"
    )
    suspend fun softDelete(id: String, timestamp: Long = System.currentTimeMillis())

    @Query(
        """
        UPDATE products
        SET current_stock = :stock, updated_at = :updatedAt, synced = 0
        WHERE id = :productId
        """
    )
    suspend fun updateStock(
        productId: String,
        stock: Double,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("UPDATE products SET low_stock_notified = :notified WHERE id = :productId")
    suspend fun setLowStockNotified(productId: String, notified: Boolean)

    @Query("SELECT * FROM products WHERE synced = 0 AND is_deleted = 0")
    suspend fun getUnsynced(): List<ProductEntity>

    @Query("UPDATE products SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}
