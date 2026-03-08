package com.romflasher.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.romflasher.app.data.models.Device
import com.romflasher.app.data.repository.AdbRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceViewModel @Inject constructor(
    private val adbRepository: AdbRepository
) : ViewModel() {

    val connectedDevice: StateFlow<Device?> = adbRepository.connectedDevice

    init {
        startPolling()
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                adbRepository.detectDevice()
                delay(3_000) // poll every 3 seconds
            }
        }
    }

    fun refreshDevice() {
        viewModelScope.launch {
            adbRepository.detectDevice()
        }
    }
}
