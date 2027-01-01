package com.domus.chores.application

import com.domus.chores.FakeHouseholdMembers
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.CompletionOutcome
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.domus.chores.core.HistoryRepository
import com.domus.chores.core.Schedule
import com.domus.chores.core.UnknownHouseholdMemberException
import com.domus.chores.createChore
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
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

class CompleteChoreUseCaseTest {
    private val repository = mock<ChoreRepository>()
    private val historyRepository = mock<HistoryRepository>()
    private val fixedDate = LocalDate.of(2026, 6, 9)
    private val clock = Clock.fixed(fixedDate.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC)
    private val useCase =
        CompleteChoreUseCase(
            repository,
            FakeHouseholdMembers(),
            ChoreMutationService(repository, historyRepository, clock),
            clock,
        )

    @Test
    fun `completeChore deletes one-time chore`() {
        val chore = createChore(name = "Clean kitchen", schedule = Schedule.OneTime)
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.delete(chore.id)).doReturn(true)

        val outcome = useCase.completeChore(chore.id)

        assertEquals(CompletionOutcome.Finished, outcome)
        verify(repository).delete(chore.id)
        verify(repository, never()).update(any())
        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.COMPLETED &&
                    event.outcome == HistoryOutcome.FINISHED &&
                    event.snapshot == chore
            },
        )
    }

    @Test
    fun `completeChore reschedules every-N-days chore`() {
        val chore = createChore(name = "Water plants", schedule = Schedule.EveryNDays(3))
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)

        val outcome = useCase.completeChore(chore.id)

        val continued = outcome as CompletionOutcome.Continued
        assertEquals(chore.id, continued.chore.id)
        assertEquals(fixedDate.plusDays(3), continued.chore.dueDate)
        verify(repository, never()).delete(any())
        verify(repository).update(continued.chore)
        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.COMPLETED &&
                    event.outcome == HistoryOutcome.CONTINUED &&
                    event.snapshot == continued.chore
            },
        )
    }

    @Test
    fun `completeChore persists the rotated assignee when autoRotate is enabled`() {
        val chore =
            createChore(
                name = "Water plants",
                schedule = Schedule.EveryNDays(3),
                assigneeId = "david",
                autoRotate = true,
            )
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)

        val outcome = useCase.completeChore(chore.id) as CompletionOutcome.Continued

        assertEquals("partner", outcome.chore.assigneeId)
        verify(repository).update(outcome.chore)
    }

    @Test
    fun `completeChore rolls back when history cannot be recorded`() {
        val chore = createChore(name = "Water plants", schedule = Schedule.EveryNDays(3))
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)
        whenever(historyRepository.append(any())).doThrow(RuntimeException("history unavailable"))

        assertThrows(RuntimeException::class.java) {
            useCase.completeChore(chore.id)
        }

        verify(repository).update(chore)
    }

    @Test
    fun `completeChore records no event when chore not found`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).doReturn(null)

        assertThrows(ChoreNotFoundException::class.java) {
            useCase.completeChore(id)
        }
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `completeChore records the actor on the COMPLETED event`() {
        val chore = createChore(name = "Clean kitchen", schedule = Schedule.OneTime)
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.delete(chore.id)).doReturn(true)

        useCase.completeChore(chore.id, actorId = "partner")

        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.COMPLETED &&
                    event.outcome == HistoryOutcome.FINISHED &&
                    event.actorId == "partner"
            },
        )
    }

    @Test
    fun `completeChore records the actor on a continued completion`() {
        val chore =
            createChore(
                name = "Water plants",
                schedule = Schedule.EveryNDays(3),
                assigneeId = "david",
                autoRotate = true,
            )
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)

        useCase.completeChore(chore.id, actorId = "partner")

        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.COMPLETED &&
                    event.outcome == HistoryOutcome.CONTINUED &&
                    event.actorId == "partner"
            },
        )
    }

    @Test
    fun `completeChore rejects an unknown actor and records nothing`() {
        val chore = createChore(name = "Clean kitchen", schedule = Schedule.OneTime)
        whenever(repository.findById(chore.id)).doReturn(chore)

        assertThrows(UnknownHouseholdMemberException::class.java) {
            useCase.completeChore(chore.id, actorId = "ghost")
        }

        verify(repository, never()).delete(any())
        verify(historyRepository, never()).append(any())
    }
}
