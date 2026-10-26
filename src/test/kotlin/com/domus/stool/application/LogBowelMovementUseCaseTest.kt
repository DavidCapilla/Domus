package com.domus.stool.application

import com.domus.stool.application.exception.ValidationException
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.Odor
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class LogBowelMovementUseCaseTest {

    private val repository = InMemoryBowelMovementRepository()
    private val clock = MutableClock()
    private val useCase = LogBowelMovementUseCase(repository, clock)

    private fun log(
        occurredAt: Instant = DEFAULT_NOW.minusSeconds(7200),
        stoolForm: StoolForm = StoolForm.SMOOTH_SOFT_SAUSAGE,
        urgency: Urgency = Urgency.MILD,
        explosive: Boolean = false,
        wipesNeeded: Int? = 2,
        floating: Boolean? = null,
        mucusObserved: Boolean? = null,
        odor: Odor? = null,
        bloating: Boolean? = null,
        notes: String? = null,
    ): BowelMovementId = useCase.logBowelMovement(
        occurredAt = occurredAt,
        stoolForm = stoolForm,
        urgency = urgency,
        explosive = explosive,
        wipesNeeded = wipesNeeded,
        floating = floating,
        mucusObserved = mucusObserved,
        odor = odor,
        bloating = bloating,
        notes = notes,
    )

    @Test
    fun `log generates an id and stores timestamps from the clock`() {
        val id = log()

        val stored = repository.findById(id)!!
        assertEquals(clock.current, stored.createdAt)
        assertEquals(clock.current, stored.updatedAt)
        assertEquals(id, stored.id)
    }

    @Test
    fun `log keeps a backdated occurredAt separate from record timestamps`() {
        val occurredAt = clock.current.minusSeconds(10800)

        val id = log(occurredAt = occurredAt)

        val stored = repository.findById(id)!!
        assertEquals(occurredAt, stored.occurredAt)
        assertEquals(clock.current, stored.createdAt)
        assertEquals(clock.current, stored.updatedAt)
    }

    @Test
    fun `log maps domain validation failures to validation exceptions`() {
        val ex = assertThrows(ValidationException::class.java) {
            log(wipesNeeded = -1)
        }

        assertEquals("wipesNeeded", ex.field)
        assertTrue(repository.all().isEmpty())
    }

    @Test
    fun `log rejects occurredAt too far in the future`() {
        val ex = assertThrows(ValidationException::class.java) {
            log(occurredAt = clock.current.plusSeconds(600))
        }

        assertEquals("occurredAt", ex.field)
    }
}
