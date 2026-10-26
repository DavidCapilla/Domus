package com.domus.stool.application

import com.domus.stool.application.exception.ValidationException
import com.domus.stool.core.SleepQuality
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.LocalDate

class DailyContextUseCasesTest {

    private val repository = InMemoryDailyContextRepository()
    private val clock = MutableClock()
    private val recordStress = RecordStressLevelUseCase(repository, clock)
    private val recordSleep = RecordSleepQualityUseCase(repository, clock)
    private val recordExercise = RecordUnusualExerciseUseCase(repository, clock)
    private val recordNotes = RecordDailyContextNotesUseCase(repository, clock)
    private val delete = DeleteDailyContextUseCase(repository)
    private val get = GetDailyContextUseCase(repository)
    private val list = ListDailyContextsUseCase(repository)

    private val date = LocalDate.of(2026, 6, 8)

    @Test
    fun `recording stress creates the day context with the clock timestamps`() {
        val view = recordStress.recordStressLevel(date, 3)

        val stored = repository.findByDate(date)!!
        assertEquals("2026-06-08", view.date)
        assertEquals(3, view.stressLevel)
        assertEquals(clock.current, stored.createdAt)
        assertEquals(clock.current, stored.updatedAt)
    }

    @Test
    fun `recording a second factor updates the existing context and preserves the first`() {
        recordStress.recordStressLevel(date, 3)
        clock.current = clock.current.plusSeconds(120)

        val view = recordSleep.recordSleepQuality(date, SleepQuality.GOOD)

        val stored = repository.findByDate(date)!!
        assertEquals(3, stored.stressLevel)
        assertEquals(SleepQuality.GOOD, stored.sleepQuality)
        assertEquals("GOOD", view.sleepQuality!!.name)
        assertEquals("Good", view.sleepQuality!!.label)
        assertEquals(clock.current, stored.updatedAt)
        assertEquals(1, repository.all().size)
    }

    @Test
    fun `recording unusual exercise preserves an explicit false`() {
        val view = recordExercise.recordUnusualExercise(date, false)

        assertEquals(false, view.unusualExercise)
        assertEquals(false, repository.findByDate(date)!!.unusualExercise)
    }

    @Test
    fun `stress validation failures map to validation exceptions`() {
        val ex = assertThrows(ValidationException::class.java) {
            recordStress.recordStressLevel(date, 6)
        }

        assertEquals("stressLevel", ex.field)
        assertEquals(0, repository.all().size)
    }

    @Test
    fun `notes can create a context and are trimmed`() {
        val view = recordNotes.recordDailyContextNotes(date, "  ate late  ")

        assertEquals("ate late", view!!.notes)
        assertEquals("ate late", repository.findByDate(date)!!.notes)
    }

    @Test
    fun `blank notes with no existing context do not persist anything`() {
        val view = recordNotes.recordDailyContextNotes(date, "   ")

        assertNull(view)
        assertEquals(0, repository.all().size)
    }

    @Test
    fun `clearing notes deletes a context that only had notes`() {
        recordNotes.recordDailyContextNotes(date, "only notes")

        val view = recordNotes.recordDailyContextNotes(date, null)

        assertNull(view)
        assertNull(repository.findByDate(date))
    }

    @Test
    fun `clearing notes keeps the context when other fields remain`() {
        recordStress.recordStressLevel(date, 4)
        recordNotes.recordDailyContextNotes(date, "some notes")

        val view = recordNotes.recordDailyContextNotes(date, null)

        assertEquals(4, view!!.stressLevel)
        assertNull(view.notes)
        assertEquals(4, repository.findByDate(date)!!.stressLevel)
        assertNull(repository.findByDate(date)!!.notes)
    }

    @Test
    fun `notes longer than 2000 characters map to a validation exception`() {
        val ex = assertThrows(ValidationException::class.java) {
            recordNotes.recordDailyContextNotes(date, "a".repeat(2001))
        }

        assertEquals("notes", ex.field)
    }

    @Test
    fun `delete is idempotent`() {
        recordStress.recordStressLevel(date, 3)

        delete.deleteDailyContext(date)
        delete.deleteDailyContext(date)

        assertNull(repository.findByDate(date))
    }

    @Test
    fun `get returns null for an unrecorded day`() {
        assertNull(get.getDailyContext(date))
    }

    @Test
    fun `list returns contexts ordered by date`() {
        recordStress.recordStressLevel(date.plusDays(2), 3)
        recordStress.recordStressLevel(date, 1)
        recordStress.recordStressLevel(date.plusDays(1), 2)

        val views = list.listDailyContexts(date, date.plusDays(2))

        assertEquals(
            listOf("2026-06-08", "2026-06-09", "2026-06-10"),
            views.map { it.date },
        )
    }
}
