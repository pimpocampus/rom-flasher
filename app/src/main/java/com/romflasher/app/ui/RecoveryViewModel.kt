package com.romflasher.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romflasher.app.data.models.Recovery
import com.romflasher.app.data.repository.AdbRepository
import com.romflasher.app.data.repository.RebootMode
import com.romflasher.app.data.repository.RecoveryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecoveryUiState(
    val recoveries: List<Recovery> = emptyList(),
    val isLoading: Boolean = false,
    val isInstalling: Boolean = false,
    val progressPercent: Int = 0,
    val currentStep: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class RecoveryViewModel @Inject constructor(
    private val recoveryRepository: RecoveryRepository,
    private val adbRepository: AdbRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecoveryUiState())
    val uiState: StateFlow<RecoveryUiState> = _uiState.asStateFlow()

    private val _deviceCodename = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            @OptIn(ExperimentalCoroutinesApi::class)
            _deviceCodename.flatMapLatest { codename ->
                recoveryRepository.getRecoveries(codename)
            }.collect { recoveries ->
                _uiState.update { it.copy(recoveries = recoveries) }
            }
        }
    }

    fun setDeviceCodename(codename: String?) {
        _deviceCodename.value = codename
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            recoveryRepository.refreshRecoveries(codename)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun installRecovery(recovery: Recovery) {
        val device = adbRepository.connectedDevice.value ?: run {
            _uiState.update { it.copy(errorMessage = "No device connected") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isInstalling = true, progressPercent = 0, errorMessage = null) }

            try {
                _uiState.update { it.copy(currentStep = "Rebooting to fastboot…", progressPercent = 10) }
                adbRepository.rebootDevice(device.serial, RebootMode.FASTBOOT)

                _uiState.update { it.copy(currentStep = "Flashing recovery…", progressPercent = 40) }
                adbRepository.fastbootFlash(device.serial, "recovery", recovery.downloadUrl) { percent ->
                    _uiState.update { it.copy(progressPercent = 40 + (percent * 0.5).toInt()) }
                }

                _uiState.update { it.copy(currentStep = "Rebooting to recovery…", progressPercent = 95) }
                adbRepository.rebootDevice(device.serial, RebootMode.RECOVERY)

                _uiState.update {
                    it.copy(
                        progressPercent = 100,
                        successMessage = "${recovery.name} installed successfully!",
                        isInstalling = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message ?: "Recovery installation failed",
                        isInstalling = false
                    )
                }
            }
        }
    }

    fun bootToRecovery() {
        val device = adbRepository.connectedDevice.value ?: return
        viewModelScope.launch {
            adbRepository.rebootDevice(device.serial, RebootMode.RECOVERY)
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}

