package com.domus.stool.application

import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RecordIrritantExposureUseCaseTest {

    private val repository = InMemoryIrritantExposureRepository()
    private val clock = MutableClock()
    private val useCase = RecordIrritantExposureUseCase(repository, clock)

    @Test
    fun `recording creates a stored exposure with the current timestamp`() {
        val dto = useCase.recordIrritantExposure(
            DEFAULT_DATE,
            Irritant.DAIRY,
            ExposureState.PRESENT,
        )

        val stored = repository.findByDateAndIrritant(DEFAULT_DATE, Irritant.DAIRY)!!
        assertEquals("2026-06-08", dto.date)
        assertEquals("DAIRY", dto.irritant.name)
        assertEquals("Dairy", dto.irritant.label)
        assertEquals("PRESENT", dto.state)
        assertEquals("Present", dto.stateLabel)
        assertEquals(clock.current, stored.recordedAt)
    }

    @Test
    fun `re-recording upserts the same day and irritant`() {
        val first = useCase.recordIrritantExposure(
            DEFAULT_DATE,
            Irritant.DAIRY,
            ExposureState.PRESENT,
        )
        clock.current = clock.current.plusSeconds(120)
        val second = useCase.recordIrritantExposure(
            DEFAULT_DATE,
            Irritant.DAIRY,
            ExposureState.ABSENT,
        )

        val stored = repository.findByDateAndIrritant(DEFAULT_DATE, Irritant.DAIRY)!!
        assertEquals(1, repository.all().size)
        assertEquals(ExposureState.ABSENT, stored.state)
        assertEquals(clock.current, stored.recordedAt)
        assertEquals(first.date, second.date)
    }
}
