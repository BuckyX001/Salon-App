package com.saloon.app.data.repository

import android.content.Context
import com.saloon.app.data.db.dao.ProductDao
import com.saloon.app.data.db.dao.ServiceTypeDao
import com.saloon.app.data.db.dao.StockAdjustmentDao
import com.saloon.app.data.db.dao.TransactionDao
import com.saloon.app.data.db.entities.DailyStats
import com.saloon.app.data.db.entities.StockAdjustmentEntity
import com.saloon.app.data.db.entities.StockReason
import com.saloon.app.data.db.entities.TransactionEntity
import com.saloon.app.notifications.NotificationHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val stockAdjustmentDao: StockAdjustmentDao,
    private val serviceTypeDao: ServiceTypeDao,
    private val productDao: ProductDao,
    private val notificationHelper: NotificationHelper,
    private val settingsRepository: SettingsRepository
) {
    fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.getAllActive()

    fun getTodayCount(): Flow<Int> = transactionDao.getTodayCount()
    fun getTodayEarnings(): Flow<Long> = transactionDao.getTodayEarnings()
    fun getThisMonthCount(): Flow<Int> = transactionDao.getThisMonthCount()
    fun getThisMonthEarnings(): Flow<Long> = transactionDao.getThisMonthEarnings()
    fun getUnsyncedCount(): Flow<Int> = transactionDao.getUnsyncedCount()

    fun getDailyStats(days: Int): Flow<List<DailyStats>> {
        val cutoff = System.currentTimeMillis() - days * 24L * 60 * 60 * 1000
        return transactionDao.getDailyStats(cutoff)
    }

    /**
     * Core check-in flow:
     * 1. Insert Transaction
     * 2. Deduct linked product stock
     * 3. Record StockAdjustment per product
     * 4. Fire low-stock notification if threshold crossed (once per crossing)
     * 5. Schedule background sync
     *
     * @return The new transaction's ID (used for the undo button).
     */
    suspend fun checkIn(serviceId: String): String {
        val service = serviceTypeDao.getById(serviceId)
            ?: throw IllegalArgumentException("Service $serviceId not found")
        val productRefs = serviceTypeDao.getProductRefsForServiceOnce(serviceId)

        val transactionId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        transactionDao.insert(
            TransactionEntity(
                id = transactionId,
                serviceTypeId = serviceId,
                serviceTypeName = service.name,
                priceCharged = service.priceRupees,
                timestamp = now
            )
        )

        val notificationsEnabled = settingsRepository.lowStockNotificationsEnabled.first()

        productRefs.forEach { ref ->
            val product = productDao.getById(ref.productId) ?: return@forEach
            val newStock = product.currentStock - ref.quantityPerUse

            productDao.updateStock(ref.productId, newStock)

            stockAdjustmentDao.insert(
                StockAdjustmentEntity(
                    productId = ref.productId,
                    quantityChanged = -ref.quantityPerUse,
                    reason = StockReason.SERVICE_USE,
                    transactionId = transactionId,
                    timestamp = now
                )
            )

            // Low-stock notification — only once per threshold crossing
            if (notificationsEnabled &&
                newStock <= product.lowStockThreshold &&
                !product.lowStockNotified
            ) {
                notificationHelper.postLowStockNotification(
                    productName = product.name,
                    currentStock = newStock,
                    unit = product.unit
                )
                productDao.setLowStockNotified(ref.productId, true)
            }
        }

        scheduleSyncWork()
        return transactionId
    }

    /**
     * Delete (soft) a transaction and reverse all linked stock deductions.
     * Called from both Undo Last and the History screen's delete action.
     */
    suspend fun deleteTransaction(transactionId: String) {
        val adjustments = stockAdjustmentDao.getByTransactionId(transactionId)

        adjustments.forEach { adj ->
            val product = productDao.getById(adj.productId) ?: return@forEach
            // adj.quantityChanged is negative for deductions → subtracting restores stock
            val restoredStock = product.currentStock - adj.quantityChanged
            productDao.updateStock(adj.productId, restoredStock)

            if (restoredStock > product.lowStockThreshold && product.lowStockNotified) {
                productDao.setLowStockNotified(adj.productId, false)
            }
        }

        stockAdjustmentDao.deleteByTransactionId(transactionId)
        transactionDao.softDelete(transactionId)
    }

    /**
     * Edit a transaction's service type in-place:
     * reverses old stock effects, updates the record, applies new stock effects.
     * The original timestamp is preserved.
     */
    suspend fun changeTransactionService(transactionId: String, newServiceId: String) {
        val transaction = transactionDao.getById(transactionId) ?: return
        val newService = serviceTypeDao.getById(newServiceId) ?: return

        // 1. Reverse old stock deductions
        val oldAdjustments = stockAdjustmentDao.getByTransactionId(transactionId)
        oldAdjustments.forEach { adj ->
            val product = productDao.getById(adj.productId) ?: return@forEach
            val restoredStock = product.currentStock - adj.quantityChanged
            productDao.updateStock(adj.productId, restoredStock)
            if (restoredStock > product.lowStockThreshold && product.lowStockNotified) {
                productDao.setLowStockNotified(adj.productId, false)
            }
        }
        stockAdjustmentDao.deleteByTransactionId(transactionId)

        // 2. Update transaction record
        transactionDao.update(
            transaction.copy(
                serviceTypeId = newServiceId,
                serviceTypeName = newService.name,
                priceCharged = newService.priceRupees,
                synced = false,
                updatedAt = System.currentTimeMillis()
            )
        )

        // 3. Apply new stock deductions
        val newProductRefs = serviceTypeDao.getProductRefsForServiceOnce(newServiceId)
        val now = System.currentTimeMillis()
        val notificationsEnabled = settingsRepository.lowStockNotificationsEnabled.first()

        newProductRefs.forEach { ref ->
            val product = productDao.getById(ref.productId) ?: return@forEach
            val newStock = product.currentStock - ref.quantityPerUse
            productDao.updateStock(ref.productId, newStock)

            stockAdjustmentDao.insert(
                StockAdjustmentEntity(
                    productId = ref.productId,
                    quantityChanged = -ref.quantityPerUse,
                    reason = StockReason.SERVICE_USE,
                    transactionId = transactionId,
                    timestamp = now
                )
            )

            if (notificationsEnabled &&
                newStock <= product.lowStockThreshold &&
                !product.lowStockNotified
            ) {
                notificationHelper.postLowStockNotification(product.name, newStock, product.unit)
                productDao.setLowStockNotified(ref.productId, true)
            }
        }

        scheduleSyncWork()
    }

    private fun scheduleSyncWork() {
        // Sync has been removed — this is a no-op kept for future extensibility.
    }
}
