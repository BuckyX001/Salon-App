package com.saloon.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saloon.app.data.db.entities.ServiceTypeEntity
import com.saloon.app.data.repository.ServiceRepository
import com.saloon.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val allServices: List<ServiceTypeEntity> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = "Hair",
    val todayCount: Int = 0,
    val todayEarnings: Long = 0L,
    val isCheckingIn: Boolean = false,
    val checkInSuccess: String? = null,
    val checkInPrice: Long? = null,
    val error: String? = null
) {
    /** Services currently visible in the grid (respects selectedCategory filter). */
    val services: List<ServiceTypeEntity>
        get() = if (selectedCategory == null) allServices
                else allServices.filter { it.category == selectedCategory }
}

private data class HomeData(
    val services: List<ServiceTypeEntity>,
    val categories: List<String>,
    val count: Int,
    val earnings: Long
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val serviceRepository: ServiceRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                serviceRepository.getAllActiveServices(),
                serviceRepository.getDistinctCategories(),
                transactionRepository.getTodayCount(),
                transactionRepository.getTodayEarnings()
            ) { services, categories, count, earnings ->
                HomeData(services, categories, count, earnings)
            }.collect { data ->
                _uiState.update {
                    it.copy(
                        allServices = data.services,
                        categories = data.categories.sortedByDescending { it.equals("Hair", ignoreCase = true) },
                        todayCount = data.count,
                        todayEarnings = data.earnings
                    )
                }
            }
        }
    }

    fun selectCategory(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun checkIn(service: ServiceTypeEntity) {
        if (_uiState.value.isCheckingIn) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingIn = true, error = null) }
            try {
                transactionRepository.checkIn(service.id)
                _uiState.update {
                    it.copy(
                        isCheckingIn = false,
                        checkInSuccess = service.name,
                        checkInPrice = service.priceRupees
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isCheckingIn = false, error = "Check-in failed: ${e.message}")
                }
            }
        }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(checkInSuccess = null, checkInPrice = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
