package com.domus.stool.application

import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ListIrritantExposuresUseCaseTest {

    private val repository = InMemoryIrritantExposureRepository()
    private val useCase = ListIrritantExposuresUseCase(repository)

    @Test
    fun `range list returns only stored rows ordered by date and irritant`() {
        repository.save(
            irritantExposure(
                date = DEFAULT_DATE.plusDays(1),
                irritant = Irritant.ALCOHOL,
                state = ExposureState.PRESENT,
            ),
        )
        repository.save(
            irritantExposure(
                date = DEFAULT_DATE,
                irritant = Irritant.DAIRY,
                state = ExposureState.ABSENT,
            ),
        )
        repository.save(
            irritantExposure(
                date = DEFAULT_DATE,
                irritant = Irritant.CAFFEINE,
                state = ExposureState.PRESENT,
            ),
        )
        repository.save(
            irritantExposure(
                date = DEFAULT_DATE.minusDays(1),
                irritant = Irritant.DAIRY,
                state = ExposureState.PRESENT,
            ),
        )

        val dtos = useCase.listIrritantExposures(DEFAULT_DATE, DEFAULT_DATE.plusDays(1))

        assertEquals(3, dtos.size)
        assertEquals(
            listOf("CAFFEINE", "DAIRY", "ALCOHOL"),
            dtos.map { it.irritant.name },
        )
        assertTrue(dtos.all { it.state != "UNKNOWN" })
    }
}
