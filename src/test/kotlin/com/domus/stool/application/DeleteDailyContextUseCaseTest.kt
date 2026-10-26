package com.domus.stool.application

import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class DeleteDailyContextUseCaseTest {

    private val repository = InMemoryDailyContextRepository()
    private val useCase = DeleteDailyContextUseCase(repository)

    @Test
    fun `delete is idempotent`() {
        repository.save(dailyContext())

        useCase.deleteDailyContext(DEFAULT_DATE)
        useCase.deleteDailyContext(DEFAULT_DATE)

        assertNull(repository.findByDate(DEFAULT_DATE))
    }
}
