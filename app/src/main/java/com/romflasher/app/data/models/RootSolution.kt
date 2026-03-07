package com.romflasher.app.data.models

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Represents a root solution package.
 */
@JsonClass(generateAdapter = true)
data class RootSolution(
    @Json(name = "id") val id: String,
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: RootType,
    @Json(name = "version") val version: String,
    @Json(name = "description") val description: String,
    @Json(name = "download_url") val downloadUrl: String,
    @Json(name = "size_bytes") val sizeBytes: Long,
    @Json(name = "checksum_sha256") val checksumSha256: String,
    @Json(name = "release_date") val releaseDate: String,
    @Json(name = "requires_unlocked_bootloader") val requiresUnlockedBootloader: Boolean = true
)

enum class RootType {
    MAGISK,
    MAGISK_CANARY,
    SUPERSU,
    KERNELSU
}
