package com.domus.chores.adapters.web

import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryRepository
import java.util.UUID

class FakeHistoryRepository : HistoryRepository {

    private val events = mutableListOf<HistoryEvent>()

    fun reset() {
        events.clear()
    }

    val allEvents: List<HistoryEvent> get() = events.toList()

    override fun append(event: HistoryEvent) {
        events.add(event)
    }

    override fun findByChoreId(choreId: UUID): List<HistoryEvent> =
        events.filter { it.choreId == choreId }.asReversed().sortedByDescending { it.occurredAt }
}
