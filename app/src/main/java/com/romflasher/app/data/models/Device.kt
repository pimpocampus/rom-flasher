package com.romflasher.app.data.models

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Represents a supported Android device.
 */
@JsonClass(generateAdapter = true)
data class Device(
    @Json(name = "id") val id: String,
    @Json(name = "manufacturer") val manufacturer: String,
    @Json(name = "model") val model: String,
    @Json(name = "codename") val codename: String,
    @Json(name = "android_version") val androidVersion: String,
    @Json(name = "serial") val serial: String = "",
    @Json(name = "bootloader_status") val bootloaderStatus: BootloaderStatus = BootloaderStatus.UNKNOWN,
    @Json(name = "connection_status") val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    @Json(name = "supported_features") val supportedFeatures: List<DeviceFeature> = emptyList(),
    @Json(name = "image_url") val imageUrl: String? = null
)

enum class BootloaderStatus {
    LOCKED,
    UNLOCKED,
    UNKNOWN
}

enum class ConnectionStatus {
    CONNECTED,
    DISCONNECTED,
    UNAUTHORIZED,
    FASTBOOT,
    DOWNLOAD_MODE
}

enum class DeviceFeature {
    ADB,
    FASTBOOT,
    DOWNLOAD_MODE,
    TREBLE,
    SAR
}
