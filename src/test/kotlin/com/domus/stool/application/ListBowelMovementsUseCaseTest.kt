package com.domus.stool.application

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class ListBowelMovementsUseCaseTest {

    private val repository = InMemoryBowelMovementRepository()
    private val useCase = ListBowelMovementsUseCase(repository)

    @Test
    fun `list returns dtos ordered by occurredAt ascending`() {
        repository.save(bowelMovement(occurredAt = Instant.parse("2026-06-08T09:00:00Z")))
        repository.save(bowelMovement(occurredAt = Instant.parse("2026-06-08T07:00:00Z")))
        repository.save(bowelMovement(occurredAt = Instant.parse("2026-06-08T08:00:00Z")))

        val dtos = useCase.listBowelMovements(
            Instant.parse("2026-06-08T00:00:00Z"),
            Instant.parse("2026-06-08T23:59:59Z"),
        )

        assertEquals(
            listOf(
                "2026-06-08T07:00:00Z",
                "2026-06-08T08:00:00Z",
                "2026-06-08T09:00:00Z",
            ),
            dtos.map { it.occurredAt },
        )
    }

    @Test
    fun `list range is inclusive`() {
        val from = Instant.parse("2026-06-08T08:00:00Z")
        val to = Instant.parse("2026-06-08T09:00:00Z")
        repository.save(bowelMovement(occurredAt = from))
        repository.save(bowelMovement(occurredAt = to))
        repository.save(bowelMovement(occurredAt = from.minusSeconds(1)))
        repository.save(bowelMovement(occurredAt = to.plusSeconds(1)))

        assertEquals(2, useCase.listBowelMovements(from, to).size)
    }
}
