package com.domus.stool.application

import com.domus.stool.core.SleepQuality
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class GetDailyContextUseCaseTest {

    private val repository = InMemoryDailyContextRepository()
    private val useCase = GetDailyContextUseCase(repository)

    @Test
    fun `get returns null for an unrecorded day`() {
        assertNull(useCase.getDailyContext(DEFAULT_DATE))
    }

    @Test
    fun `get returns a dto with mapped fields`() {
        repository.save(
            dailyContext(
                stressLevel = 4,
                sleepQuality = SleepQuality.GOOD,
                unusualExercise = false,
                notes = "note",
            ),
        )

        val dto = useCase.getDailyContext(DEFAULT_DATE)!!

        assertEquals("2026-06-08", dto.date)
        assertEquals(4, dto.stressLevel)
        assertEquals("GOOD", dto.sleepQuality!!.name)
        assertEquals("Good", dto.sleepQuality!!.label)
        assertEquals(false, dto.unusualExercise)
        assertEquals("note", dto.notes)
    }
}
