package com.domus.stool.adapters.persistence

import com.domus.stool.core.BowelMovement
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.DailyContext
import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposure
import com.domus.stool.core.IrritantExposureId
import com.domus.stool.core.Odor
import com.domus.stool.core.SleepQuality
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class CsvRepositoriesTest {

    private val now = Instant.parse("2026-06-08T10:00:00Z")

    @Test
    fun `bowel movements round trip through csv with quoted notes`(@TempDir dir: Path) {
        val path = dir.resolve("bowel-movements.csv")
        val repository = CsvBowelMovementRepository(path)
        val bowelMovement = BowelMovement.log(
            id = BowelMovementId(UUID.randomUUID()),
            occurredAt = Instant.parse("2026-06-08T08:00:00Z"),
            stoolForm = StoolForm.FORMED_BUT_SOFT,
            urgency = Urgency.MILD,
            explosive = true,
            wipesNeeded = null,
            floating = false,
            mucusObserved = true,
            odor = Odor.STRONG,
            bloating = false,
            notes = "urgent, \"very\"\nsecond line",
            now = now,
        )

        repository.save(bowelMovement)

        val reloaded = CsvBowelMovementRepository(path).findById(bowelMovement.id)!!
        assertEquals(bowelMovement.occurredAt, reloaded.occurredAt)
        assertEquals(bowelMovement.stoolForm, reloaded.stoolForm)
        assertEquals(bowelMovement.urgency, reloaded.urgency)
        assertEquals(bowelMovement.explosive, reloaded.explosive)
        assertNull(reloaded.wipesNeeded)
        assertEquals(false, reloaded.floating)
        assertEquals(true, reloaded.mucusObserved)
        assertEquals(Odor.STRONG, reloaded.odor)
        assertEquals(false, reloaded.bloating)
        assertEquals("urgent, \"very\"\nsecond line", reloaded.notes)
        assertEquals(bowelMovement.createdAt, reloaded.createdAt)
        assertEquals(bowelMovement.updatedAt, reloaded.updatedAt)
        assertTrue(Files.readString(path).startsWith("id,occurredAt,stoolForm"))
    }

    @Test
    fun `bowel movement range filters inclusively and delete removes rows`(@TempDir dir: Path) {
        val repository = CsvBowelMovementRepository(dir.resolve("bowel-movements.csv"))
        val first = BowelMovement.log(
            id = BowelMovementId(UUID.randomUUID()),
            occurredAt = Instant.parse("2026-06-08T08:00:00Z"),
            stoolForm = StoolForm.SMOOTH_SOFT_SAUSAGE,
            urgency = Urgency.NONE,
            explosive = false,
            now = now,
        )
        val second = BowelMovement.log(
            id = BowelMovementId(UUID.randomUUID()),
            occurredAt = Instant.parse("2026-06-08T09:00:00Z"),
            stoolForm = StoolForm.SMOOTH_SOFT_SAUSAGE,
            urgency = Urgency.NONE,
            explosive = false,
            now = now,
        )
        repository.save(first)
        repository.save(second)

        assertEquals(
            listOf(first.id, second.id),
            repository.findByOccurredAtBetween(
                Instant.parse("2026-06-08T08:00:00Z"),
                Instant.parse("2026-06-08T09:00:00Z"),
            ).map { it.id },
        )
        assertTrue(repository.delete(first.id))
        assertNull(repository.findById(first.id))
    }

    @Test
    fun `daily contexts round trip and upsert by date`(@TempDir dir: Path) {
        val path = dir.resolve("daily-contexts.csv")
        val repository = CsvDailyContextRepository(path)
        val date = LocalDate.of(2026, 6, 8)
        repository.save(
            DailyContext.first(
                date = date,
                now = now,
                stressLevel = 3,
                notes = "slept, badly",
            ),
        )
        repository.save(
            DailyContext.restore(
                date = date,
                stressLevel = 4,
                sleepQuality = SleepQuality.POOR,
                unusualExercise = false,
                notes = "slept, badly",
                createdAt = now,
                updatedAt = now.plusSeconds(60),
            ),
        )

        val all = CsvDailyContextRepository(path).findByDateBetween(date, date)
        assertEquals(1, all.size)
        assertEquals(4, all.single().stressLevel)
        assertEquals(SleepQuality.POOR, all.single().sleepQuality)
        assertEquals(false, all.single().unusualExercise)
        assertEquals("slept, badly", all.single().notes)
    }

    @Test
    fun `irritant exposures upsert by date and irritant`(@TempDir dir: Path) {
        val path = dir.resolve("irritant-exposures.csv")
        val repository = CsvIrritantExposureRepository(path)
        val date = LocalDate.of(2026, 6, 8)
        val present = IrritantExposure.record(
            id = IrritantExposureId(UUID.randomUUID()),
            date = date,
            irritant = Irritant.DAIRY,
            state = ExposureState.PRESENT,
            now = now,
        )
        repository.save(present)
        val absent = IrritantExposure.record(
            id = IrritantExposureId(UUID.randomUUID()),
            date = date,
            irritant = Irritant.DAIRY,
            state = ExposureState.ABSENT,
            now = now.plusSeconds(60),
        )
        repository.save(absent)
        repository.save(
            IrritantExposure.record(
                id = IrritantExposureId(UUID.randomUUID()),
                date = date,
                irritant = Irritant.CAFFEINE,
                state = ExposureState.PRESENT,
                now = now,
            ),
        )

        val reloaded = CsvIrritantExposureRepository(path)
        val forDate = reloaded.findByDate(date)
        assertEquals(2, forDate.size)
        assertEquals(listOf(Irritant.CAFFEINE, Irritant.DAIRY), forDate.map { it.irritant })
        assertEquals(ExposureState.ABSENT, reloaded.findByDateAndIrritant(date, Irritant.DAIRY)!!.state)
        assertEquals(now.plusSeconds(60), reloaded.findByDateAndIrritant(date, Irritant.DAIRY)!!.recordedAt)
        assertTrue(reloaded.deleteByDateAndIrritant(date, Irritant.DAIRY))
        assertNull(reloaded.findByDateAndIrritant(date, Irritant.DAIRY))
    }
}
