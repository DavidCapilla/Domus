package com.domus.stool.application

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ListDailyContextsUseCaseTest {

    private val repository = InMemoryDailyContextRepository()
    private val useCase = ListDailyContextsUseCase(repository)

    @Test
    fun `list returns dtos ordered by date`() {
        repository.save(dailyContext(date = DEFAULT_DATE.plusDays(2), stressLevel = 3))
        repository.save(dailyContext(date = DEFAULT_DATE, stressLevel = 1))
        repository.save(dailyContext(date = DEFAULT_DATE.plusDays(1), stressLevel = 2))

        val dtos = useCase.listDailyContexts(DEFAULT_DATE, DEFAULT_DATE.plusDays(2))

        assertEquals(
            listOf("2026-06-08", "2026-06-09", "2026-06-10"),
            dtos.map { it.date },
        )
    }
}
