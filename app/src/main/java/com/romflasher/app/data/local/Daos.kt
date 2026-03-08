package com.romflasher.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices ORDER BY lastSeenAt DESC")
    fun getAllDevices(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun getDeviceById(id: String): DeviceEntity?

    @Query("SELECT * FROM devices WHERE serial = :serial LIMIT 1")
    suspend fun getDeviceBySerial(serial: String): DeviceEntity?

    @Upsert
    suspend fun upsertDevice(device: DeviceEntity)

    @Delete
    suspend fun deleteDevice(device: DeviceEntity)

    @Query("DELETE FROM devices")
    suspend fun deleteAll()
}

@Dao
interface RomDao {
    @Query("SELECT * FROM roms ORDER BY releaseDate DESC")
    fun getAllRoms(): Flow<List<RomEntity>>

    @Query("SELECT * FROM roms WHERE id = :id")
    suspend fun getRomById(id: String): RomEntity?

    @Query("SELECT * FROM roms WHERE compatibleDevices LIKE '%' || :deviceCodename || '%' ORDER BY releaseDate DESC")
    fun getRomsForDevice(deviceCodename: String): Flow<List<RomEntity>>

    @Query("SELECT * FROM roms WHERE isPremium = 0 ORDER BY releaseDate DESC")
    fun getFreeRoms(): Flow<List<RomEntity>>

    @Query("SELECT * FROM roms WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchRoms(query: String): Flow<List<RomEntity>>

    @Upsert
    suspend fun upsertRoms(roms: List<RomEntity>)

    @Delete
    suspend fun deleteRom(rom: RomEntity)

    @Query("DELETE FROM roms")
    suspend fun deleteAll()
}

@Dao
interface RecoveryDao {
    @Query("SELECT * FROM recoveries ORDER BY releaseDate DESC")
    fun getAllRecoveries(): Flow<List<RecoveryEntity>>

    @Query("SELECT * FROM recoveries WHERE compatibleDevices LIKE '%' || :deviceCodename || '%'")
    fun getRecoveriesForDevice(deviceCodename: String): Flow<List<RecoveryEntity>>

    @Upsert
    suspend fun upsertRecoveries(recoveries: List<RecoveryEntity>)

    @Query("DELETE FROM recoveries")
    suspend fun deleteAll()
}

@Dao
interface BackupDao {
    @Query("SELECT * FROM backups ORDER BY createdAt DESC")
    fun getAllBackups(): Flow<List<BackupEntity>>

    @Query("SELECT * FROM backups WHERE deviceSerial = :serial ORDER BY createdAt DESC")
    fun getBackupsForDevice(serial: String): Flow<List<BackupEntity>>

    @Query("SELECT * FROM backups WHERE id = :id")
    suspend fun getBackupById(id: String): BackupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: BackupEntity)

    @Delete
    suspend fun deleteBackup(backup: BackupEntity)
}

@Dao
interface FlashHistoryDao {
    @Query("SELECT * FROM flash_history ORDER BY createdAt DESC LIMIT 50")
    fun getRecentHistory(): Flow<List<FlashHistoryEntity>>

    @Query("SELECT * FROM flash_history WHERE deviceSerial = :serial ORDER BY createdAt DESC")
    fun getHistoryForDevice(serial: String): Flow<List<FlashHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: FlashHistoryEntity)

    @Query("DELETE FROM flash_history WHERE createdAt < :before")
    suspend fun deleteOlderThan(before: Long)
}
