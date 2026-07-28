package com.saloon.app.data.repository

import com.saloon.app.data.db.dao.ProductDao
import com.saloon.app.data.db.entities.ProductEntity
import com.saloon.app.data.db.entities.StockAdjustmentEntity
import com.saloon.app.data.db.dao.StockAdjustmentDao
import com.saloon.app.data.db.entities.StockReason
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val productDao: ProductDao,
    private val stockAdjustmentDao: StockAdjustmentDao
) {
    fun getAllProducts(): Flow<List<ProductEntity>> = productDao.getAll()

    suspend fun getProductById(id: String): ProductEntity? = productDao.getById(id)

    suspend fun saveProduct(entity: ProductEntity) = productDao.insert(entity)

    suspend fun deleteProduct(productId: String) = productDao.softDelete(productId)

    /**
     * Record a manual restock: updates the stock level and creates
     * a StockAdjustment record. Also resets the low-stock-notified flag
     * if stock rises above the threshold.
     */
    suspend fun restock(productId: String, quantity: Double): Boolean {
        val product = productDao.getById(productId) ?: return false
        val newStock = product.currentStock + quantity

        productDao.updateStock(productId, newStock)

        stockAdjustmentDao.insert(
            StockAdjustmentEntity(
                id = UUID.randomUUID().toString(),
                productId = productId,
                quantityChanged = quantity,
                reason = StockReason.MANUAL_RESTOCK
            )
        )

        if (newStock > product.lowStockThreshold && product.lowStockNotified) {
            productDao.setLowStockNotified(productId, false)
        }
        return true
    }

    /** Manual stock correction (e.g. physical count mismatch). */
    suspend fun adjustStock(productId: String, newAbsoluteStock: Double): Boolean {
        val product = productDao.getById(productId) ?: return false
        val delta = newAbsoluteStock - product.currentStock

        productDao.updateStock(productId, newAbsoluteStock)

        stockAdjustmentDao.insert(
            StockAdjustmentEntity(
                productId = productId,
                quantityChanged = delta,
                reason = StockReason.CORRECTION
            )
        )

        if (newAbsoluteStock > product.lowStockThreshold && product.lowStockNotified) {
            productDao.setLowStockNotified(productId, false)
        }
        return true
    }

    /**
     * Record a manual deduction/use: updates the stock level and creates
     * a StockAdjustment record.
     */
    suspend fun consumeStock(productId: String, quantity: Double): Boolean {
        val product = productDao.getById(productId) ?: return false
        val newStock = (product.currentStock - quantity).coerceAtLeast(0.0)

        productDao.updateStock(productId, newStock)

        stockAdjustmentDao.insert(
            StockAdjustmentEntity(
                id = UUID.randomUUID().toString(),
                productId = productId,
                quantityChanged = -quantity,
                reason = StockReason.CORRECTION
            )
        )
        return true
    }
}
