package com.domus.stool.application

import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DeleteBowelMovementUseCaseTest {

    private val repository = InMemoryBowelMovementRepository()
    private val useCase = DeleteBowelMovementUseCase(repository)

    @Test
    fun `delete is idempotent`() {
        val bowelMovement = bowelMovement()
        repository.save(bowelMovement)

        useCase.deleteBowelMovement(bowelMovement.id)
        useCase.deleteBowelMovement(bowelMovement.id)

        assertNull(repository.findById(bowelMovement.id))
        assertTrue(repository.all().isEmpty())
    }
}
