package com.domus.chores.application

import com.domus.chores.core.Area
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.Schedule
import com.domus.chores.core.UnknownAssigneeException
import com.domus.chores.FakeHouseholdMembers
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate
import java.util.UUID

class UpdateChoreUseCaseTest {

    private val repository = mock<ChoreRepository>()
    private val useCase = UpdateChoreUseCase(repository, FakeHouseholdMembers())

    @Test
    fun `updateChore updates existing chore with new fields`() {
        val existing = createChore(name = "Clean kitchen", dueDate = LocalDate.now().plusDays(1))
        whenever(repository.findById(existing.id)).doReturn(existing)
        whenever(repository.findByName(ChoreName.of("Clean kitchen (updated)"))).doReturn(null)
        whenever(repository.update(any())).doReturn(true)

        val updated = useCase.updateChore(
            id = existing.id,
            name = "Clean kitchen (updated)",
            dueDate = LocalDate.now().plusDays(5),
            schedule = Schedule.EveryNDays(3),
            area = Area.KITCHEN,
        )

        assertEquals(ChoreName.of("Clean kitchen (updated)"), updated.name)
        assertEquals(existing.id, updated.id)
        assertEquals(Area.KITCHEN, updated.area)
        verify(repository).update(updated)
    }

    @Test
    fun `updateChore changes assignee when it is known`() {
        val existing = createChore(name = "Clean kitchen", assigneeId = "david")
        whenever(repository.findById(existing.id)).doReturn(existing)
        whenever(repository.update(any())).doReturn(true)

        val updated = useCase.updateChore(
            id = existing.id,
            name = "Clean kitchen",
            dueDate = LocalDate.now().plusDays(2),
            schedule = Schedule.OneTime,
            area = Area.NONE,
            assigneeId = "partner",
        )

        assertEquals("partner", updated.assigneeId)
    }

    @Test
    fun `updateChore throws when assignee is unknown`() {
        val existing = createChore(name = "Clean kitchen")

        assertThrows(UnknownAssigneeException::class.java) {
            useCase.updateChore(
                id = existing.id,
                name = "Clean kitchen",
                dueDate = LocalDate.now(),
                schedule = Schedule.OneTime,
                area = Area.NONE,
                assigneeId = "unknown",
            )
        }
    }

    @Test
    fun `updateChore throws when id not found`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).doReturn(null)

        assertThrows(ChoreNotFoundException::class.java) {
            useCase.updateChore(
                id = id,
                name = "Anything",
                dueDate = LocalDate.now(),
                schedule = Schedule.OneTime,
                area = Area.NONE,
            )
        }
    }

    @Test
    fun `updateChore throws when new name conflicts with existing chore`() {
        val existing = createChore(name = "Clean kitchen")
        val conflicting = createChore(name = "Do laundry")
        whenever(repository.findById(existing.id)).doReturn(existing)
        whenever(repository.findByName(ChoreName.of("Do laundry"))).doReturn(conflicting)

        assertThrows(ChoreAlreadyExistsException::class.java) {
            useCase.updateChore(
                id = existing.id,
                name = "Do laundry",
                dueDate = LocalDate.now(),
                schedule = Schedule.OneTime,
                area = Area.EXTERIOR,
            )
        }
    }

    @Test
    fun `updateChore preserves same name without conflict`() {
        val existing = createChore(name = "Clean kitchen", dueDate = LocalDate.now().plusDays(1))
        whenever(repository.findById(existing.id)).doReturn(existing)
        whenever(repository.update(any())).doReturn(true)

        val updated = useCase.updateChore(
            id = existing.id,
            name = "Clean kitchen",
            dueDate = LocalDate.now().plusDays(10),
            schedule = Schedule.OneTime,
            area = Area.KITCHEN,
        )

        assertEquals(ChoreName.of("Clean kitchen"), updated.name)
        assertEquals(existing.id, updated.id)
    }
}
