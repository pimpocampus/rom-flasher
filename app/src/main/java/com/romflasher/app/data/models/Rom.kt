package com.romflasher.app.data.models

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Represents a ROM package available for flashing.
 */
@JsonClass(generateAdapter = true)
data class Rom(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "version") val version: String,
    @Json(name = "android_version") val androidVersion: String,
    @Json(name = "type") val type: RomType,
    @Json(name = "description") val description: String,
    @Json(name = "compatible_devices") val compatibleDevices: List<String>,
    @Json(name = "download_url") val downloadUrl: String,
    @Json(name = "size_bytes") val sizeBytes: Long,
    @Json(name = "checksum_md5") val checksumMd5: String,
    @Json(name = "checksum_sha256") val checksumSha256: String,
    @Json(name = "is_premium") val isPremium: Boolean = false,
    @Json(name = "price") val price: Double? = null,
    @Json(name = "release_date") val releaseDate: String,
    @Json(name = "changelog") val changelog: String = "",
    @Json(name = "maintainer") val maintainer: String = "",
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "rating") val rating: Float = 0f,
    @Json(name = "download_count") val downloadCount: Long = 0
)

enum class RomType {
    CUSTOM,
    STOCK,
    GSI,
    FIRMWARE
}
