package com.domus.stool.application

import com.domus.stool.core.SleepQuality
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RecordSleepQualityUseCaseTest {

    private val repository = InMemoryDailyContextRepository()
    private val clock = MutableClock()
    private val useCase = RecordSleepQualityUseCase(repository, clock)

    @Test
    fun `recording sleep quality updates the existing context and preserves the first factor`() {
        repository.save(dailyContext(stressLevel = 3, createdAt = clock.current))
        clock.current = clock.current.plusSeconds(120)

        val dto = useCase.recordSleepQuality(DEFAULT_DATE, SleepQuality.GOOD)

        val stored = repository.findByDate(DEFAULT_DATE)!!
        assertEquals(3, stored.stressLevel)
        assertEquals(SleepQuality.GOOD, stored.sleepQuality)
        assertEquals("GOOD", dto.sleepQuality!!.name)
        assertEquals("Good", dto.sleepQuality!!.label)
        assertEquals(clock.current, stored.updatedAt)
        assertEquals(1, repository.all().size)
    }
}
