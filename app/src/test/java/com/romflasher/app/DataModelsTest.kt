package com.romflasher.app

import com.romflasher.app.data.models.*
import org.junit.Assert.*
import org.junit.Test

class DataModelsTest {

    @Test
    fun `Device default connectionStatus is DISCONNECTED`() {
        val device = Device(
            id = "test_id",
            manufacturer = "Samsung",
            model = "Galaxy S24",
            codename = "galaxy_s24",
            androidVersion = "14"
        )
        assertEquals(ConnectionStatus.DISCONNECTED, device.connectionStatus)
        assertEquals(BootloaderStatus.UNKNOWN, device.bootloaderStatus)
    }

    @Test
    fun `Rom isPremium defaults to false`() {
        val rom = Rom(
            id = "r1",
            name = "LineageOS 21",
            version = "21.0",
            androidVersion = "14",
            type = RomType.CUSTOM,
            description = "Clean AOSP ROM",
            compatibleDevices = listOf("galaxy_s24"),
            downloadUrl = "https://example.com/rom.zip",
            sizeBytes = 1_200_000_000L,
            checksumMd5 = "abc123",
            checksumSha256 = "sha256abc",
            releaseDate = "2024-01-01"
        )
        assertFalse(rom.isPremium)
        assertNull(rom.price)
    }

    @Test
    fun `FlashJob default status is PENDING`() {
        val job = FlashJob(
            id = "job1",
            deviceSerial = "SERIAL001",
            jobType = FlashJobType.ROM,
            targetFile = "rom.zip"
        )
        assertEquals(FlashStatus.PENDING, job.status)
        assertEquals(0, job.progressPercent)
        assertNull(job.errorMessage)
    }

    @Test
    fun `FlashOptions default values are safe`() {
        val options = FlashOptions()
        assertFalse(options.wipeData) // wipeData is dangerous, should default to false
        assertTrue(options.wipeCache)
        assertTrue(options.rebootAfter)
        assertTrue(options.verifyChecksum)
    }

    @Test
    fun `Recovery maps to correct type`() {
        val recovery = Recovery(
            id = "rec1",
            name = "TWRP 3.7",
            type = RecoveryType.TWRP,
            version = "3.7.0",
            compatibleDevices = listOf("galaxy_s24"),
            downloadUrl = "https://example.com/twrp.img",
            sizeBytes = 80_000_000L,
            checksumSha256 = "sha256twrp",
            releaseDate = "2024-01-01"
        )
        assertEquals(RecoveryType.TWRP, recovery.type)
    }

    @Test
    fun `RootSolution requires unlocked bootloader by default`() {
        val magisk = RootSolution(
            id = "magisk_1",
            name = "Magisk",
            type = RootType.MAGISK,
            version = "27.0",
            description = "Systemless root",
            downloadUrl = "https://example.com/magisk.apk",
            sizeBytes = 10_000_000L,
            checksumSha256 = "sha256magisk",
            releaseDate = "2024-01-01"
        )
        assertTrue(magisk.requiresUnlockedBootloader)
    }

    @Test
    fun `Backup stores partitions correctly`() {
        val partitions = listOf(
            BackupPartition("boot", PartitionType.BOOT, 64_000_000L),
            BackupPartition("system", PartitionType.SYSTEM, 4_000_000_000L)
        )
        val backup = Backup(
            id = "backup_1",
            deviceModel = "Galaxy S24",
            deviceSerial = "SERIAL001",
            name = "Pre-flash backup",
            createdAt = System.currentTimeMillis(),
            sizeBytes = partitions.sumOf { it.sizeBytes },
            partitions = partitions,
            localPath = "/sdcard/backups/pre-flash"
        )
        assertEquals(2, backup.partitions.size)
        assertEquals(PartitionType.BOOT, backup.partitions[0].type)
        assertEquals(4_064_000_000L, backup.sizeBytes)
    }

    @Test
    fun `RomType enum has expected values`() {
        val types = RomType.entries
        assertTrue(types.contains(RomType.CUSTOM))
        assertTrue(types.contains(RomType.STOCK))
        assertTrue(types.contains(RomType.GSI))
        assertTrue(types.contains(RomType.FIRMWARE))
    }

    @Test
    fun `ConnectionStatus enum has all expected states`() {
        val statuses = ConnectionStatus.entries
        assertTrue(statuses.contains(ConnectionStatus.CONNECTED))
        assertTrue(statuses.contains(ConnectionStatus.DISCONNECTED))
        assertTrue(statuses.contains(ConnectionStatus.UNAUTHORIZED))
        assertTrue(statuses.contains(ConnectionStatus.FASTBOOT))
        assertTrue(statuses.contains(ConnectionStatus.DOWNLOAD_MODE))
    }
}
