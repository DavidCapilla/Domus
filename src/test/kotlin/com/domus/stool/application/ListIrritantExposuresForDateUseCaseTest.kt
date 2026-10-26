package com.domus.stool.application

import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ListIrritantExposuresForDateUseCaseTest {

    private val repository = InMemoryIrritantExposureRepository()
    private val useCase = ListIrritantExposuresForDateUseCase(repository)

    @Test
    fun `list for a date includes every irritant and synthesizes unknown rows`() {
        repository.save(
            irritantExposure(irritant = Irritant.CAFFEINE, state = ExposureState.PRESENT),
        )
        repository.save(
            irritantExposure(irritant = Irritant.DAIRY, state = ExposureState.ABSENT),
        )

        val dtos = useCase.listIrritantExposuresForDate(DEFAULT_DATE)

        assertEquals(Irritant.entries.size, dtos.size)
        assertEquals(Irritant.entries.map { it.name }, dtos.map { it.irritant.name })
        assertEquals("PRESENT", dtos.single { it.irritant.name == "CAFFEINE" }.state)
        assertEquals("ABSENT", dtos.single { it.irritant.name == "DAIRY" }.state)
        assertEquals("UNKNOWN", dtos.single { it.irritant.name == "ALCOHOL" }.state)
        assertEquals(
            "Unknown (not recorded)",
            dtos.single { it.irritant.name == "ALCOHOL" }.stateLabel,
        )
    }
}
