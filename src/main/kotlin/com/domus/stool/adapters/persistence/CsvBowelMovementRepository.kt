package com.domus.stool.adapters.persistence

import com.domus.stool.core.BowelMovement
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.BowelMovementRepository
import com.domus.stool.core.Odor
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.UUID

@Repository
class CsvBowelMovementRepository(
    @Value("\${domus.persistence.csv.bowel-movements}") private val csvPath: Path,
) : BowelMovementRepository {

    companion object {
        private val HEADER = listOf(
            "id",
            "occurredAt",
            "stoolForm",
            "urgency",
            "explosive",
            "wipesNeeded",
            "floating",
            "mucusObserved",
            "odor",
            "bloating",
            "notes",
            "createdAt",
            "updatedAt",
        )
    }

    @Synchronized
    override fun save(bm: BowelMovement): BowelMovement {
        val all = readAll().filterNot { it.id == bm.id }
        writeAll(all + bm)
        return bm
    }

    @Synchronized
    override fun findById(id: BowelMovementId): BowelMovement? =
        readAll().firstOrNull { it.id == id }

    @Synchronized
    override fun delete(id: BowelMovementId): Boolean {
        val all = readAll()
        val remaining = all.filterNot { it.id == id }
        if (remaining.size == all.size) return false
        writeAll(remaining)
        return true
    }

    @Synchronized
    override fun findByOccurredAtBetween(from: Instant, to: Instant): List<BowelMovement> =
        readAll().filter { !it.occurredAt.isBefore(from) && !it.occurredAt.isAfter(to) }

    private fun readAll(): List<BowelMovement> {
        if (!Files.exists(csvPath)) return emptyList()
        return CsvCodec.parse(Files.readString(csvPath))
            .drop(1)
            .filter { row -> row.any { it.isNotEmpty() } }
            .map { it.toBowelMovement() }
    }

    private fun writeAll(bowelMovements: Collection<BowelMovement>) {
        val parent = csvPath.toAbsolutePath().parent
        if (parent != null) Files.createDirectories(parent)
        val rows = listOf(HEADER) + bowelMovements.sortedBy { it.occurredAt }.map { it.toRow() }
        Files.writeString(csvPath, CsvCodec.format(rows))
    }

    private fun List<String>.toBowelMovement(): BowelMovement = BowelMovement.restore(
        id = BowelMovementId(UUID.fromString(this[0])),
        occurredAt = Instant.parse(this[1]),
        stoolForm = StoolForm.valueOf(this[2]),
        urgency = Urgency.valueOf(this[3]),
        explosive = this[4].toBooleanStrict(),
        wipesNeeded = this[5].toNullableInt(),
        floating = this[6].toNullableBoolean(),
        mucusObserved = this[7].toNullableBoolean(),
        odor = this[8].toNullableEnum<Odor>(),
        bloating = this[9].toNullableBoolean(),
        notes = this[10].nullIfEmpty(),
        createdAt = Instant.parse(this[11]),
        updatedAt = Instant.parse(this[12]),
    )

    private fun BowelMovement.toRow(): List<String> = listOf(
        id.value.toString(),
        occurredAt.toString(),
        stoolForm.name,
        urgency.name,
        explosive.toString(),
        wipesNeeded?.toString().orEmpty(),
        floating?.toString().orEmpty(),
        mucusObserved?.toString().orEmpty(),
        odor?.name.orEmpty(),
        bloating?.toString().orEmpty(),
        notes.orEmpty(),
        createdAt.toString(),
        updatedAt.toString(),
    )
}
