package com.romflasher.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        DeviceEntity::class,
        RomEntity::class,
        RecoveryEntity::class,
        BackupEntity::class,
        FlashHistoryEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class RomFlasherDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun romDao(): RomDao
    abstract fun recoveryDao(): RecoveryDao
    abstract fun backupDao(): BackupDao
    abstract fun flashHistoryDao(): FlashHistoryDao

    companion object {
        const val DATABASE_NAME = "rom_flasher_db"
    }
}
