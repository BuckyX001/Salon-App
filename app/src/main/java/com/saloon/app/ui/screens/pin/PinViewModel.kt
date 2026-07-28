package com.saloon.app.ui.screens.pin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saloon.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PinMode { LOADING, SET_PIN, ENTER_PIN }

data class PinUiState(
    val mode: PinMode = PinMode.LOADING,
    val enteredPin: String = "",
    val confirmPin: String = "",
    val isConfirming: Boolean = false,
    val error: String? = null,
    val isUnlocked: Boolean = false,
    val showResetDialog: Boolean = false
)

@HiltViewModel
class PinViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PinUiState())
    val uiState: StateFlow<PinUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val pinSet = settingsRepository.isPinSet.first()
            _uiState.update {
                it.copy(mode = if (pinSet) PinMode.ENTER_PIN else PinMode.SET_PIN)
            }
        }
    }

    fun onDigit(digit: Int) {
        val s = _uiState.value
        when (s.mode) {
            PinMode.LOADING -> Unit

            PinMode.SET_PIN -> {
                if (!s.isConfirming) {
                    if (s.enteredPin.length >= 4) return
                    val newPin = s.enteredPin + digit
                    _uiState.update { it.copy(enteredPin = newPin, error = null) }
                    if (newPin.length == 4) {
                        _uiState.update { it.copy(isConfirming = true) }
                    }
                } else {
                    if (s.confirmPin.length >= 4) return
                    val newConfirm = s.confirmPin + digit
                    _uiState.update { it.copy(confirmPin = newConfirm, error = null) }
                    if (newConfirm.length == 4) {
                        if (newConfirm == s.enteredPin) {
                            viewModelScope.launch {
                                settingsRepository.setPinHash(newConfirm)
                                _uiState.update { it.copy(isUnlocked = true) }
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    enteredPin = "",
                                    confirmPin = "",
                                    isConfirming = false,
                                    error = "PINs don't match — try again"
                                )
                            }
                        }
                    }
                }
            }

            PinMode.ENTER_PIN -> {
                if (s.enteredPin.length >= 4) return
                val newPin = s.enteredPin + digit
                _uiState.update { it.copy(enteredPin = newPin, error = null) }
                if (newPin.length == 4) {
                    viewModelScope.launch {
                        val correct = settingsRepository.verifyPin(newPin)
                        if (correct) {
                            _uiState.update { it.copy(isUnlocked = true) }
                        } else {
                            _uiState.update {
                                it.copy(enteredPin = "", error = "Incorrect PIN")
                            }
                        }
                    }
                }
            }
        }
    }

    fun onBackspace() {
        _uiState.update { s ->
            if (s.isConfirming)
                s.copy(confirmPin = s.confirmPin.dropLast(1))
            else
                s.copy(enteredPin = s.enteredPin.dropLast(1))
        }
    }

    fun onLongPressZero() {
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetDialog() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun confirmReset() {
        viewModelScope.launch {
            settingsRepository.resetPin()
            _uiState.value = PinUiState(mode = PinMode.SET_PIN)
        }
    }
}
