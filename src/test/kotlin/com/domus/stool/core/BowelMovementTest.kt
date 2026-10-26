package com.domus.stool.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.util.UUID

class BowelMovementTest {

    private val now: Instant = Instant.parse("2026-06-08T10:00:00Z")
    private val id = BowelMovementId(UUID.randomUUID())
    private val occurredAt: Instant = now.minusSeconds(3600)

    @Test
    fun `log sets timestamps and preserves unset optional fields as null`() {
        val bm = BowelMovement.log(
            id = id,
            occurredAt = occurredAt,
            stoolForm = StoolForm.FORMED_BUT_SOFT,
            urgency = Urgency.MILD,
            explosive = false,
            now = now,
        )

        assertEquals(now, bm.createdAt)
        assertEquals(now, bm.updatedAt)
        assertNull(bm.wipesNeeded)
        assertNull(bm.floating)
        assertNull(bm.mucusObserved)
        assertNull(bm.odor)
        assertNull(bm.bloating)
        assertNull(bm.notes)
    }

    @Test
    fun `log trims notes and normalizes blank notes to null`() {
        val trimmed = bmWith(notes = "  hello  ")
        val blank = bmWith(notes = "   ")

        assertEquals("hello", trimmed.notes)
        assertNull(blank.notes)
    }

    @Test
    fun `log rejects notes longer than 2000 characters`() {
        val ex = assertThrows(InvalidBowelMovement::class.java) {
            bmWith(notes = "a".repeat(2001))
        }
        assertEquals("notes", ex.field)
    }

    @Test
    fun `log rejects negative wipes`() {
        val ex = assertThrows(InvalidBowelMovement::class.java) {
            bmWith(wipesNeeded = -1)
        }
        assertEquals("wipesNeeded", ex.field)
    }

    @Test
    fun `log rejects wipes above the sanity bound`() {
        val ex = assertThrows(InvalidBowelMovement::class.java) {
            bmWith(wipesNeeded = 51)
        }
        assertEquals("wipesNeeded", ex.field)
    }

    @Test
    fun `log accepts wipes at both bounds`() {
        assertEquals(0, bmWith(wipesNeeded = 0).wipesNeeded)
        assertEquals(50, bmWith(wipesNeeded = 50).wipesNeeded)
    }

    @Test
    fun `log rejects occurredAt beyond the tolerated future skew`() {
        val ex = assertThrows(InvalidBowelMovement::class.java) {
            BowelMovement.log(
                id = id,
                occurredAt = now.plus(Duration.ofMinutes(5)).plusSeconds(1),
                stoolForm = StoolForm.LIQUID,
                urgency = Urgency.NONE,
                explosive = false,
                now = now,
            )
        }
        assertEquals("occurredAt", ex.field)
    }

    @Test
    fun `log accepts occurredAt exactly at the future skew boundary`() {
        val bm = BowelMovement.log(
            id = id,
            occurredAt = now.plus(Duration.ofMinutes(5)),
            stoolForm = StoolForm.LIQUID,
            urgency = Urgency.NONE,
            explosive = false,
            now = now,
        )
        assertEquals(now.plus(Duration.ofMinutes(5)), bm.occurredAt)
    }

    @Test
    fun `log honours a custom tolerated future skew`() {
        val bm = BowelMovement.log(
            id = id,
            occurredAt = now.plus(Duration.ofMinutes(1)),
            stoolForm = StoolForm.LIQUID,
            urgency = Urgency.NONE,
            explosive = false,
            now = now,
            toleratedFutureSkew = Duration.ofMinutes(2),
        )
        assertEquals(now.plus(Duration.ofMinutes(1)), bm.occurredAt)
    }

    @Test
    fun `update replaces fields, keeps identity and creation time and sets updatedAt`() {
        val original = bmWith(notes = "first")
        val updatedAt = now.plusSeconds(120)

        val updated = original.update(
            occurredAt = original.occurredAt.minusSeconds(60),
            stoolForm = StoolForm.MUSHY_NO_SHAPE,
            urgency = Urgency.EXTREME,
            explosive = true,
            wipesNeeded = 4,
            floating = false,
            mucusObserved = true,
            odor = Odor.UNUSUALLY_FOUL,
            bloating = false,
            notes = " second ",
            now = updatedAt,
        )

        assertEquals(original.id, updated.id)
        assertEquals(original.createdAt, updated.createdAt)
        assertEquals(updatedAt, updated.updatedAt)
        assertEquals(original.occurredAt.minusSeconds(60), updated.occurredAt)
        assertEquals(StoolForm.MUSHY_NO_SHAPE, updated.stoolForm)
        assertEquals(Urgency.EXTREME, updated.urgency)
        assertEquals(true, updated.explosive)
        assertEquals(4, updated.wipesNeeded)
        assertEquals(false, updated.floating)
        assertEquals(true, updated.mucusObserved)
        assertEquals(Odor.UNUSUALLY_FOUL, updated.odor)
        assertEquals(false, updated.bloating)
        assertEquals("second", updated.notes)
    }

    @Test
    fun `update validates occurredAt against now`() {
        val original = bmWith()
        val ex = assertThrows(InvalidBowelMovement::class.java) {
            original.update(
                occurredAt = now.plus(Duration.ofHours(1)),
                stoolForm = StoolForm.LIQUID,
                urgency = Urgency.NONE,
                explosive = false,
                wipesNeeded = null,
                floating = null,
                mucusObserved = null,
                odor = null,
                bloating = null,
                notes = null,
                now = now,
            )
        }
        assertEquals("occurredAt", ex.field)
    }

    private fun bmWith(
        notes: String? = null,
        wipesNeeded: Int? = null,
    ): BowelMovement =
        BowelMovement.log(
            id = id,
            occurredAt = occurredAt,
            stoolForm = StoolForm.SMOOTH_SOFT_SAUSAGE,
            urgency = Urgency.NONE,
            explosive = false,
            wipesNeeded = wipesNeeded,
            notes = notes,
            now = now,
        )
}
