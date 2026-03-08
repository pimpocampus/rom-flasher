package com.romflasher.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romflasher.app.data.models.*
import com.romflasher.app.data.repository.AdbRepository
import com.romflasher.app.data.repository.RebootMode
import com.romflasher.app.data.service.FlashForegroundService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

data class FlashUiState(
    val currentJob: FlashJob? = null,
    val isFlashing: Boolean = false,
    val showConfirmDialog: Boolean = false,
    val pendingRom: Rom? = null,
    val options: FlashOptions = FlashOptions(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class FlashViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val adbRepository: AdbRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FlashUiState())
    val uiState: StateFlow<FlashUiState> = _uiState.asStateFlow()

    fun requestFlash(rom: Rom) {
        _uiState.update { it.copy(showConfirmDialog = true, pendingRom = rom) }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(showConfirmDialog = false, pendingRom = null) }
    }

    fun updateOptions(options: FlashOptions) {
        _uiState.update { it.copy(options = options) }
    }

    fun confirmFlash() {
        val rom = _uiState.value.pendingRom ?: return
        val device = adbRepository.connectedDevice.value
        if (device == null) {
            _uiState.update {
                it.copy(
                    showConfirmDialog = false,
                    errorMessage = "No device connected"
                )
            }
            return
        }

        _uiState.update { it.copy(showConfirmDialog = false, pendingRom = null) }

        val job = FlashJob(
            id = UUID.randomUUID().toString(),
            deviceSerial = device.serial,
            jobType = FlashJobType.ROM,
            targetFile = rom.downloadUrl,
            status = FlashStatus.PREPARING,
            options = _uiState.value.options
        )

        viewModelScope.launch {
            executeFlash(job, device, rom)
        }
    }

    private suspend fun executeFlash(job: FlashJob, device: Device, rom: Rom) {
        _uiState.update { it.copy(isFlashing = true, currentJob = job, errorMessage = null) }

        FlashForegroundService.startFlash(context, job.id)

        try {
            // Step 1 - Reboot to recovery
            updateJobProgress(job, FlashStatus.PREPARING, "Rebooting to recovery…", 5)
            adbRepository.rebootDevice(device.serial, RebootMode.RECOVERY)

            // Step 2 - Sideload
            updateJobProgress(job, FlashStatus.FLASHING, "Sideloading ROM…", 20)
            val result = adbRepository.sideloadZip(device.serial, rom.downloadUrl) { percent ->
                val overallPercent = 20 + (percent * 0.7).toInt()
                updateJobProgress(job, FlashStatus.FLASHING, "Flashing: $percent%", overallPercent)
            }

            if (result.isSuccess) {
                // Step 3 - Optional wipe
                if (job.options.wipeData) {
                    updateJobProgress(job, FlashStatus.FLASHING, "Wiping data…", 92)
                }
                if (job.options.wipeCache) {
                    updateJobProgress(job, FlashStatus.FLASHING, "Wiping cache…", 95)
                }

                // Step 4 - Reboot
                if (job.options.rebootAfter) {
                    updateJobProgress(job, FlashStatus.REBOOTING, "Rebooting…", 98)
                    adbRepository.rebootDevice(device.serial, RebootMode.SYSTEM)
                }

                val completedJob = job.copy(
                    status = FlashStatus.COMPLETED,
                    progressPercent = 100,
                    currentStep = "Flash complete!",
                    completedAt = System.currentTimeMillis()
                )
                _uiState.update {
                    it.copy(
                        isFlashing = false,
                        currentJob = completedJob,
                        successMessage = "ROM flashed successfully!"
                    )
                }
            } else {
                throw result.exceptionOrNull() ?: RuntimeException("Flash failed")
            }
        } catch (e: Exception) {
            Timber.e(e, "Flash operation failed")
            val failedJob = job.copy(
                status = FlashStatus.FAILED,
                errorMessage = e.message,
                completedAt = System.currentTimeMillis()
            )
            _uiState.update {
                it.copy(
                    isFlashing = false,
                    currentJob = failedJob,
                    errorMessage = e.message ?: "Flash failed"
                )
            }
        }
    }

    private fun updateJobProgress(job: FlashJob, status: FlashStatus, step: String, percent: Int) {
        val updated = job.copy(status = status, currentStep = step, progressPercent = percent)
        _uiState.update { it.copy(currentJob = updated) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
