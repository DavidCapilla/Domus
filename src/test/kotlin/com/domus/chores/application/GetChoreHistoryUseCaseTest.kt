package com.domus.chores.application

import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryRepository
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

class GetChoreHistoryUseCaseTest {
    private val historyRepository = mock<HistoryRepository>()
    private val useCase = GetChoreHistoryUseCase(historyRepository)

    @Test
    fun `returns the repository history for the chore`() {
        val chore = createChore(name = "Clean kitchen")
        val event =
            HistoryEvent(
                eventId = UUID.randomUUID(),
                type = HistoryEventType.CREATED,
                occurredAt = Instant.parse("2026-06-09T10:00:00Z"),
                snapshot = chore,
            )
        whenever(historyRepository.findByChoreId(chore.id)).doReturn(listOf(event))

        assertEquals(listOf(event), useCase.getHistory(chore.id))
    }

    @Test
    fun `returns empty list when the chore has no history`() {
        val id = UUID.randomUUID()
        whenever(historyRepository.findByChoreId(id)).doReturn(emptyList())

        assertEquals(emptyList<HistoryEvent>(), useCase.getHistory(id))
    }
}
