package com.domus.chores.application

import com.domus.chores.FakeHouseholdMembers
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.UUID

class RotateChoreUseCaseTest {

    private val repository = mock<ChoreRepository>()
    private val useCase = RotateChoreUseCase(repository, FakeHouseholdMembers())

    @Test
    fun `rotates an assigned chore to the next member`() {
        val chore = createChore(name = "Clean kitchen", assigneeId = "david")
        whenever(repository.findById(chore.id)).doReturn(chore)
        whenever(repository.update(any())).doReturn(true)

        val rotated = useCase.rotate(chore.id)

        assertEquals("partner", rotated.assigneeId)
        verify(repository).update(rotated)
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
    fun `throws when the chore does not exist`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).doReturn(null)

        assertThrows(ChoreNotFoundException::class.java) {
            useCase.rotate(id)
        }
    }
}
