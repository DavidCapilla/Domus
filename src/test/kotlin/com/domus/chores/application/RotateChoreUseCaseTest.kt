package com.domus.chores.application

import com.domus.chores.FakeHouseholdMembers
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryRepository
import com.domus.chores.core.UnknownHouseholdMemberException
import com.domus.chores.createChore
import com.domus.chores.david
import org.junit.jupiter.api.Assertions.assertEquals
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

class RotateChoreUseCaseTest {
    private val repository = mock<ChoreRepository>()
    private val historyRepository = mock<HistoryRepository>()
    private val clock = Clock.fixed(Instant.parse("2026-06-09T10:00:00Z"), ZoneOffset.UTC)
    private val useCase =
        RotateChoreUseCase(
            repository,
            FakeHouseholdMembers(),
            ChoreMutationService(repository, historyRepository, clock),
        )

    @Test
    fun `rotates an assigned chore to the next member`() {
        val chore = createChore(name = "Clean kitchen", assigneeId = "david")
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)

        val rotated = useCase.rotate(chore.id)

        assertEquals("partner", rotated.assigneeId)
        verify(repository).update(rotated)
        verify(historyRepository).append(argThat { event -> event.type == HistoryEventType.UPDATED && event.snapshot == rotated })
    }

    @Test
    fun `rotates an unassigned chore to the first member`() {
        val chore = createChore(name = "Clean kitchen")
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)

        val rotated = useCase.rotate(chore.id)

        assertEquals("david", rotated.assigneeId)
    }

    @Test
    fun `records nothing when the assignee does not change`() {
        val singleMemberUseCase =
            RotateChoreUseCase(
                repository,
                FakeHouseholdMembers(listOf(david)),
                ChoreMutationService(repository, historyRepository, clock),
            )
        val chore = createChore(name = "Clean kitchen", assigneeId = "david")
        whenever(repository.findById(chore.id)).doReturn(chore)

        val rotated = singleMemberUseCase.rotate(chore.id)

        assertEquals("david", rotated.assigneeId)
        verify(repository, never()).update(any())
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `rolls back when history cannot be recorded`() {
        val chore = createChore(name = "Clean kitchen", assigneeId = "david")
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)
        whenever(historyRepository.append(any())).doThrow(RuntimeException("history unavailable"))

        assertThrows(RuntimeException::class.java) {
            useCase.rotate(chore.id)
        }

        verify(repository).update(chore)
    }

    @Test
    fun `throws when the chore does not exist`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).doReturn(null)

        assertThrows(ChoreNotFoundException::class.java) {
            useCase.rotate(id)
        }
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `rotate records the actor on the UPDATED event`() {
        val chore = createChore(name = "Clean kitchen", assigneeId = "david")
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)

        useCase.rotate(chore.id, actorId = "partner")

        verify(historyRepository).append(
            argThat { event -> event.type == HistoryEventType.UPDATED && event.actorId == "partner" },
        )
    }

    @Test
    fun `rotate rejects an unknown actor and records nothing`() {
        val chore = createChore(name = "Clean kitchen", assigneeId = "david")
        whenever(repository.findById(chore.id)).doReturn(chore)

        assertThrows(UnknownHouseholdMemberException::class.java) {
            useCase.rotate(chore.id, actorId = "ghost")
        }

        verify(repository, never()).update(any())
        verify(historyRepository, never()).append(any())
    }
}
