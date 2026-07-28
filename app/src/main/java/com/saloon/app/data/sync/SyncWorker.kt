package com.saloon.app.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.saloon.app.data.db.dao.StockAdjustmentDao
import com.saloon.app.data.db.dao.TransactionDao
import com.saloon.app.data.repository.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Background worker that pushes unsynced local records to Firestore
 * once a network connection is available.
 *
 * Triggered from [TransactionRepository] after every check-in; runs as
 * a unique, deduplicated KEEP job so multiple rapid check-ins don't pile up.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val transactionDao: TransactionDao,
    private val stockAdjustmentDao: StockAdjustmentDao,
    private val firestoreSync: FirestoreSync,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val WORK_NAME = "saloon_sync_work"
    }

    override suspend fun doWork(): Result {
        return try {
            val unsyncedTx = transactionDao.getUnsynced()
            firestoreSync.syncTransactions(unsyncedTx)
            unsyncedTx.forEach { transactionDao.markSynced(it.id) }

            val unsyncedAdj = stockAdjustmentDao.getUnsynced()
            firestoreSync.syncStockAdjustments(unsyncedAdj)
            unsyncedAdj.forEach { stockAdjustmentDao.markSynced(it.id) }

            settingsRepository.setLastSyncedAt(System.currentTimeMillis())

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
