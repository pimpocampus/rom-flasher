package com.romflasher.app

import com.romflasher.app.data.models.*
import org.junit.Assert.*
import org.junit.Test

class FlashJobTest {

    @Test
    fun `FlashJob can transition through statuses`() {
        val job = FlashJob(
            id = "j1",
            deviceSerial = "SERIAL001",
            jobType = FlashJobType.ROM,
            targetFile = "rom.zip"
        )
        assertEquals(FlashStatus.PENDING, job.status)

        val preparing = job.copy(status = FlashStatus.PREPARING, progressPercent = 5)
        assertEquals(FlashStatus.PREPARING, preparing.status)
        assertEquals(5, preparing.progressPercent)

        val flashing = preparing.copy(status = FlashStatus.FLASHING, progressPercent = 50, currentStep = "Sideloading…")
        assertEquals(FlashStatus.FLASHING, flashing.status)
        assertEquals("Sideloading…", flashing.currentStep)

        val completed = flashing.copy(
            status = FlashStatus.COMPLETED,
            progressPercent = 100,
            completedAt = System.currentTimeMillis()
        )
        assertEquals(FlashStatus.COMPLETED, completed.status)
        assertEquals(100, completed.progressPercent)
        assertNotNull(completed.completedAt)
    }

    @Test
    fun `FlashJob records error on failure`() {
        val job = FlashJob(
            id = "j2",
            deviceSerial = "SERIAL001",
            jobType = FlashJobType.ROM,
            targetFile = "rom.zip"
        )
        val failed = job.copy(
            status = FlashStatus.FAILED,
            errorMessage = "Device disconnected during flash"
        )
        assertEquals(FlashStatus.FAILED, failed.status)
        assertNotNull(failed.errorMessage)
        assertTrue(failed.errorMessage!!.contains("disconnected"))
    }

    @Test
    fun `FlashJobType includes all operation types`() {
        val types = FlashJobType.entries
        assertTrue(types.contains(FlashJobType.ROM))
        assertTrue(types.contains(FlashJobType.RECOVERY))
        assertTrue(types.contains(FlashJobType.ROOT))
        assertTrue(types.contains(FlashJobType.FIRMWARE))
        assertTrue(types.contains(FlashJobType.RESTORE))
    }
}
