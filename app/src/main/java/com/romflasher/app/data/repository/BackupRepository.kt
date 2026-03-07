package com.romflasher.app.data.repository

import com.romflasher.app.data.local.BackupDao
import com.romflasher.app.data.local.BackupEntity
import com.romflasher.app.data.models.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.*
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepository @Inject constructor(
    private val backupDao: BackupDao,
    private val moshi: Moshi
) {
    private val partitionListType = Types.newParameterizedType(List::class.java, BackupPartition::class.java)

    fun getAllBackups(): Flow<List<Backup>> =
        backupDao.getAllBackups().map { entities -> entities.map { it.toBackup() } }

    fun getBackupsForDevice(serial: String): Flow<List<Backup>> =
        backupDao.getBackupsForDevice(serial).map { entities -> entities.map { it.toBackup() } }

    suspend fun saveBackup(backup: Backup): Result<Unit> {
        return try {
            backupDao.insertBackup(backup.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to save backup record")
            Result.failure(e)
        }
    }

    suspend fun deleteBackup(backup: Backup): Result<Unit> {
        return try {
            backupDao.deleteBackup(backup.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun BackupEntity.toBackup(): Backup {
        val adapter = moshi.adapter<List<BackupPartition>>(partitionListType)
        val partitions = try {
            adapter.fromJson(this.partitions) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        return Backup(
            id = id,
            deviceModel = deviceModel,
            deviceSerial = deviceSerial,
            name = name,
            createdAt = createdAt,
            sizeBytes = sizeBytes,
            partitions = partitions,
            localPath = localPath,
            isCloudBackup = isCloudBackup,
            cloudUrl = cloudUrl
        )
    }

    private fun Backup.toEntity(): BackupEntity {
        val adapter = moshi.adapter<List<BackupPartition>>(partitionListType)
        return BackupEntity(
            id = id,
            deviceModel = deviceModel,
            deviceSerial = deviceSerial,
            name = name,
            createdAt = createdAt,
            sizeBytes = sizeBytes,
            partitions = adapter.toJson(partitions),
            localPath = localPath,
            isCloudBackup = isCloudBackup,
            cloudUrl = cloudUrl
        )
    }
}
