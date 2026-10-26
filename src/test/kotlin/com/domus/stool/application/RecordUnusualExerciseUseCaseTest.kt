package com.domus.stool.application

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RecordUnusualExerciseUseCaseTest {

    private val repository = InMemoryDailyContextRepository()
    private val useCase = RecordUnusualExerciseUseCase(repository, MutableClock())

    @Test
    fun `recording unusual exercise preserves an explicit false`() {
        val dto = useCase.recordUnusualExercise(DEFAULT_DATE, false)

        assertEquals(false, dto.unusualExercise)
        assertEquals(false, repository.findByDate(DEFAULT_DATE)!!.unusualExercise)
    }
}
