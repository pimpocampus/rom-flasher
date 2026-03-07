package com.romflasher.app.data.repository

import com.romflasher.app.data.local.RomDao
import com.romflasher.app.data.local.RomEntity
import com.romflasher.app.data.models.*
import com.romflasher.app.data.remote.RomFlasherApiService
import kotlinx.coroutines.flow.*
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RomRepository @Inject constructor(
    private val apiService: RomFlasherApiService,
    private val romDao: RomDao
) {
    /**
     * Returns ROMs from local cache, refreshing from network in the background.
     */
    fun getRoms(deviceCodename: String? = null): Flow<List<Rom>> = flow {
        // Emit cached data first
        val cachedFlow = if (deviceCodename != null) {
            romDao.getRomsForDevice(deviceCodename)
        } else {
            romDao.getAllRoms()
        }
        emitAll(cachedFlow.map { entities -> entities.map { it.toRom() } })
    }

    /**
     * Refreshes the ROM catalogue from the remote server.
     */
    suspend fun refreshRoms(deviceCodename: String? = null): Result<Unit> {
        return try {
            val response = apiService.getRoms(device = deviceCodename)
            val entities = response.data.items.map { it.toEntity() }
            romDao.upsertRoms(entities)
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to refresh ROMs")
            Result.failure(e)
        }
    }

    fun searchRoms(query: String): Flow<List<Rom>> =
        romDao.searchRoms(query).map { entities -> entities.map { it.toRom() } }

    fun getFreeRoms(): Flow<List<Rom>> =
        romDao.getFreeRoms().map { entities -> entities.map { it.toRom() } }

    suspend fun checkCompatibility(deviceCodename: String, romId: String): Result<CompatibilityResult> {
        return try {
            val result = apiService.checkCompatibility(deviceCodename, romId)
            Result.success(result.data)
        } catch (e: Exception) {
            Timber.e(e, "Compatibility check failed")
            Result.failure(e)
        }
    }
}

// ---- Extension mappers ----

fun RomEntity.toRom() = Rom(
    id = id,
    name = name,
    version = version,
    androidVersion = androidVersion,
    type = RomType.valueOf(type),
    description = description,
    compatibleDevices = compatibleDevices.split(",").filter { it.isNotBlank() },
    downloadUrl = downloadUrl,
    sizeBytes = sizeBytes,
    checksumMd5 = checksumMd5,
    checksumSha256 = checksumSha256,
    isPremium = isPremium,
    price = price,
    releaseDate = releaseDate,
    changelog = changelog,
    maintainer = maintainer,
    imageUrl = imageUrl,
    rating = rating,
    downloadCount = downloadCount
)

fun Rom.toEntity() = RomEntity(
    id = id,
    name = name,
    version = version,
    androidVersion = androidVersion,
    type = type.name,
    description = description,
    compatibleDevices = compatibleDevices.joinToString(","),
    downloadUrl = downloadUrl,
    sizeBytes = sizeBytes,
    checksumMd5 = checksumMd5,
    checksumSha256 = checksumSha256,
    isPremium = isPremium,
    price = price,
    releaseDate = releaseDate,
    changelog = changelog,
    maintainer = maintainer,
    imageUrl = imageUrl,
    rating = rating,
    downloadCount = downloadCount
)


