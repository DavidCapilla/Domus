package com.domus.chores.core

import com.domus.chores.createChore
import com.domus.chores.testHouseholdMembers
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate

class ChoreCompletionTest {
    private val on = LocalDate.of(2026, 6, 8)

    @Test
    fun `one-time chore returns Finished`() {
        val chore = createChore(name = "Clean kitchen", schedule = Schedule.OneTime)

        val outcome = ChoreCompletion.complete(chore, on, testHouseholdMembers)

        assertEquals(CompletionOutcome.Finished, outcome)
    }

    @Test
    fun `recurring chore with autoRotate rotates to the next member`() {
        val chore =
            createChore(
                name = "Water plants",
                schedule = Schedule.EveryNDays(3),
                assigneeId = "david",
                autoRotate = true,
            )

        val outcome = ChoreCompletion.complete(chore, on, testHouseholdMembers)

        val continued = outcome as CompletionOutcome.Continued
        assertEquals(LocalDate.of(2026, 6, 11), continued.chore.dueDate)
        assertEquals("partner", continued.chore.assigneeId)
    }

    @Test
    fun `recurring chore without autoRotate keeps the current assignee`() {
        val chore =
            createChore(
                name = "Water plants",
                schedule = Schedule.EveryNDays(3),
                assigneeId = "david",
            )

        val outcome = ChoreCompletion.complete(chore, on, testHouseholdMembers)

        val continued = outcome as CompletionOutcome.Continued
        assertEquals(LocalDate.of(2026, 6, 11), continued.chore.dueDate)
        assertEquals(chore.id, continued.chore.id)
        assertEquals(chore.name, continued.chore.name)
        assertEquals("david", continued.chore.assigneeId)
    }

    @Test
    fun `recurring chore with autoRotate assigns the first member when unassigned`() {
        val chore =
            createChore(
                name = "Water plants",
                schedule = Schedule.EveryNDays(3),
                autoRotate = true,
            )

        val outcome = ChoreCompletion.complete(chore, on, testHouseholdMembers)

        val continued = outcome as CompletionOutcome.Continued
        assertEquals("david", continued.chore.assigneeId)
    }

    @Test
    fun `recurring chore with autoRotate clears the assignee when there are no members`() {
        val chore =
            createChore(
                name = "Water plants",
                schedule = Schedule.EveryNDays(3),
                assigneeId = "david",
                autoRotate = true,
            )

        val outcome = ChoreCompletion.complete(chore, on, emptyList())

        val continued = outcome as CompletionOutcome.Continued
        assertEquals(null, continued.chore.assigneeId)
    }
}
