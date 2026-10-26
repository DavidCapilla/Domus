package com.domus.stool.application

import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RemoveIrritantExposureUseCaseTest {

    private val repository = InMemoryIrritantExposureRepository()
    private val useCase = RemoveIrritantExposureUseCase(repository)

    @Test
    fun `removing an exposure is idempotent`() {
        repository.save(
            irritantExposure(
                irritant = Irritant.DAIRY,
                state = ExposureState.ABSENT,
            ),
        )

        useCase.removeIrritantExposure(DEFAULT_DATE, Irritant.DAIRY)
        useCase.removeIrritantExposure(DEFAULT_DATE, Irritant.DAIRY)

        assertNull(repository.findByDateAndIrritant(DEFAULT_DATE, Irritant.DAIRY))
        assertTrue(repository.all().isEmpty())
    }
}
