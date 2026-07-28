package com.saloon.app.ui.screens.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saloon.app.data.db.entities.ProductEntity
import com.saloon.app.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ProductsUiState(
    val products: List<ProductEntity> = emptyList(),
    val categories: List<String> = emptyList(),
    val editingProduct: ProductEntity? = null,
    val isEditSheetOpen: Boolean = false,
    val restockProductId: String? = null,
    val isRestockSheetOpen: Boolean = false,
    val useProductId: String? = null,
    val isUseSheetOpen: Boolean = false,
    val showDeleteDialog: String? = null
)

@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState: StateFlow<ProductsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            productRepository.getAllProducts().collect { products ->
                val categories = products.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
                _uiState.update { it.copy(products = products, categories = categories) }
            }
        }
    }

    fun openAddSheet() {
        _uiState.update {
            it.copy(
                editingProduct = ProductEntity(
                    name = "", unit = "pcs", category = "", currentStock = 0.0, lowStockThreshold = 0.0
                ),
                isEditSheetOpen = true
            )
        }
    }

    fun openEditSheet(product: ProductEntity) {
        _uiState.update { it.copy(editingProduct = product, isEditSheetOpen = true) }
    }

    fun closeEditSheet() {
        _uiState.update { it.copy(isEditSheetOpen = false, editingProduct = null) }
    }

    fun saveProduct(
        name: String,
        unit: String,
        category: String,
        currentStock: Double,
        lowStockThreshold: Double
    ) {
        val current = _uiState.value.editingProduct ?: return
        viewModelScope.launch {
            productRepository.saveProduct(
                current.copy(
                    id = current.id.ifEmpty { UUID.randomUUID().toString() },
                    name = name.trim(),
                    unit = unit.trim(),
                    category = category.trim(),
                    currentStock = currentStock,
                    lowStockThreshold = lowStockThreshold,
                    synced = false,
                    updatedAt = System.currentTimeMillis()
                )
            )
            closeEditSheet()
        }
    }

    fun openRestockSheet(productId: String) {
        _uiState.update { it.copy(restockProductId = productId, isRestockSheetOpen = true) }
    }

    fun closeRestockSheet() {
        _uiState.update { it.copy(isRestockSheetOpen = false, restockProductId = null) }
    }

    fun confirmRestock(quantity: Double) {
        val productId = _uiState.value.restockProductId ?: return
        viewModelScope.launch {
            productRepository.restock(productId, quantity)
            closeRestockSheet()
        }
    }

    fun openUseSheet(productId: String) {
        _uiState.update { it.copy(useProductId = productId, isUseSheetOpen = true) }
    }

    fun closeUseSheet() {
        _uiState.update { it.copy(isUseSheetOpen = false, useProductId = null) }
    }

    fun confirmUse(quantity: Double) {
        val productId = _uiState.value.useProductId ?: return
        viewModelScope.launch {
            productRepository.consumeStock(productId, quantity)
            closeUseSheet()
        }
    }

    fun requestDelete(productId: String) {
        _uiState.update { it.copy(showDeleteDialog = productId) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = null) }
    }

    fun confirmDelete() {
        val productId = _uiState.value.showDeleteDialog ?: return
        viewModelScope.launch {
            productRepository.deleteProduct(productId)
            _uiState.update { it.copy(showDeleteDialog = null) }
        }
    }
}
