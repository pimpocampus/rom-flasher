package com.romflasher.app

import com.romflasher.app.data.local.RomEntity
import com.romflasher.app.data.models.RomType
import com.romflasher.app.data.repository.toRom
import com.romflasher.app.data.repository.toEntity
import org.junit.Assert.*
import org.junit.Test

class RomMapperTest {

    private val sampleEntity = RomEntity(
        id = "r1",
        name = "LineageOS 21",
        version = "21.0",
        androidVersion = "14",
        type = "CUSTOM",
        description = "Clean AOSP ROM based on Android 14",
        compatibleDevices = "galaxy_s24,galaxy_s23,galaxy_s22",
        downloadUrl = "https://example.com/lineage.zip",
        sizeBytes = 1_200_000_000L,
        checksumMd5 = "abc123",
        checksumSha256 = "sha256abc123",
        isPremium = false,
        price = null,
        releaseDate = "2024-01-15",
        changelog = "Initial release",
        maintainer = "LineageOS Team",
        imageUrl = null,
        rating = 4.5f,
        downloadCount = 50000L
    )

    @Test
    fun `RomEntity maps to Rom correctly`() {
        val rom = sampleEntity.toRom()

        assertEquals("r1", rom.id)
        assertEquals("LineageOS 21", rom.name)
        assertEquals(RomType.CUSTOM, rom.type)
        assertEquals(3, rom.compatibleDevices.size)
        assertTrue(rom.compatibleDevices.contains("galaxy_s24"))
        assertFalse(rom.isPremium)
        assertEquals(4.5f, rom.rating)
    }

    @Test
    fun `Rom round-trips through entity conversion`() {
        val rom = sampleEntity.toRom()
        val entity = rom.toEntity()
        val romBack = entity.toRom()

        assertEquals(rom.id, romBack.id)
        assertEquals(rom.name, romBack.name)
        assertEquals(rom.type, romBack.type)
        assertEquals(rom.compatibleDevices, romBack.compatibleDevices)
        assertEquals(rom.rating, romBack.rating)
        assertEquals(rom.downloadCount, romBack.downloadCount)
    }

    @Test
    fun `Premium ROM maps correctly`() {
        val premiumEntity = sampleEntity.copy(
            id = "r2",
            isPremium = true,
            price = 4.99
        )
        val rom = premiumEntity.toRom()

        assertTrue(rom.isPremium)
        assertEquals(4.99, rom.price)
    }

    @Test
    fun `Empty compatible devices string maps to empty list`() {
        val entity = sampleEntity.copy(compatibleDevices = "")
        val rom = entity.toRom()
        assertTrue(rom.compatibleDevices.isEmpty())
    }
}
