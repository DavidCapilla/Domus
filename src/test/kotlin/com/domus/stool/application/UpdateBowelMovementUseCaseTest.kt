package com.domus.stool.application

import com.domus.stool.application.exception.BowelMovementNotFoundException
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class UpdateBowelMovementUseCaseTest {

    private val repository = InMemoryBowelMovementRepository()
    private val clock = MutableClock()
    private val useCase = UpdateBowelMovementUseCase(repository, clock)

    @Test
    fun `update performs a full replacement and advances updatedAt`() {
        val existing = bowelMovement(notes = "old", createdAt = clock.current.minusSeconds(60))
        repository.save(existing)
        clock.current = clock.current.plusSeconds(300)

        val dto = useCase.updateBowelMovement(
            id = existing.id,
            occurredAt = Instant.parse("2026-06-08T09:00:00Z"),
            stoolForm = StoolForm.LIQUID,
            urgency = Urgency.NONE,
            explosive = true,
            wipesNeeded = null,
            floating = false,
            mucusObserved = true,
            odor = null,
            bloating = true,
            notes = "new",
        )

        val stored = repository.findById(existing.id)!!
        assertEquals(Instant.parse("2026-06-08T09:00:00Z"), stored.occurredAt)
        assertEquals(StoolForm.LIQUID, stored.stoolForm)
        assertEquals(Urgency.NONE, stored.urgency)
        assertEquals(true, stored.explosive)
        assertNull(stored.wipesNeeded)
        assertEquals(false, stored.floating)
        assertEquals(true, stored.mucusObserved)
        assertNull(stored.odor)
        assertEquals(true, stored.bloating)
        assertEquals("new", stored.notes)
        assertEquals(clock.current, stored.updatedAt)
        assertEquals("LIQUID", dto.stoolForm.name)
    }

    @Test
    fun `update throws when the bowel movement is missing`() {
        assertThrows(BowelMovementNotFoundException::class.java) {
            useCase.updateBowelMovement(
                id = BowelMovementId(UUID.randomUUID()),
                occurredAt = Instant.parse("2026-06-08T08:00:00Z"),
                stoolForm = StoolForm.SMOOTH_SOFT_SAUSAGE,
                urgency = Urgency.MILD,
                explosive = false,
            )
        }
    }
}
