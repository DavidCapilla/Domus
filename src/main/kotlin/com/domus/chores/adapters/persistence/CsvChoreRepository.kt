package com.domus.chores.adapters.persistence

import com.domus.chores.core.Area
import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreRepository
import com.domus.shared.persistence.writeAtomically
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import java.util.UUID

@Repository
class CsvChoreRepository(
    @param:Value("\${domus.persistence.csv.path}") private val csvPath: Path,
) : ChoreRepository {
    private fun readAll(): List<Chore> {
        if (!Files.exists(csvPath)) return emptyList()
        return Files
            .readAllLines(csvPath)
            .drop(1)
            .filter { it.isNotBlank() }
            .map { line ->
                val parts = line.split(",", limit = 7)
                Chore(
                    id = UUID.fromString(parts[0]),
                    name = ChoreName.of(parts[1]),
                    dueDate = LocalDate.parse(parts[2]),
                    schedule = parseSchedule(parts[3]),
                    area = Area.valueOf(parts[4]),
                    assigneeId = parts.getOrNull(5)?.takeIf { it.isNotBlank() },
                    autoRotate = parts.getOrNull(6) == "true",
                )
            }
    }

    private fun writeAll(chores: List<Chore>) {
        val lines = mutableListOf("id,name,dueDate,scheduleType,area,assignee,autoRotate")
        lines.addAll(chores.map { it.toCsvLine() })
        writeAtomically(csvPath, lines)
    }

    private fun Chore.toCsvLine(): String =
        listOf(
            id.toString(),
            name.value,
            dueDate.toString(),
            formatSchedule(schedule),
            area.name,
            assigneeId.orEmpty(),
            autoRotate.toString(),
        ).joinToString(",")

    @Synchronized
    override fun findAll(): List<Chore> = readAll()

    @Synchronized
    override fun findByName(name: ChoreName): Chore? = readAll().find { it.name == name }

    @Synchronized
    override fun findById(id: UUID): Chore? = readAll().find { it.id == id }

    @Synchronized
    override fun save(chore: Chore): Boolean {
        val chores = readAll().toMutableList()
        if (chores.any { it.id == chore.id }) return false
        chores.add(chore)
        writeAll(chores)
        return true
    }

    @Synchronized
    override fun update(chore: Chore): Boolean {
        val chores = readAll().toMutableList()
        val index = chores.indexOfFirst { it.id == chore.id }
        if (index == -1) return false
        chores[index] = chore
        writeAll(chores)
        return true
    }

    @Synchronized
    override fun delete(id: UUID): Boolean {
        val chores = readAll().toMutableList()
        val removed = chores.removeAll { it.id == id }
        if (removed) writeAll(chores)
        return removed
    }
}
