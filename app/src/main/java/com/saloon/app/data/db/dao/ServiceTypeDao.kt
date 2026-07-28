package com.saloon.app.data.db.dao

import androidx.room.*
import com.saloon.app.data.db.entities.ServiceProductCrossRef
import com.saloon.app.data.db.entities.ServiceProductRef
import com.saloon.app.data.db.entities.ServiceTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceTypeDao {

    /** All non-deleted services (active and inactive), for management screens. */
    @Query("SELECT * FROM service_types WHERE is_deleted = 0 ORDER BY name ASC")
    fun getAllActive(): Flow<List<ServiceTypeEntity>>

    /** Only active + non-deleted services, for the Home check-in grid. */
    @Query("SELECT * FROM service_types WHERE is_deleted = 0 AND is_active = 1 ORDER BY name ASC")
    fun getAllActiveEnabled(): Flow<List<ServiceTypeEntity>>

    /** Distinct non-empty categories, alphabetically sorted. */
    @Query("SELECT DISTINCT category FROM service_types WHERE is_deleted = 0 AND category != '' ORDER BY category ASC")
    fun getDistinctCategories(): Flow<List<String>>

    @Query("SELECT * FROM service_types WHERE id = :id")
    suspend fun getById(id: String): ServiceTypeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ServiceTypeEntity)

    @Update
    suspend fun update(entity: ServiceTypeEntity)

    @Query(
        "UPDATE service_types SET is_deleted = 1, updated_at = :timestamp, synced = 0 WHERE id = :id"
    )
    suspend fun softDelete(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM service_types WHERE synced = 0")
    suspend fun getUnsynced(): List<ServiceTypeEntity>

    @Query(
        "UPDATE service_types SET synced = 1 WHERE id = :id"
    )
    suspend fun markSynced(id: String)

    // ── Cross-ref operations ────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRefs(crossRefs: List<ServiceProductCrossRef>)

    @Query("DELETE FROM service_product_cross_ref WHERE service_type_id = :serviceId")
    suspend fun deleteCrossRefsForService(serviceId: String)

    @Query("SELECT * FROM service_product_cross_ref WHERE service_type_id = :serviceId")
    suspend fun getCrossRefsForService(serviceId: String): List<ServiceProductCrossRef>

    /** Reactive — used in management screens. */
    @Query(
        """
        SELECT spcr.product_id, p.name AS product_name, p.unit,
               spcr.quantity_per_use, p.current_stock
        FROM service_product_cross_ref spcr
        JOIN products p ON spcr.product_id = p.id
        WHERE spcr.service_type_id = :serviceId AND p.is_deleted = 0
        """
    )
    fun getProductRefsForService(serviceId: String): Flow<List<ServiceProductRef>>

    /** One-shot — used in check-in business logic. */
    @Query(
        """
        SELECT spcr.product_id, p.name AS product_name, p.unit,
               spcr.quantity_per_use, p.current_stock
        FROM service_product_cross_ref spcr
        JOIN products p ON spcr.product_id = p.id
        WHERE spcr.service_type_id = :serviceId AND p.is_deleted = 0
        """
    )
    suspend fun getProductRefsForServiceOnce(serviceId: String): List<ServiceProductRef>
}
