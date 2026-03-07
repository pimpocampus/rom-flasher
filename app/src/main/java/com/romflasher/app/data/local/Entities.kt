package com.romflasher.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val id: String,
    val manufacturer: String,
    val model: String,
    val codename: String,
    val androidVersion: String,
    val serial: String,
    val bootloaderStatus: String,
    val connectionStatus: String,
    val imageUrl: String?,
    val lastSeenAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "roms")
data class RomEntity(
    @PrimaryKey val id: String,
    val name: String,
    val version: String,
    val androidVersion: String,
    val type: String,
    val description: String,
    val compatibleDevices: String, // JSON array stored as string
    val downloadUrl: String,
    val sizeBytes: Long,
    val checksumMd5: String,
    val checksumSha256: String,
    val isPremium: Boolean,
    val price: Double?,
    val releaseDate: String,
    val changelog: String,
    val maintainer: String,
    val imageUrl: String?,
    val rating: Float,
    val downloadCount: Long,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recoveries")
data class RecoveryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val version: String,
    val compatibleDevices: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val checksumSha256: String,
    val releaseDate: String,
    val changelog: String,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "backups")
data class BackupEntity(
    @PrimaryKey val id: String,
    val deviceModel: String,
    val deviceSerial: String,
    val name: String,
    val createdAt: Long,
    val sizeBytes: Long,
    val partitions: String, // JSON
    val localPath: String,
    val isCloudBackup: Boolean,
    val cloudUrl: String?
)

@Entity(tableName = "flash_history")
data class FlashHistoryEntity(
    @PrimaryKey val id: String,
    val deviceSerial: String,
    val jobType: String,
    val targetFile: String,
    val status: String,
    val errorMessage: String?,
    val createdAt: Long,
    val completedAt: Long?
)
