package com.domus.chores.core

import java.util.UUID

interface HistoryRepository {
    fun append(event: HistoryEvent)

    /** Returns the chore's events newest first. */
    fun findByChoreId(choreId: UUID): List<HistoryEvent>
}
