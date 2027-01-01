package com.domus.chores.application

import com.domus.chores.FakeHouseholdMembers
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryRepository
import com.domus.chores.core.UnknownHouseholdMemberException
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertThrows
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
import java.time.ZoneOffset
import java.util.UUID

class DeleteChoreUseCaseTest {
    private val repository = mock<ChoreRepository>()
    private val historyRepository = mock<HistoryRepository>()
    private val clock = Clock.fixed(Instant.parse("2026-06-09T10:00:00Z"), ZoneOffset.UTC)
    private val useCase =
        DeleteChoreUseCase(repository, FakeHouseholdMembers(), ChoreMutationService(repository, historyRepository, clock))

    @Test
    fun `deleteChore deletes existing chore and records DELETED`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.delete(chore.id)).doReturn(true)

        useCase.deleteChore(chore.id)

        verify(repository).delete(chore.id)
        verify(historyRepository).append(argThat { event -> event.type == HistoryEventType.DELETED && event.snapshot == chore })
    }

    @Test
    fun `deleteChore records the actor on the DELETED event`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.delete(chore.id)).doReturn(true)

        useCase.deleteChore(chore.id, "david")

        verify(historyRepository).append(argThat { event -> event.type == HistoryEventType.DELETED && event.actorId == "david" })
    }

    @Test
    fun `deleteChore rejects an unknown actor and records nothing`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.findById(chore.id)).doReturn(chore)

        assertThrows(UnknownHouseholdMemberException::class.java) { useCase.deleteChore(chore.id, "ghost") }
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `deleteChore throws when chore not found and records nothing`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).doReturn(null)

        assertThrows(ChoreNotFoundException::class.java) { useCase.deleteChore(id) }
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `deleteChore rolls back when history cannot be recorded`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.delete(chore.id)).doReturn(true)
        whenever(historyRepository.append(any())).doThrow(RuntimeException("history unavailable"))

        assertThrows(RuntimeException::class.java) { useCase.deleteChore(chore.id) }

        verify(repository).save(chore)
    }
}
