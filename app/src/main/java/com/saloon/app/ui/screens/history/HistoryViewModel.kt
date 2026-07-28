package com.saloon.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saloon.app.data.db.entities.ServiceTypeEntity
import com.saloon.app.data.db.entities.TransactionEntity
import com.saloon.app.data.repository.ServiceRepository
import com.saloon.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class HistoryUiState(
    val groupedTransactions: List<Pair<String, List<TransactionEntity>>> = emptyList(),
    val availableServices: List<ServiceTypeEntity> = emptyList(),
    val editingTransaction: TransactionEntity? = null,
    val isEditSheetOpen: Boolean = false,
    val showDeleteDialog: String? = null, // transaction id
    val totalEarnings: Long = 0L,
    val totalCount: Int = 0
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val serviceRepository: ServiceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    init {
        viewModelScope.launch {
            combine(
                transactionRepository.getAllTransactions(),
                serviceRepository.getAllServices()
            ) { transactions, services ->
                Pair(transactions, services)
            }.collect { (transactions, services) ->
                val grouped = transactions
                    .groupBy { dateFormatter.format(Date(it.timestamp)) }
                    .entries
                    .map { (date, txList) -> Pair(date, txList) }

                _uiState.update {
                    it.copy(
                        groupedTransactions = grouped,
                        availableServices = services,
                        totalCount = transactions.size,
                        totalEarnings = transactions.sumOf { tx -> tx.priceCharged }
                    )
                }
            }
        }
    }

    fun openEditSheet(transaction: TransactionEntity) {
        _uiState.update { it.copy(editingTransaction = transaction, isEditSheetOpen = true) }
    }

    fun closeEditSheet() {
        _uiState.update { it.copy(isEditSheetOpen = false, editingTransaction = null) }
    }

    fun changeService(transactionId: String, newServiceId: String) {
        viewModelScope.launch {
            transactionRepository.changeTransactionService(transactionId, newServiceId)
            closeEditSheet()
        }
    }

    fun requestDelete(transactionId: String) {
        _uiState.update { it.copy(showDeleteDialog = transactionId) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(showDeleteDialog = null) }
    }

    fun confirmDelete() {
        val id = _uiState.value.showDeleteDialog ?: return
        viewModelScope.launch {
            transactionRepository.deleteTransaction(id)
            _uiState.update { it.copy(showDeleteDialog = null, isEditSheetOpen = false) }
        }
    }
}
