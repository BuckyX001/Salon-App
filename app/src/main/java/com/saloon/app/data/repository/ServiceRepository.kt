package com.saloon.app.data.repository

import com.saloon.app.data.db.dao.ServiceTypeDao
import com.saloon.app.data.db.entities.ServiceProductCrossRef
import com.saloon.app.data.db.entities.ServiceProductRef
import com.saloon.app.data.db.entities.ServiceTypeEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServiceRepository @Inject constructor(
    private val serviceTypeDao: ServiceTypeDao
) {
    /** Reactive stream of active (non-deleted, enabled) services — for Home check-in grid. */
    fun getAllActiveServices(): Flow<List<ServiceTypeEntity>> =
        serviceTypeDao.getAllActiveEnabled()

    /** Reactive stream of all non-deleted services — for management screen. */
    fun getAllServices(): Flow<List<ServiceTypeEntity>> =
        serviceTypeDao.getAllActive()

    /** Reactive stream of distinct non-empty categories. */
    fun getDistinctCategories(): Flow<List<String>> =
        serviceTypeDao.getDistinctCategories()

    suspend fun getServiceById(id: String): ServiceTypeEntity? =
        serviceTypeDao.getById(id)

    /** Reactive product refs for a service — for editing. */
    fun getProductRefsForService(serviceId: String): Flow<List<ServiceProductRef>> =
        serviceTypeDao.getProductRefsForService(serviceId)

    /** One-shot product refs — used in check-in business logic. */
    suspend fun getProductRefsOnce(serviceId: String): List<ServiceProductRef> =
        serviceTypeDao.getProductRefsForServiceOnce(serviceId)

    /**
     * Upsert a service and atomically replace its product cross-refs.
     * Calling with an empty [productRefs] list clears all product links.
     */
    suspend fun saveService(
        entity: ServiceTypeEntity,
        productRefs: List<ServiceProductCrossRef>
    ) {
        serviceTypeDao.insert(entity)
        serviceTypeDao.deleteCrossRefsForService(entity.id)
        if (productRefs.isNotEmpty()) {
            serviceTypeDao.insertCrossRefs(productRefs)
        }
    }

    suspend fun deleteService(serviceId: String) {
        serviceTypeDao.softDelete(serviceId)
    }
}
