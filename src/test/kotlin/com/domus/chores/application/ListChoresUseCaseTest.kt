package com.domus.chores.application

import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreRepository
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.LocalDate

class ListChoresUseCaseTest {
    private val repository =
        mock<ChoreRepository> {
            on { findAll() } doReturn
                listOf(
                    createChore(name = "Clean kitchen"),
                    createChore(name = "Do laundry"),
                )
        }
    private val useCase = ListChoresUseCase(repository)

    @Test
    fun `getChores returns chores from repository`() {
        val result = useCase.getChores()
        assertEquals(2, result.size)
        assertTrue(result.any { it.name == ChoreName.of("Clean kitchen") })
        assertTrue(result.any { it.name == ChoreName.of("Do laundry") })
    }

    @Test
    fun `getChores returns empty list when repository is empty`() {
        whenever(repository.findAll()) doReturn emptyList()
        val result = useCase.getChores()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getChores orders chores by due date`() {
        val later = createChore(name = "Later", dueDate = LocalDate.of(2026, 6, 20))
        val earlier = createChore(name = "Earlier", dueDate = LocalDate.of(2026, 6, 10))
        val repository = mock<ChoreRepository> { on { findAll() } doReturn listOf(later, earlier) }

        val result = ListChoresUseCase(repository).getChores()

        assertEquals(listOf("Earlier", "Later"), result.map { it.name.value })
    }
}
