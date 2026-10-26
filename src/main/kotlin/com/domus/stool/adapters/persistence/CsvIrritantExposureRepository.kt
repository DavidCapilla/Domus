package com.domus.stool.adapters.persistence

import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposure
import com.domus.stool.core.IrritantExposureId
import com.domus.stool.core.IrritantExposureRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

@Repository
class CsvIrritantExposureRepository(
    @Value("\${domus.persistence.csv.irritant-exposures}") private val csvPath: Path,
) : IrritantExposureRepository {

    companion object {
        private val HEADER = listOf(
            "id",
            "date",
            "irritant",
            "state",
            "recordedAt",
        )
    }

    @Synchronized
    override fun save(exposure: IrritantExposure): IrritantExposure {
        val all = readAll().filterNot {
            it.id == exposure.id || (it.date == exposure.date && it.irritant == exposure.irritant)
        }
        writeAll(all + exposure)
        return exposure
    }

    @Synchronized
    override fun findById(id: IrritantExposureId): IrritantExposure? =
        readAll().firstOrNull { it.id == id }

    @Synchronized
    override fun findByDateAndIrritant(date: LocalDate, irritant: Irritant): IrritantExposure? =
        readAll().firstOrNull { it.date == date && it.irritant == irritant }

    @Synchronized
    override fun findByDate(date: LocalDate): List<IrritantExposure> =
        readAll().filter { it.date == date }.sortedBy { it.irritant.ordinal }

    @Synchronized
    override fun findByDateBetween(from: LocalDate, to: LocalDate): List<IrritantExposure> =
        readAll()
            .filter { !it.date.isBefore(from) && !it.date.isAfter(to) }
            .sortedWith(compareBy({ it.date }, { it.irritant.ordinal }))

    @Synchronized
    override fun delete(id: IrritantExposureId): Boolean {
        val all = readAll()
        val remaining = all.filterNot { it.id == id }
        if (remaining.size == all.size) return false
        writeAll(remaining)
        return true
    }

    @Synchronized
    override fun deleteByDateAndIrritant(date: LocalDate, irritant: Irritant): Boolean {
        val all = readAll()
        val remaining = all.filterNot { it.date == date && it.irritant == irritant }
        if (remaining.size == all.size) return false
        writeAll(remaining)
        return true
    }

    private fun readAll(): List<IrritantExposure> {
        if (!Files.exists(csvPath)) return emptyList()
        return CsvCodec.parse(Files.readString(csvPath))
            .drop(1)
            .filter { row -> row.any { it.isNotEmpty() } }
            .map { it.toIrritantExposure() }
    }

    private fun writeAll(exposures: Collection<IrritantExposure>) {
        val parent = csvPath.toAbsolutePath().parent
        if (parent != null) Files.createDirectories(parent)
        val rows = listOf(HEADER) +
            exposures
                .sortedWith(compareBy({ it.date }, { it.irritant.ordinal }))
                .map { it.toRow() }
        Files.writeString(csvPath, CsvCodec.format(rows))
    }

    private fun List<String>.toIrritantExposure(): IrritantExposure = IrritantExposure.restore(
        id = IrritantExposureId(UUID.fromString(this[0])),
        date = LocalDate.parse(this[1]),
        irritant = Irritant.valueOf(this[2]),
        state = ExposureState.valueOf(this[3]),
        recordedAt = Instant.parse(this[4]),
    )

    private fun IrritantExposure.toRow(): List<String> = listOf(
        id.value.toString(),
        date.toString(),
        irritant.name,
        state.name,
        recordedAt.toString(),
    )
}
