package com.romflasher.app.data.models

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Represents a custom recovery image.
 */
@JsonClass(generateAdapter = true)
data class Recovery(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: RecoveryType,
    @Json(name = "version") val version: String,
    @Json(name = "compatible_devices") val compatibleDevices: List<String>,
    @Json(name = "download_url") val downloadUrl: String,
    @Json(name = "size_bytes") val sizeBytes: Long,
    @Json(name = "checksum_sha256") val checksumSha256: String,
    @Json(name = "release_date") val releaseDate: String,
    @Json(name = "changelog") val changelog: String = ""
)

enum class RecoveryType {
    TWRP,
    ORANGEFOX,
    PITCHBLACK,
    SKYHAWK,
    STOCK
}
