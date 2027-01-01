package com.domus.chores.core

import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class HistoryEventTest {
    private val snapshot = createChore(name = "Clean kitchen")

    @Test
    fun `only completed events may carry an outcome`() {
        assertThrows(IllegalArgumentException::class.java) {
            HistoryEvent(
                eventId = UUID.randomUUID(),
                type = HistoryEventType.CREATED,
                occurredAt = Instant.now(),
                snapshot = snapshot,
                outcome = HistoryOutcome.FINISHED,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            HistoryEvent(
                eventId = UUID.randomUUID(),
                type = HistoryEventType.COMPLETED,
                occurredAt = Instant.now(),
                snapshot = snapshot,
            )
        }
    }

    @Test
    fun `actor is optional and defaults to none`() {
        val event =
            HistoryEvent(
                eventId = UUID.randomUUID(),
                type = HistoryEventType.CREATED,
                occurredAt = Instant.now(),
                snapshot = snapshot,
            )

        assertEquals(null, event.actorId)
    }

    @Test
    fun `actor can be recorded on any event type`() {
        val event =
            HistoryEvent(
                eventId = UUID.randomUUID(),
                type = HistoryEventType.UPDATED,
                occurredAt = Instant.now(),
                snapshot = snapshot,
                actorId = "partner",
            )

        assertEquals("partner", event.actorId)
    }
}
