package com.saloon.app.data.sync

import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.saloon.app.data.db.entities.StockAdjustmentEntity
import com.saloon.app.data.db.entities.TransactionEntity
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin wrapper around Firebase Firestore for background sync.
 *
 * TODO: Replace app/google-services.json with your real Firebase project config.
 *       Until then, all sync calls are no-ops (the app works fully offline).
 */
@Singleton
class FirestoreSync @Inject constructor() {

    /**
     * Lazily obtain a Firestore instance. Returns null if Firebase is not
     * configured (placeholder google-services.json), so sync silently skips.
     */
    private val db: FirebaseFirestore? = runCatching {
        FirebaseApp.getInstance()
        FirebaseFirestore.getInstance()
    }.onFailure {
        Log.w(TAG, "Firebase not configured — sync disabled. Replace google-services.json.")
    }.getOrNull()

    suspend fun syncTransactions(transactions: List<TransactionEntity>) {
        val firestore = db ?: return
        transactions.forEach { tx ->
            runCatching {
                firestore.collection("transactions")
                    .document(tx.id)
                    .set(tx.toMap())
                    .await()
            }.onFailure { Log.e(TAG, "Failed to sync transaction ${tx.id}", it) }
        }
    }

    suspend fun syncStockAdjustments(adjustments: List<StockAdjustmentEntity>) {
        val firestore = db ?: return
        adjustments.forEach { adj ->
            runCatching {
                firestore.collection("stock_adjustments")
                    .document(adj.id)
                    .set(adj.toMap())
                    .await()
            }.onFailure { Log.e(TAG, "Failed to sync adjustment ${adj.id}", it) }
        }
    }

    private fun TransactionEntity.toMap() = mapOf(
        "id" to id,
        "serviceTypeId" to serviceTypeId,
        "serviceTypeName" to serviceTypeName,
        "priceCharged" to priceCharged,
        "timestamp" to timestamp,
        "isDeleted" to isDeleted,
        "updatedAt" to updatedAt
    )

    private fun StockAdjustmentEntity.toMap() = mapOf(
        "id" to id,
        "productId" to productId,
        "quantityChanged" to quantityChanged,
        "reason" to reason.name,
        "timestamp" to timestamp,
        "transactionId" to transactionId
    )

    companion object {
        private const val TAG = "FirestoreSync"
    }
}
