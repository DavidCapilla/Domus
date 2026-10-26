package com.domus.stool.application

import com.domus.stool.application.exception.ValidationException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RecordStressLevelUseCaseTest {

    private val repository = InMemoryDailyContextRepository()
    private val clock = MutableClock()
    private val useCase = RecordStressLevelUseCase(repository, clock)

    @Test
    fun `recording stress creates the day context with the clock timestamps`() {
        val dto = useCase.recordStressLevel(DEFAULT_DATE, 3)

        val stored = repository.findByDate(DEFAULT_DATE)!!
        assertEquals("2026-06-08", dto.date)
        assertEquals(3, dto.stressLevel)
        assertEquals(clock.current, stored.createdAt)
        assertEquals(clock.current, stored.updatedAt)
    }

    @Test
    fun `stress validation failures map to validation exceptions`() {
        val ex = assertThrows(ValidationException::class.java) {
            useCase.recordStressLevel(DEFAULT_DATE, 6)
        }

        assertEquals("stressLevel", ex.field)
        assertTrue(repository.all().isEmpty())
    }
}
