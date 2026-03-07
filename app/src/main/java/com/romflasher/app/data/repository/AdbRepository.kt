package com.romflasher.app.data.repository

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.romflasher.app.data.models.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages ADB and Fastboot communication with connected Android devices.
 * Executes adb/fastboot shell commands via the platform-tools binary.
 */
@Singleton
class AdbRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _connectedDevice = MutableStateFlow<Device?>(null)
    val connectedDevice: StateFlow<Device?> = _connectedDevice.asStateFlow()

    /**
     * Detects currently connected device and its status.
     */
    suspend fun detectDevice(): Device? = withContext(Dispatchers.IO) {
        try {
            val adbDevices = runAdbCommand("devices", "-l")
            val lines = adbDevices.lines().drop(1).filter { it.isNotBlank() }
            if (lines.isEmpty()) {
                _connectedDevice.value = null
                return@withContext null
            }

            val firstLine = lines.first()
            val serial = firstLine.substringBefore(" ").trim()
            val status = when {
                firstLine.contains("offline") -> ConnectionStatus.DISCONNECTED
                firstLine.contains("unauthorized") -> ConnectionStatus.UNAUTHORIZED
                firstLine.contains("device") -> ConnectionStatus.CONNECTED
                firstLine.contains("fastboot") -> ConnectionStatus.FASTBOOT
                else -> ConnectionStatus.DISCONNECTED
            }

            if (status == ConnectionStatus.CONNECTED) {
                val model = runAdbCommand("-s", serial, "shell", "getprop", "ro.product.model").trim()
                val manufacturer = runAdbCommand("-s", serial, "shell", "getprop", "ro.product.manufacturer").trim()
                val codename = runAdbCommand("-s", serial, "shell", "getprop", "ro.product.device").trim()
                val androidVersion = runAdbCommand("-s", serial, "shell", "getprop", "ro.build.version.release").trim()
                val bootloaderStatus = detectBootloaderStatus(serial)

                val device = Device(
                    id = serial,
                    manufacturer = manufacturer,
                    model = model,
                    codename = codename,
                    androidVersion = androidVersion,
                    serial = serial,
                    bootloaderStatus = bootloaderStatus,
                    connectionStatus = status
                )
                _connectedDevice.value = device
                device
            } else {
                val device = Device(
                    id = serial,
                    manufacturer = "Unknown",
                    model = "Unknown",
                    codename = "unknown",
                    androidVersion = "Unknown",
                    serial = serial,
                    connectionStatus = status
                )
                _connectedDevice.value = device
                device
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to detect device")
            _connectedDevice.value = null
            null
        }
    }

    private suspend fun detectBootloaderStatus(serial: String): BootloaderStatus {
        return try {
            val output = runAdbCommand("-s", serial, "shell", "getprop", "ro.boot.verifiedbootstate").trim()
            when (output.lowercase()) {
                "orange" -> BootloaderStatus.UNLOCKED
                "green", "yellow" -> BootloaderStatus.LOCKED
                else -> BootloaderStatus.UNKNOWN
            }
        } catch (e: Exception) {
            BootloaderStatus.UNKNOWN
        }
    }

    /**
     * Reboots device into specified mode.
     */
    suspend fun rebootDevice(serial: String, mode: RebootMode): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            when (mode) {
                RebootMode.SYSTEM -> runAdbCommand("-s", serial, "reboot")
                RebootMode.RECOVERY -> runAdbCommand("-s", serial, "reboot", "recovery")
                RebootMode.FASTBOOT -> runAdbCommand("-s", serial, "reboot", "bootloader")
                RebootMode.DOWNLOAD -> runAdbCommand("-s", serial, "reboot", "download")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Reboot failed")
            Result.failure(e)
        }
    }

    /**
     * Flashes a partition via fastboot.
     */
    suspend fun fastbootFlash(
        serial: String,
        partition: String,
        imagePath: String,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            onProgress(0)
            runFastbootCommand("-s", serial, "flash", partition, imagePath)
            onProgress(100)
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Fastboot flash failed")
            Result.failure(e)
        }
    }

    /**
     * Flashes a ZIP via sideload (requires device in recovery mode).
     */
    suspend fun sideloadZip(
        serial: String,
        zipPath: String,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            onProgress(0)
            // adb sideload streams the zip and reports progress
            val process = buildAdbProcess("-s", serial, "sideload", zipPath)
            val reader = BufferedReader(InputStreamReader(process.errorStream))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val match = Regex("""(\d+)%""").find(line ?: "") 
                match?.groupValues?.get(1)?.toIntOrNull()?.let { onProgress(it) }
            }
            val exitCode = process.waitFor()
            if (exitCode == 0) {
                onProgress(100)
                Result.success(Unit)
            } else {
                Result.failure(RuntimeException("Sideload exited with code $exitCode"))
            }
        } catch (e: Exception) {
            Timber.e(e, "Sideload failed")
            Result.failure(e)
        }
    }

    /**
     * Wipes a partition via fastboot.
     */
    suspend fun fastbootWipe(serial: String, partition: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            runFastbootCommand("-s", serial, "erase", partition)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Unlocks the bootloader (requires user confirmation on device).
     */
    suspend fun unlockBootloader(serial: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            runFastbootCommand("-s", serial, "flashing", "unlock")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---- Internal helpers ----

    private fun getAdbPath(): String {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        return prefs.getString("adb_path", "adb") ?: "adb"
    }

    private fun getFastbootPath(): String {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        return prefs.getString("fastboot_path", "fastboot") ?: "fastboot"
    }

    private suspend fun runAdbCommand(vararg args: String): String = withContext(Dispatchers.IO) {
        val process = buildAdbProcess(*args)
        val output = process.inputStream.bufferedReader().readText()
        process.waitFor()
        output
    }

    private fun buildAdbProcess(vararg args: String): Process {
        val cmd = mutableListOf(getAdbPath()) + args.toList()
        Timber.d("ADB: ${cmd.joinToString(" ")}")
        return ProcessBuilder(cmd)
            .redirectErrorStream(false)
            .start()
    }

    private suspend fun runFastbootCommand(vararg args: String): String = withContext(Dispatchers.IO) {
        val cmd = mutableListOf(getFastbootPath()) + args.toList()
        Timber.d("Fastboot: ${cmd.joinToString(" ")}")
        val process = ProcessBuilder(cmd).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        process.waitFor()
        output
    }

    /**
     * Checks if USB devices are attached and returns device info.
     */
    fun getUsbDevices(): Map<String, UsbDevice> {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
        return usbManager.deviceList
    }
}

enum class RebootMode {
    SYSTEM,
    RECOVERY,
    FASTBOOT,
    DOWNLOAD
}
