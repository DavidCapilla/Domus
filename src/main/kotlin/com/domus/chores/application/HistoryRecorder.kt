package com.domus.chores.application

import com.domus.chores.core.Chore
import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.domus.chores.core.HistoryRepository
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
class HistoryRecorder(
    private val historyRepository: HistoryRepository,
    private val clock: Clock,
) {
    fun record(
        type: HistoryEventType,
        snapshot: Chore,
        outcome: HistoryOutcome? = null,
    ): HistoryEvent {
        val event = HistoryEvent(
            eventId = UUID.randomUUID(),
            type = type,
            occurredAt = Instant.now(clock),
            snapshot = snapshot,
            outcome = outcome,
        )
        historyRepository.append(event)
        return event
    }
}
