package com.domus.chores.core

import java.time.LocalDate

object ChoreCompletion {

    fun complete(
        chore: Chore,
        on: LocalDate,
        householdMembers: List<HouseholdMember>,
    ): CompletionOutcome {
        val outcome = chore.complete(on)
        return when (outcome) {
            is CompletionOutcome.Finished -> outcome
            is CompletionOutcome.Continued -> {
                if (!chore.autoRotate) {
                    outcome
                } else {
                    val next = nextAssignee(chore.assigneeId, householdMembers)
                    CompletionOutcome.Continued(outcome.chore.copy(assigneeId = next?.id))
                }
            }
        }
    }
}
