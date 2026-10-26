package com.domus.stool.application

import com.domus.stool.application.exception.ValidationException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RecordDailyContextNotesUseCaseTest {

    private val repository = InMemoryDailyContextRepository()
    private val useCase = RecordDailyContextNotesUseCase(repository, MutableClock())

    @Test
    fun `notes can create a context and are trimmed`() {
        val dto = useCase.recordDailyContextNotes(DEFAULT_DATE, "  ate late  ")

        assertEquals("ate late", dto!!.notes)
        assertEquals("ate late", repository.findByDate(DEFAULT_DATE)!!.notes)
    }

    @Test
    fun `blank notes with no existing context do not persist anything`() {
        val dto = useCase.recordDailyContextNotes(DEFAULT_DATE, "   ")

        assertNull(dto)
        assertTrue(repository.all().isEmpty())
    }

    @Test
    fun `clearing notes deletes a context that only had notes`() {
        repository.save(dailyContext(stressLevel = null, notes = "only notes"))

        val dto = useCase.recordDailyContextNotes(DEFAULT_DATE, null)

        assertNull(dto)
        assertNull(repository.findByDate(DEFAULT_DATE))
    }

    @Test
    fun `clearing notes keeps the context when other fields remain`() {
        repository.save(dailyContext(stressLevel = 4, notes = "some notes"))

        val dto = useCase.recordDailyContextNotes(DEFAULT_DATE, null)

        assertEquals(4, dto!!.stressLevel)
        assertNull(dto.notes)
        assertEquals(4, repository.findByDate(DEFAULT_DATE)!!.stressLevel)
        assertNull(repository.findByDate(DEFAULT_DATE)!!.notes)
    }

    @Test
    fun `notes longer than 2000 characters map to a validation exception`() {
        val ex = assertThrows(ValidationException::class.java) {
            useCase.recordDailyContextNotes(DEFAULT_DATE, "a".repeat(2001))
        }

        assertEquals("notes", ex.field)
    }
}
