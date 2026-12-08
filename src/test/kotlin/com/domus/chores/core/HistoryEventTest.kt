package com.domus.chores.core

import com.domus.chores.createChore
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
}
