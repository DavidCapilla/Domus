package com.domus.stool.adapters.persistence

import com.domus.stool.core.DailyContext
import com.domus.stool.core.DailyContextRepository
import com.domus.stool.core.SleepQuality
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.time.LocalDate

@Repository
class CsvDailyContextRepository(
    @Value("\${domus.persistence.csv.daily-contexts}") private val csvPath: Path,
) : DailyContextRepository {

    companion object {
        private val HEADER = listOf(
            "date",
            "stressLevel",
            "sleepQuality",
            "unusualExercise",
            "notes",
            "createdAt",
            "updatedAt",
        )
    }

    @Synchronized
    override fun save(ctx: DailyContext): DailyContext {
        val all = readAll().filterNot { it.date == ctx.date }
        writeAll(all + ctx)
        return ctx
    }

    @Synchronized
    override fun findByDate(date: LocalDate): DailyContext? =
        readAll().firstOrNull { it.date == date }

    @Synchronized
    override fun deleteByDate(date: LocalDate): Boolean {
        val all = readAll()
        val remaining = all.filterNot { it.date == date }
        if (remaining.size == all.size) return false
        writeAll(remaining)
        return true
    }

    @Synchronized
    override fun findByDateBetween(from: LocalDate, to: LocalDate): List<DailyContext> =
        readAll().filter { !it.date.isBefore(from) && !it.date.isAfter(to) }

    private fun readAll(): List<DailyContext> {
        if (!Files.exists(csvPath)) return emptyList()
        return CsvCodec.parse(Files.readString(csvPath))
            .drop(1)
            .filter { row -> row.any { it.isNotEmpty() } }
            .map { it.toDailyContext() }
    }

    private fun writeAll(contexts: Collection<DailyContext>) {
        val parent = csvPath.toAbsolutePath().parent
        if (parent != null) Files.createDirectories(parent)
        val rows = listOf(HEADER) + contexts.sortedBy { it.date }.map { it.toRow() }
        Files.writeString(csvPath, CsvCodec.format(rows))
    }

    private fun List<String>.toDailyContext(): DailyContext = DailyContext.restore(
        date = LocalDate.parse(this[0]),
        stressLevel = this[1].toNullableInt(),
        sleepQuality = this[2].toNullableEnum<SleepQuality>(),
        unusualExercise = this[3].toNullableBoolean(),
        notes = this[4].nullIfEmpty(),
        createdAt = Instant.parse(this[5]),
        updatedAt = Instant.parse(this[6]),
    )

    private fun DailyContext.toRow(): List<String> = listOf(
        date.toString(),
        stressLevel?.toString().orEmpty(),
        sleepQuality?.name.orEmpty(),
        unusualExercise?.toString().orEmpty(),
        notes.orEmpty(),
        createdAt.toString(),
        updatedAt.toString(),
    )
}
