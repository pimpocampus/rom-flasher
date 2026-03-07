package com.romflasher.app.data.models

/**
 * Represents a device backup.
 */
data class Backup(
    val id: String,
    val deviceModel: String,
    val deviceSerial: String,
    val name: String,
    val createdAt: Long,
    val sizeBytes: Long,
    val partitions: List<BackupPartition>,
    val localPath: String,
    val isCloudBackup: Boolean = false,
    val cloudUrl: String? = null
)

data class BackupPartition(
    val name: String,
    val type: PartitionType,
    val sizeBytes: Long,
    val isIncluded: Boolean = true
)

enum class PartitionType {
    BOOT,
    SYSTEM,
    DATA,
    RECOVERY,
    VENDOR,
    CACHE,
    PERSIST,
    EFS
}
