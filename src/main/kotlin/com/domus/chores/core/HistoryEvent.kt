package com.domus.chores.core

import java.time.Instant
import java.util.UUID

enum class HistoryEventType {
    CREATED,
    UPDATED,
    COMPLETED,
    DELETED,
}

enum class HistoryOutcome {
    FINISHED,
    CONTINUED,
}

data class HistoryEvent(
    val eventId: UUID,
    val type: HistoryEventType,
    val occurredAt: Instant,
    val snapshot: Chore,
    val outcome: HistoryOutcome? = null,
    val actorId: String? = null,
) {
    val choreId: UUID get() = snapshot.id

    init {
        require((type == HistoryEventType.COMPLETED) == (outcome != null)) {
            "Only COMPLETED events carry an outcome"
        }
    }
}
