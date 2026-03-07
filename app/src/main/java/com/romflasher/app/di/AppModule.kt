package com.romflasher.app.di

import android.content.Context
import androidx.room.Room
import com.romflasher.app.BuildConfig
import com.romflasher.app.data.local.*
import com.romflasher.app.data.remote.RomFlasherApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): RomFlasherApiService =
        retrofit.create(RomFlasherApiService::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RomFlasherDatabase =
        Room.databaseBuilder(
            context,
            RomFlasherDatabase::class.java,
            RomFlasherDatabase.DATABASE_NAME
        ).build()

    @Provides
    fun provideDeviceDao(db: RomFlasherDatabase): DeviceDao = db.deviceDao()

    @Provides
    fun provideRomDao(db: RomFlasherDatabase): RomDao = db.romDao()

    @Provides
    fun provideRecoveryDao(db: RomFlasherDatabase): RecoveryDao = db.recoveryDao()

    @Provides
    fun provideBackupDao(db: RomFlasherDatabase): BackupDao = db.backupDao()

    @Provides
    fun provideFlashHistoryDao(db: RomFlasherDatabase): FlashHistoryDao = db.flashHistoryDao()
}
