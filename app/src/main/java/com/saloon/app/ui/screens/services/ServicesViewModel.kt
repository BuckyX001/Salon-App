package com.saloon.app.ui.screens.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saloon.app.data.db.entities.ProductEntity
import com.saloon.app.data.db.entities.ServiceProductCrossRef
import com.saloon.app.data.db.entities.ServiceProductRef
import com.saloon.app.data.db.entities.ServiceTypeEntity
import com.saloon.app.data.repository.ProductRepository
import com.saloon.app.data.repository.ServiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ServicesUiState(
    val services: List<ServiceTypeEntity> = emptyList(),
    val categories: List<String> = emptyList(),
    val allProducts: List<ProductEntity> = emptyList(),
    val editingService: ServiceTypeEntity? = null,
    val editingProductRefs: List<ServiceProductRef> = emptyList(),
    val isSheetOpen: Boolean = false,
    val showDeleteDialog: String? = null // service id pending delete
)

@HiltViewModel
class ServicesViewModel @Inject constructor(
    private val serviceRepository: ServiceRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServicesUiState())
    val uiState: StateFlow<ServicesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                serviceRepository.getAllServices(),
                serviceRepository.getDistinctCategories(),
                productRepository.getAllProducts()
            ) { services, categories, products ->
                Triple(services, categories, products)
            }.collect { (services, categories, products) ->
                _uiState.update {
                    it.copy(
                        services = services,
                        categories = categories,
                        allProducts = products
                    )
                }
            }
        }
    }

    fun openAddSheet() {
        _uiState.update {
            it.copy(
                editingService = ServiceTypeEntity(name = "", priceRupees = 0L, category = ""),
                editingProductRefs = emptyList(),
                isSheetOpen = true
            )
        }
    }

    fun openEditSheet(service: ServiceTypeEntity) {
        viewModelScope.launch {
            val productRefs = serviceRepository.getProductRefsOnce(service.id)
            _uiState.update {
                it.copy(
                    editingService = service,
                    editingProductRefs = productRefs,
                    isSheetOpen = true
                )
            }
        }
    }

    fun closeSheet() {
        _uiState.update { it.copy(isSheetOpen = false, editingService = null) }
    }

    fun saveService(
        name: String,
        priceRupees: Long,
        category: String,
        productRefs: List<ServiceProductCrossRef>
    ) {
        val current = _uiState.value.editingService ?: return
        viewModelScope.launch {
            val entity = current.copy(
                id = if (current.id.isEmpty()) UUID.randomUUID().toString() else current.id,
                name = name.trim(),
                category = category.trim(),
                priceRupees = priceRupees,
                synced = false,
                updatedAt = System.currentTimeMillis()
            )
            serviceRepository.saveService(entity, productRefs)
            closeSheet()
        }
    }

    fun toggleActive(service: ServiceTypeEntity) {
        viewModelScope.launch {
            serviceRepository.saveService(
                service.copy(isActive = !service.isActive, updatedAt = System.currentTimeMillis()),
                productRefs = serviceRepository.getProductRefsOnce(service.id)
                    .map {
                        ServiceProductCrossRef(
                            serviceTypeId = service.id,
                            productId = it.productId,
                            quantityPerUse = it.quantityPerUse
                        )
                    }
            )
        }
    }

    fun requestDelete(serviceId: String) {
        _uiState.update { it.copy(showDeleteDialog = serviceId) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = null) }
    }

    fun confirmDelete() {
        val serviceId = _uiState.value.showDeleteDialog ?: return
        viewModelScope.launch {
            serviceRepository.deleteService(serviceId)
            _uiState.update { it.copy(showDeleteDialog = null) }
        }
    }
}
