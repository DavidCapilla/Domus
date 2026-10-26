package com.domus.stool.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class IrritantExposureTest {

    private val date = LocalDate.of(2026, 6, 8)
    private val now: Instant = Instant.parse("2026-06-08T10:00:00Z")
    private val id = IrritantExposureId(UUID.randomUUID())

    @Test
    fun `record stores the exposure state and timestamp`() {
        val exposure = IrritantExposure.record(id, date, Irritant.DAIRY, ExposureState.PRESENT, now)

        assertEquals(id, exposure.id)
        assertEquals(date, exposure.date)
        assertEquals(Irritant.DAIRY, exposure.irritant)
        assertEquals(ExposureState.PRESENT, exposure.state)
        assertEquals(now, exposure.recordedAt)
    }

    @Test
    fun `changeState preserves identity and key and updates the timestamp`() {
        val exposure = IrritantExposure.record(id, date, Irritant.DAIRY, ExposureState.PRESENT, now)
        val later = now.plusSeconds(60)

        val changed = exposure.changeState(ExposureState.ABSENT, later)

        assertEquals(id, changed.id)
        assertEquals(date, changed.date)
        assertEquals(Irritant.DAIRY, changed.irritant)
        assertEquals(ExposureState.ABSENT, changed.state)
        assertEquals(later, changed.recordedAt)
    }
}
