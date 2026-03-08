package com.romflasher.app.data.models

/**
 * Represents a flash operation job with its current state and progress.
 */
data class FlashJob(
    val id: String,
    val deviceSerial: String,
    val jobType: FlashJobType,
    val targetFile: String,
    val status: FlashStatus = FlashStatus.PENDING,
    val progressPercent: Int = 0,
    val currentStep: String = "",
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val options: FlashOptions = FlashOptions()
)

enum class FlashJobType {
    ROM,
    RECOVERY,
    ROOT,
    FIRMWARE,
    RESTORE
}

enum class FlashStatus {
    PENDING,
    PREPARING,
    DOWNLOADING,
    VERIFYING,
    FLASHING,
    REBOOTING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class FlashOptions(
    val wipeData: Boolean = false,
    val wipeCache: Boolean = true,
    val rebootAfter: Boolean = true,
    val verifyChecksum: Boolean = true
)
