package com.romflasher.app.data.repository

import com.romflasher.app.data.local.RecoveryDao
import com.romflasher.app.data.local.RecoveryEntity
import com.romflasher.app.data.models.Recovery
import com.romflasher.app.data.models.RecoveryType
import com.romflasher.app.data.remote.RomFlasherApiService
import kotlinx.coroutines.flow.*
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecoveryRepository @Inject constructor(
    private val apiService: RomFlasherApiService,
    private val recoveryDao: RecoveryDao
) {
    fun getRecoveries(deviceCodename: String? = null): Flow<List<Recovery>> = flow {
        val cachedFlow = if (deviceCodename != null) {
            recoveryDao.getRecoveriesForDevice(deviceCodename)
        } else {
            recoveryDao.getAllRecoveries()
        }
        emitAll(cachedFlow.map { entities -> entities.map { it.toRecovery() } })
    }

    suspend fun refreshRecoveries(deviceCodename: String? = null): Result<Unit> {
        return try {
            val response = apiService.getRecoveries(device = deviceCodename)
            val entities = response.data.map { it.toEntity() }
            recoveryDao.upsertRecoveries(entities)
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to refresh recoveries")
            Result.failure(e)
        }
    }
}

fun RecoveryEntity.toRecovery() = Recovery(
    id = id,
    name = name,
    type = RecoveryType.valueOf(type),
    version = version,
    compatibleDevices = compatibleDevices.split(",").filter { it.isNotBlank() },
    downloadUrl = downloadUrl,
    sizeBytes = sizeBytes,
    checksumSha256 = checksumSha256,
    releaseDate = releaseDate,
    changelog = changelog
)

fun Recovery.toEntity() = RecoveryEntity(
    id = id,
    name = name,
    type = type.name,
    version = version,
    compatibleDevices = compatibleDevices.joinToString(","),
    downloadUrl = downloadUrl,
    sizeBytes = sizeBytes,
    checksumSha256 = checksumSha256,
    releaseDate = releaseDate,
    changelog = changelog
)
