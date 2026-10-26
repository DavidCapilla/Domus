package com.domus.stool.application

import com.domus.stool.application.exception.BowelMovementNotFoundException
import com.domus.stool.application.exception.ValidationException
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.Odor
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class BowelMovementUseCasesTest {

    private val repository = InMemoryBowelMovementRepository()
    private val clock = MutableClock()
    private val log = LogBowelMovementUseCase(repository, clock)
    private val update = UpdateBowelMovementUseCase(repository, clock)
    private val delete = DeleteBowelMovementUseCase(repository)
    private val get = GetBowelMovementUseCase(repository)
    private val list = ListBowelMovementsUseCase(repository)

    private fun logMovement(
        occurredAt: Instant = Instant.parse("2026-06-08T08:00:00Z"),
        stoolForm: StoolForm = StoolForm.SMOOTH_SOFT_SAUSAGE,
        urgency: Urgency = Urgency.MILD,
        explosive: Boolean = false,
        wipesNeeded: Int? = 2,
        floating: Boolean? = null,
        mucusObserved: Boolean? = null,
        odor: Odor? = null,
        bloating: Boolean? = null,
        notes: String? = null,
    ): BowelMovementId = log.logBowelMovement(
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
        val id = logMovement()

        val stored = repository.findById(id)!!
        assertEquals(clock.current, stored.createdAt)
        assertEquals(clock.current, stored.updatedAt)
        assertEquals(id, stored.id)
    }

    @Test
    fun `log maps domain validation failures to validation exceptions`() {
        val ex = assertThrows(ValidationException::class.java) {
            logMovement(wipesNeeded = -1)
        }

        assertEquals("wipesNeeded", ex.field)
        assertEquals(0, repository.all().size)
    }

    @Test
    fun `log rejects occurredAt too far in the future`() {
        val ex = assertThrows(ValidationException::class.java) {
            logMovement(occurredAt = clock.current.plusSeconds(600))
        }

        assertEquals("occurredAt", ex.field)
    }

    @Test
    fun `get returns a presentation ready view with labels and ordinals`() {
        val id = logMovement(
            stoolForm = StoolForm.FORMED_BUT_SOFT,
            urgency = Urgency.EXTREME,
            explosive = true,
            wipesNeeded = null,
            odor = Odor.STRONG,
            notes = "  after lunch  ",
        )

        val view = get.getBowelMovement(id)!!

        assertEquals(id.value.toString(), view.id)
        assertEquals(clock.current.minusSeconds(7200).toString(), view.occurredAt)
        assertEquals("FORMED_BUT_SOFT", view.stoolForm.name)
        assertEquals("Formed but softer than normal", view.stoolForm.label)
        assertEquals(5, view.stoolForm.sortOrder)
        assertEquals(4.5, view.stoolForm.bristolEquivalent)
        assertEquals("EXTREME", view.urgency.name)
        assertEquals(3, view.urgency.level)
        assertEquals(true, view.explosive)
        assertNull(view.wipesNeeded)
        assertEquals("STRONG", view.odor!!.name)
        assertEquals("after lunch", view.notes)
    }

    @Test
    fun `get returns null when the bowel movement does not exist`() {
        assertNull(get.getBowelMovement(BowelMovementId(UUID.randomUUID())))
    }

    @Test
    fun `update performs a full replacement and advances updatedAt`() {
        val id = logMovement(notes = "old")
        clock.current = clock.current.plusSeconds(300)

        val view = update.updateBowelMovement(
            id = id,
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

        val stored = repository.findById(id)!!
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
        assertEquals("LIQUID", view.stoolForm.name)
    }

    @Test
    fun `update throws when the bowel movement is missing`() {
        assertThrows(BowelMovementNotFoundException::class.java) {
            update.updateBowelMovement(
                id = BowelMovementId(UUID.randomUUID()),
                occurredAt = Instant.parse("2026-06-08T08:00:00Z"),
                stoolForm = StoolForm.SMOOTH_SOFT_SAUSAGE,
                urgency = Urgency.MILD,
                explosive = false,
            )
        }
    }

    @Test
    fun `delete is idempotent`() {
        val id = logMovement()

        delete.deleteBowelMovement(id)
        delete.deleteBowelMovement(id)

        assertFalse(repository.findById(id) != null)
        assertTrue(repository.all().isEmpty())
    }

    @Test
    fun `list returns views ordered by occurredAt ascending`() {
        logMovement(occurredAt = Instant.parse("2026-06-08T09:00:00Z"))
        logMovement(occurredAt = Instant.parse("2026-06-08T07:00:00Z"))
        logMovement(occurredAt = Instant.parse("2026-06-08T08:00:00Z"))

        val views = list.listBowelMovements(
            Instant.parse("2026-06-08T00:00:00Z"),
            Instant.parse("2026-06-08T23:59:59Z"),
        )

        assertEquals(
            listOf(
                "2026-06-08T07:00:00Z",
                "2026-06-08T08:00:00Z",
                "2026-06-08T09:00:00Z",
            ),
            views.map { it.occurredAt },
        )
    }

    @Test
    fun `list range is inclusive`() {
        val from = Instant.parse("2026-06-08T08:00:00Z")
        val to = Instant.parse("2026-06-08T09:00:00Z")
        logMovement(occurredAt = from)
        logMovement(occurredAt = to)
        logMovement(occurredAt = from.minusSeconds(1))
        logMovement(occurredAt = to.plusSeconds(1))

        assertEquals(2, list.listBowelMovements(from, to).size)
    }
}
