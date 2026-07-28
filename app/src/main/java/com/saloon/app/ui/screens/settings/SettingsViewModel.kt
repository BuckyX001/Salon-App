package com.saloon.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saloon.app.data.repository.SettingsRepository
import com.saloon.app.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class SettingsUiState(
    val lowStockNotificationsEnabled: Boolean = true,
    val unsyncedCount: Int = 0,
    val lastSyncedAt: Long = 0L,
    val lastSyncedLabel: String = "Never",
    val themeMode: Int = 0,
    // Change PIN flow
    val isPinChangeSheetOpen: Boolean = false,
    val changePinStep: ChangePinStep = ChangePinStep.VERIFY_OLD,
    val changePinEntry: String = "",
    val changePinError: String? = null
)

enum class ChangePinStep { VERIFY_OLD, ENTER_NEW, CONFIRM_NEW }

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _newPin = MutableStateFlow("")
    private val dateFormatter = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.lowStockNotificationsEnabled,
                transactionRepository.getUnsyncedCount(),
                settingsRepository.lastSyncedAt,
                settingsRepository.themeMode
            ) { notif, unsynced, syncedAt, theme ->
                arrayOf(notif, unsynced, syncedAt, theme)
            }.collect { values ->
                val notif = values[0] as Boolean
                val unsynced = values[1] as Int
                val syncedAt = values[2] as Long
                val theme = values[3] as Int
                _uiState.update {
                    it.copy(
                        lowStockNotificationsEnabled = notif,
                        unsyncedCount = unsynced,
                        lastSyncedAt = syncedAt,
                        lastSyncedLabel = if (syncedAt == 0L) "Never"
                        else dateFormatter.format(Date(syncedAt)),
                        themeMode = theme
                    )
                }
            }
        }
    }

    fun toggleLowStockNotifications(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setLowStockNotificationsEnabled(enabled)
        }
    }

    fun setThemeMode(mode: Int) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    // ── Change PIN flow ──────────────────────────────────────────────────────

    fun openPinChangeSheet() {
        _uiState.update {
            it.copy(
                isPinChangeSheetOpen = true,
                changePinStep = ChangePinStep.VERIFY_OLD,
                changePinEntry = "",
                changePinError = null
            )
        }
        _newPin.value = ""
    }

    fun closePinChangeSheet() {
        _uiState.update { it.copy(isPinChangeSheetOpen = false) }
    }

    fun onChangePinDigit(digit: Int) {
        val s = _uiState.value
        if (s.changePinEntry.length >= 4) return
        val newEntry = s.changePinEntry + digit
        _uiState.update { it.copy(changePinEntry = newEntry, changePinError = null) }
        if (newEntry.length == 4) {
            processChangePinEntry(newEntry, s.changePinStep)
        }
    }

    fun onChangePinBackspace() {
        _uiState.update { it.copy(changePinEntry = it.changePinEntry.dropLast(1)) }
    }

    private fun processChangePinEntry(entry: String, step: ChangePinStep) {
        viewModelScope.launch {
            when (step) {
                ChangePinStep.VERIFY_OLD -> {
                    val correct = settingsRepository.verifyPin(entry)
                    if (correct) {
                        _uiState.update {
                            it.copy(
                                changePinStep = ChangePinStep.ENTER_NEW,
                                changePinEntry = ""
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(changePinEntry = "", changePinError = "Incorrect PIN")
                        }
                    }
                }
                ChangePinStep.ENTER_NEW -> {
                    _newPin.value = entry
                    _uiState.update {
                        it.copy(
                            changePinStep = ChangePinStep.CONFIRM_NEW,
                            changePinEntry = ""
                        )
                    }
                }
                ChangePinStep.CONFIRM_NEW -> {
                    if (entry == _newPin.value) {
                        settingsRepository.setPinHash(entry)
                        closePinChangeSheet()
                    } else {
                        _newPin.value = ""
                        _uiState.update {
                            it.copy(
                                changePinStep = ChangePinStep.ENTER_NEW,
                                changePinEntry = "",
                                changePinError = "PINs don't match — re-enter new PIN"
                            )
                        }
                    }
                }
            }
        }
    }
}
