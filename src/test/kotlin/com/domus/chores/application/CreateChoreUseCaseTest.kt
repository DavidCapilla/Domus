package com.domus.chores.application

import com.domus.chores.FakeHouseholdMembers
import com.domus.chores.core.Area
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryRepository
import com.domus.chores.core.Schedule
import com.domus.chores.core.UnknownAssigneeException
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
import java.time.LocalDate
import java.time.ZoneOffset

class CreateChoreUseCaseTest {
    private val repository = mock<ChoreRepository>()
    private val historyRepository = mock<HistoryRepository>()
    private val clock = Clock.fixed(Instant.parse("2026-06-09T10:00:00Z"), ZoneOffset.UTC)
    private val useCase =
        CreateChoreUseCase(
            repository,
            FakeHouseholdMembers(),
            ChoreMutationService(repository, historyRepository, clock),
        )
    private val dueDate = LocalDate.now().plusDays(3)

    @Test
    fun `addChore saves chore with generated id and proper fields`() {
        whenever(repository.findByName(ChoreName.of("Take out trash"))).doReturn(null)
        whenever(repository.save(any())).doReturn(true)
        useCase.addChore("Take out trash", dueDate, Schedule.OneTime, Area.NONE)
        verify(repository).save(
            argThat { chore ->
                (
                    chore.name == ChoreName.of("Take out trash") &&
                        chore.dueDate.isEqual(dueDate) &&
                        chore.schedule == Schedule.OneTime &&
                        chore.area == Area.NONE
                )
            },
        )
    }

    @Test
    fun `addChore records a CREATED event with the saved snapshot`() {
        whenever(repository.findByName(ChoreName.of("Take out trash"))).doReturn(null)
        whenever(repository.save(any())).doReturn(true)

        useCase.addChore("Take out trash", dueDate, Schedule.OneTime, Area.NONE)

        verify(historyRepository).append(
            argThat { event ->
                event.type == HistoryEventType.CREATED &&
                    event.snapshot.name == ChoreName.of("Take out trash") &&
                    event.occurredAt == Instant.parse("2026-06-09T10:00:00Z")
            },
        )
    }

    @Test
    fun `addChore saves chore with area when provided`() {
        whenever(repository.findByName(ChoreName.of("Clean kitchen"))).doReturn(null)
        whenever(repository.save(any())).doReturn(true)
        useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.KITCHEN)
        verify(repository).save(
            argThat { chore ->
                chore.name == ChoreName.of("Clean kitchen") &&
                    chore.area == Area.KITCHEN
            },
        )
    }

    @Test
    fun `addChore saves assignee when it is known`() {
        whenever(repository.findByName(ChoreName.of("Clean kitchen"))).doReturn(null)
        whenever(repository.save(any())).doReturn(true)

        useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.NONE, "david")

        verify(repository).save(argThat { chore -> chore.assigneeId == "david" })
    }

    @Test
    fun `addChore throws when assignee is unknown`() {
        assertThrows(UnknownAssigneeException::class.java) {
            useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.NONE, "unknown")
        }
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `addChore throws when chore with same name already exists`() {
        whenever(repository.findByName(ChoreName.of("Clean kitchen"))).doReturn(createChore(name = "Clean kitchen"))
        assertThrows(ChoreAlreadyExistsException::class.java) {
            useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.NONE)
        }
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `addChore throws when chore already exists`() {
        whenever(repository.findByName(ChoreName.of("Take out trash"))).doReturn(null)
        whenever(repository.save(any())).doReturn(false)
        assertThrows(ChoreAlreadyExistsException::class.java) {
            useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.NONE)
        }
        verify(historyRepository, never()).append(any())
    }

    @Test
    fun `addChore rolls back the chore when history cannot be recorded`() {
        whenever(repository.findByName(ChoreName.of("Clean kitchen"))).doReturn(null)
        whenever(repository.save(any())).doReturn(true)
        whenever(historyRepository.append(any())).doThrow(RuntimeException("history unavailable"))

        assertThrows(RuntimeException::class.java) {
            useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.NONE)
        }

        verify(repository).delete(any())
    }

    @Test
    fun `addChore records the actor on the CREATED event`() {
        whenever(repository.findByName(ChoreName.of("Clean kitchen"))).doReturn(null)
        whenever(repository.save(any())).doReturn(true)

        useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.NONE, actorId = "david")

        verify(historyRepository).append(
            argThat { event -> event.type == HistoryEventType.CREATED && event.actorId == "david" },
        )
    }

    @Test
    fun `addChore normalizes a blank actor to none`() {
        whenever(repository.findByName(ChoreName.of("Clean kitchen"))).doReturn(null)
        whenever(repository.save(any())).doReturn(true)

        useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.NONE, actorId = "  ")

        verify(historyRepository).append(
            argThat { event -> event.type == HistoryEventType.CREATED && event.actorId == null },
        )
    }

    @Test
    fun `addChore rejects an unknown actor and records nothing`() {
        assertThrows(UnknownHouseholdMemberException::class.java) {
            useCase.addChore("Clean kitchen", dueDate, Schedule.OneTime, Area.NONE, actorId = "ghost")
        }

        verify(repository, never()).save(any())
        verify(historyRepository, never()).append(any())
    }
}
