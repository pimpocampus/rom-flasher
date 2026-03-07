package com.romflasher.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romflasher.app.data.models.Backup
import com.romflasher.app.data.models.BackupPartition
import com.romflasher.app.data.models.PartitionType
import com.romflasher.app.data.repository.AdbRepository
import com.romflasher.app.data.repository.BackupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

data class BackupUiState(
    val backups: List<Backup> = emptyList(),
    val isCreating: Boolean = false,
    val isRestoring: Boolean = false,
    val progressPercent: Int = 0,
    val currentStep: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val selectedPartitions: Set<PartitionType> = setOf(
        PartitionType.BOOT,
        PartitionType.SYSTEM,
        PartitionType.DATA,
        PartitionType.RECOVERY
    )
)

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backupRepository: BackupRepository,
    private val adbRepository: AdbRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            backupRepository.getAllBackups().collect { backups ->
                _uiState.update { it.copy(backups = backups) }
            }
        }
    }

    fun togglePartition(partition: PartitionType) {
        val current = _uiState.value.selectedPartitions.toMutableSet()
        if (current.contains(partition)) current.remove(partition) else current.add(partition)
        _uiState.update { it.copy(selectedPartitions = current) }
    }

    fun createBackup(backupName: String) {
        val device = adbRepository.connectedDevice.value ?: run {
            _uiState.update { it.copy(errorMessage = "No device connected") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, progressPercent = 0, errorMessage = null) }

            try {
                val partitions = _uiState.value.selectedPartitions.map { type ->
                    BackupPartition(name = type.name.lowercase(), type = type, sizeBytes = 0L)
                }

                // Simulate backup steps
                val totalSteps = partitions.size
                partitions.forEachIndexed { idx, partition ->
                    _uiState.update {
                        it.copy(
                            currentStep = "Backing up ${partition.name}…",
                            progressPercent = ((idx + 1) * 100) / totalSteps
                        )
                    }
                    // In a real implementation, invoke adb to pull partition images here
                }

                val backup = Backup(
                    id = UUID.randomUUID().toString(),
                    deviceModel = device.model,
                    deviceSerial = device.serial,
                    name = backupName,
                    createdAt = System.currentTimeMillis(),
                    sizeBytes = 0L,
                    partitions = partitions,
                    localPath = "/sdcard/RomFlasher/backups/$backupName"
                )

                backupRepository.saveBackup(backup).onFailure { throw it }

                _uiState.update {
                    it.copy(
                        isCreating = false,
                        progressPercent = 100,
                        successMessage = "Backup created successfully"
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Backup failed")
                _uiState.update {
                    it.copy(isCreating = false, errorMessage = e.message ?: "Backup failed")
                }
            }
        }
    }

    fun restoreBackup(backup: Backup) {
        val device = adbRepository.connectedDevice.value ?: run {
            _uiState.update { it.copy(errorMessage = "No device connected") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isRestoring = true, progressPercent = 0, errorMessage = null) }

            try {
                val totalSteps = backup.partitions.size
                backup.partitions.forEachIndexed { idx, partition ->
                    _uiState.update {
                        it.copy(
                            currentStep = "Restoring ${partition.name}…",
                            progressPercent = ((idx + 1) * 100) / totalSteps
                        )
                    }
                    // In a real implementation, push and flash partition images via adb/fastboot
                }

                _uiState.update {
                    it.copy(
                        isRestoring = false,
                        progressPercent = 100,
                        successMessage = "Backup restored successfully"
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Restore failed")
                _uiState.update {
                    it.copy(isRestoring = false, errorMessage = e.message ?: "Restore failed")
                }
            }
        }
    }

    fun deleteBackup(backup: Backup) {
        viewModelScope.launch {
            backupRepository.deleteBackup(backup)
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
