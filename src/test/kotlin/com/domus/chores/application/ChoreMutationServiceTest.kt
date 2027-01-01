package com.domus.chores.application

import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.domus.chores.core.HistoryRepository
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class ChoreMutationServiceTest {
    private val repository = mock<ChoreRepository>()
    private val historyRepository = mock<HistoryRepository>()
    private val clock = Clock.fixed(Instant.parse("2026-06-09T10:00:00Z"), ZoneOffset.UTC)
    private val service = ChoreMutationService(repository, historyRepository, clock)

    @Test
    fun `create saves the chore and records CREATED`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.save(chore)).doReturn(true)

        service.create(chore, null)

        verify(repository).save(chore)
        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.CREATED &&
                    event.snapshot == chore &&
                    event.occurredAt == Instant.parse("2026-06-09T10:00:00Z")
            },
        )
    }

    @Test
    fun `records the actor on the event`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.save(chore)).doReturn(true)

        service.create(chore, "david")

        verify(historyRepository).append(argThat { event -> event.actorId == "david" })
    }

    @Test
    fun `create records nothing when the chore cannot be saved`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.save(any())).doReturn(false)

        val exception = assertThrows(ChoreAlreadyExistsException::class.java) { service.create(chore, null) }

        assertEquals(chore, exception.chore)
        assertTrue(exception.message!!.contains("dueDate"))
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `update saves the change and records UPDATED`() {
        val previous = createChore(name = "Clean kitchen")
        val updated = previous.copy(dueDate = LocalDate.parse("2026-06-20"))
        whenever(repository.update(updated)).doReturn(true)

        assertEquals(updated, service.update(previous, updated, null))

        verify(repository).update(updated)
        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.UPDATED && event.snapshot == updated
            },
        )
    }

    @Test
    fun `update rolls back when history cannot be recorded`() {
        val previous = createChore(name = "Clean kitchen")
        val updated = previous.copy(dueDate = LocalDate.parse("2026-06-20"))
        whenever(repository.update(any())).doReturn(true)
        whenever(historyRepository.append(any())).doThrow(RuntimeException("history unavailable"))

        assertThrows(RuntimeException::class.java) { service.update(previous, updated, null) }

        verify(repository).update(previous)
    }

    @Test
    fun `update records nothing when the chore cannot be updated`() {
        val previous = createChore(name = "Clean kitchen")
        val updated = previous.copy(dueDate = LocalDate.parse("2026-06-20"))
        whenever(repository.update(any())).doReturn(false)

        val exception = assertThrows(ChoreNotFoundException::class.java) { service.update(previous, updated, null) }

        assertEquals(previous, exception.chore)
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `delete removes the chore and records DELETED`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.delete(chore.id)).doReturn(true)

        service.delete(chore, null)

        verify(repository).delete(chore.id)
        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.DELETED && event.snapshot == chore
            },
        )
    }

    @Test
    fun `delete rolls back when history cannot be recorded`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.delete(chore.id)).doReturn(true)
        whenever(historyRepository.append(any())).doThrow(RuntimeException("history unavailable"))

        assertThrows(RuntimeException::class.java) { service.delete(chore, null) }

        verify(repository).save(chore)
    }

    @Test
    fun `complete finished removes the chore and records FINISHED`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.delete(chore.id)).doReturn(true)

        service.completeFinished(chore, null)

        verify(repository).delete(chore.id)
        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.COMPLETED &&
                    event.outcome == HistoryOutcome.FINISHED &&
                    event.snapshot == chore
            },
        )
    }

    @Test
    fun `complete continued saves the next occurrence and records CONTINUED`() {
        val previous = createChore(name = "Water plants")
        val next = previous.copy(dueDate = LocalDate.parse("2026-06-12"))
        whenever(repository.update(next)).doReturn(true)

        service.completeContinued(previous, next, null)

        verify(repository).update(next)
        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.COMPLETED &&
                    event.outcome == HistoryOutcome.CONTINUED &&
                    event.snapshot == next
            },
        )
    }

    @Test
    fun `complete continued rolls back when history cannot be recorded`() {
        val previous = createChore(name = "Water plants")
        val next = previous.copy(dueDate = LocalDate.parse("2026-06-12"))
        whenever(repository.update(any())).doReturn(true)
        whenever(historyRepository.append(any())).doThrow(RuntimeException("history unavailable"))

        assertThrows(RuntimeException::class.java) {
            service.completeContinued(previous, next, null)
        }

        verify(repository).update(previous)
    }

    @Test
    fun `delete records nothing when the chore cannot be removed`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.delete(chore.id)).doReturn(false)

        val exception = assertThrows(ChoreNotFoundException::class.java) { service.delete(chore, null) }

        assertEquals(chore, exception.chore)
        verify(historyRepository, never()).append(any())
    }
}
