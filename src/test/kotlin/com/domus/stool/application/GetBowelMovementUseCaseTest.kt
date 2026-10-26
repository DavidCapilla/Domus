package com.domus.stool.application

import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.Odor
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class GetBowelMovementUseCaseTest {

    private val repository = InMemoryBowelMovementRepository()
    private val useCase = GetBowelMovementUseCase(repository)

    @Test
    fun `get returns a presentation ready dto with labels and ordinals`() {
        val bowelMovement = bowelMovement(
            occurredAt = Instant.parse("2026-06-08T08:00:00Z"),
            stoolForm = StoolForm.FORMED_BUT_SOFT,
            urgency = Urgency.EXTREME,
            explosive = true,
            wipesNeeded = null,
            odor = Odor.STRONG,
            notes = "after lunch",
        )
        repository.save(bowelMovement)

        val dto = useCase.getBowelMovement(bowelMovement.id)!!

        assertEquals(bowelMovement.id.value.toString(), dto.id)
        assertEquals("2026-06-08T08:00:00Z", dto.occurredAt)
        assertEquals("FORMED_BUT_SOFT", dto.stoolForm.name)
        assertEquals("Formed but softer than normal", dto.stoolForm.label)
        assertEquals(5, dto.stoolForm.sortOrder)
        assertEquals(4.5, dto.stoolForm.bristolEquivalent)
        assertEquals("EXTREME", dto.urgency.name)
        assertEquals(3, dto.urgency.level)
        assertEquals(true, dto.explosive)
        assertNull(dto.wipesNeeded)
        assertEquals("STRONG", dto.odor!!.name)
        assertEquals("after lunch", dto.notes)
    }

    @Test
    fun `get returns null when the bowel movement does not exist`() {
        assertNull(useCase.getBowelMovement(BowelMovementId(UUID.randomUUID())))
    }
}
