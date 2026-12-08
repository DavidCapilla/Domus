package com.domus.chores.adapters.persistence

import com.domus.chores.core.Area
import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.domus.chores.core.Schedule
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import java.time.Instant
import java.util.UUID

class CsvHistoryRepositoryTest {
    @TempDir
    lateinit var tempDir: Path

    private fun repository() = CsvHistoryRepository(tempDir.resolve("history.csv"))

    @Test
    fun `returns empty list when the file does not exist`() {
        assertTrue(repository().findByChoreId(UUID.randomUUID()).isEmpty())
    }

    @Test
    fun `round-trips an event snapshot and outcome`() {
        val repository = repository()
        val chore =
            createChore(
                name = "Water plants",
                dueDate = java.time.LocalDate.parse("2026-06-12"),
                schedule = Schedule.EveryNDays(3),
                area = Area.EXTERIOR,
                assigneeId = "partner",
                autoRotate = true,
            )
        val event =
            HistoryEvent(
                eventId = UUID.randomUUID(),
                type = HistoryEventType.COMPLETED,
                occurredAt = Instant.parse("2026-06-09T10:00:00Z"),
                snapshot = chore,
                outcome = HistoryOutcome.CONTINUED,
            )

        repository.append(event)

        assertEquals(listOf(event), repository.findByChoreId(chore.id))
    }

    @Test
    fun `returns events newest first`() {
        val repository = repository()
        val chore = createChore(name = "Clean kitchen")
        val older = event(chore, HistoryEventType.CREATED, "2026-06-09T10:00:00Z")
        val newer = event(chore, HistoryEventType.UPDATED, "2026-06-09T11:00:00Z")

        repository.append(older)
        repository.append(newer)

        assertEquals(listOf(newer, older), repository.findByChoreId(chore.id))
    }

    @Test
    fun `returns newest append first when timestamps tie`() {
        val repository = repository()
        val chore = createChore(name = "Clean kitchen")
        val first = event(chore, HistoryEventType.CREATED, "2026-06-09T10:00:00Z")
        val second = event(chore, HistoryEventType.UPDATED, "2026-06-09T10:00:00Z")

        repository.append(first)
        repository.append(second)

        assertEquals(listOf(second, first), repository.findByChoreId(chore.id))
    }

    @Test
    fun `returns only the requested chore's events`() {
        val repository = repository()
        val kitchen = createChore(name = "Clean kitchen")
        val laundry = createChore(name = "Do laundry")

        repository.append(event(kitchen, HistoryEventType.CREATED, "2026-06-09T10:00:00Z"))
        repository.append(event(laundry, HistoryEventType.CREATED, "2026-06-09T10:00:00Z"))

        assertEquals(1, repository.findByChoreId(kitchen.id).size)
        assertEquals(kitchen.id, repository.findByChoreId(kitchen.id).single().choreId)
    }

    private fun event(
        chore: com.domus.chores.core.Chore,
        type: HistoryEventType,
        at: String,
    ) = HistoryEvent(
        eventId = UUID.randomUUID(),
        type = type,
        occurredAt = Instant.parse(at),
        snapshot = chore,
    )
}
