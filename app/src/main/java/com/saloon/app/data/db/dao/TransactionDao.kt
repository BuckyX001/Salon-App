package com.saloon.app.data.db.dao

import androidx.room.*
import com.saloon.app.data.db.entities.DailyStats
import com.saloon.app.data.db.entities.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TransactionEntity)

    @Update
    suspend fun update(entity: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE is_deleted = 0 ORDER BY timestamp DESC")
    fun getAllActive(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: String): TransactionEntity?

    @Query(
        "UPDATE transactions SET is_deleted = 1, updated_at = :timestamp, synced = 0 WHERE id = :id"
    )
    suspend fun softDelete(id: String, timestamp: Long = System.currentTimeMillis())

    // ── Today's stats ───────────────────────────────────────────────────────

    @Query(
        """
        SELECT COUNT(*) FROM transactions
        WHERE is_deleted = 0
        AND date(timestamp / 1000, 'unixepoch', 'localtime') = date('now', 'localtime')
        """
    )
    fun getTodayCount(): Flow<Int>

    @Query(
        """
        SELECT COALESCE(SUM(price_charged), 0) FROM transactions
        WHERE is_deleted = 0
        AND date(timestamp / 1000, 'unixepoch', 'localtime') = date('now', 'localtime')
        """
    )
    fun getTodayEarnings(): Flow<Long>

    // ── Month stats ─────────────────────────────────────────────────────────

    @Query(
        """
        SELECT COUNT(*) FROM transactions
        WHERE is_deleted = 0
        AND strftime('%Y-%m', datetime(timestamp / 1000, 'unixepoch', 'localtime'))
            = strftime('%Y-%m', datetime('now', 'localtime'))
        """
    )
    fun getThisMonthCount(): Flow<Int>

    @Query(
        """
        SELECT COALESCE(SUM(price_charged), 0) FROM transactions
        WHERE is_deleted = 0
        AND strftime('%Y-%m', datetime(timestamp / 1000, 'unixepoch', 'localtime'))
            = strftime('%Y-%m', datetime('now', 'localtime'))
        """
    )
    fun getThisMonthEarnings(): Flow<Long>

    // ── Chart data ──────────────────────────────────────────────────────────

    @Query(
        """
        SELECT
            date(timestamp / 1000, 'unixepoch', 'localtime') AS date_label,
            COUNT(*)                                          AS count,
            COALESCE(SUM(price_charged), 0)                  AS earnings
        FROM transactions
        WHERE is_deleted = 0 AND timestamp >= :startTimestamp
        GROUP BY date_label
        ORDER BY date_label ASC
        """
    )
    fun getDailyStats(startTimestamp: Long): Flow<List<DailyStats>>

    // ── Sync ────────────────────────────────────────────────────────────────

    @Query("SELECT * FROM transactions WHERE synced = 0")
    suspend fun getUnsynced(): List<TransactionEntity>

    @Query("SELECT COUNT(*) FROM transactions WHERE synced = 0 AND is_deleted = 0")
    fun getUnsyncedCount(): Flow<Int>

    @Query("UPDATE transactions SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}
