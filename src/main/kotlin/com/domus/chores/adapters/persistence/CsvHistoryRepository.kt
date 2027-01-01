package com.domus.chores.adapters.persistence

import com.domus.chores.core.Area
import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreName
import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.domus.chores.core.HistoryRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Repository
class CsvHistoryRepository(
    @param:Value("\${domus.persistence.history.path}") private val csvPath: Path,
) : HistoryRepository {
    private fun readAll(): List<HistoryEvent> {
        if (!Files.exists(csvPath)) return emptyList()
        return Files
            .readAllLines(csvPath)
            .drop(1)
            .filter { it.isNotBlank() }
            .map { line ->
                val parts = line.split(",", limit = 12)
                HistoryEvent(
                    eventId = UUID.fromString(parts[0]),
                    type = HistoryEventType.valueOf(parts[2]),
                    occurredAt = Instant.parse(parts[3]),
                    snapshot =
                        Chore(
                            id = UUID.fromString(parts[1]),
                            name = ChoreName.of(parts[4]),
                            dueDate = LocalDate.parse(parts[5]),
                            schedule = parseSchedule(parts[6]),
                            area = Area.valueOf(parts[7]),
                            assigneeId = parts.getOrNull(8)?.takeIf { it.isNotBlank() },
                            autoRotate = parts.getOrNull(9) == "true",
                        ),
                    outcome = parts.getOrNull(10)?.takeIf { it.isNotBlank() }?.let(HistoryOutcome::valueOf),
                    actorId = parts.getOrNull(11)?.takeIf { it.isNotBlank() },
                )
            }
    }

    private fun HistoryEvent.toCsvLine(): String =
        listOf(
            eventId.toString(),
            choreId.toString(),
            type.name,
            occurredAt.toString(),
            snapshot.name.value,
            snapshot.dueDate.toString(),
            formatSchedule(snapshot.schedule),
            snapshot.area.name,
            snapshot.assigneeId.orEmpty(),
            snapshot.autoRotate.toString(),
            outcome?.name.orEmpty(),
            actorId.orEmpty(),
        ).joinToString(",")

    @Synchronized
    override fun append(event: HistoryEvent) {
        val events = readAll() + event
        val lines = mutableListOf("eventId,choreId,type,occurredAt,name,dueDate,scheduleType,area,assignee,autoRotate,outcome,actor")
        lines.addAll(events.map { it.toCsvLine() })
        writeAtomically(csvPath, lines)
    }

    @Synchronized
    override fun findByChoreId(choreId: UUID): List<HistoryEvent> =
        readAll().filter { it.choreId == choreId }.asReversed().sortedByDescending { it.occurredAt }
}
