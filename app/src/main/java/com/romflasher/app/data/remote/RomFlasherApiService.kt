package com.romflasher.app.data.remote

import com.romflasher.app.data.models.*
import retrofit2.http.*

interface RomFlasherApiService {

    @GET("devices")
    suspend fun getSupportedDevices(): ApiResponse<List<Device>>

    @GET("devices/{codename}")
    suspend fun getDeviceDetails(@Path("codename") codename: String): ApiResponse<Device>

    @GET("roms")
    suspend fun getRoms(
        @Query("device") deviceCodename: String? = null,
        @Query("type") romType: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): ApiResponse<PaginatedResponse<Rom>>

    @GET("roms/{id}")
    suspend fun getRomDetails(@Path("id") romId: String): ApiResponse<Rom>

    @GET("recoveries")
    suspend fun getRecoveries(
        @Query("device") deviceCodename: String? = null
    ): ApiResponse<List<Recovery>>

    @GET("root-solutions")
    suspend fun getRootSolutions(): ApiResponse<List<RootSolution>>

    @GET("compatibility")
    suspend fun checkCompatibility(
        @Query("device") deviceCodename: String,
        @Query("rom_id") romId: String
    ): ApiResponse<CompatibilityResult>

    @POST("analytics/flash")
    suspend fun reportFlash(@Body report: FlashReport): Unit
}

data class ApiResponse<T>(
    val data: T,
    val message: String = "",
    val success: Boolean = true
)

data class PaginatedResponse<T>(
    val items: List<T>,
    val total: Int,
    val page: Int,
    val perPage: Int,
    val hasMore: Boolean
)

data class CompatibilityResult(
    val isCompatible: Boolean,
    val warnings: List<String> = emptyList(),
    val blockers: List<String> = emptyList()
)

data class FlashReport(
    val deviceModel: String,
    val romId: String,
    val success: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
