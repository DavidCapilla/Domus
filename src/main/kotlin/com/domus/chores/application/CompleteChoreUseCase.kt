package com.domus.chores.application

import com.domus.chores.core.ChoreCompletion
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.CompletionOutcome
import com.domus.chores.core.HouseholdMembers
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.UUID

@Service
class CompleteChoreUseCase(
    val choreRepository: ChoreRepository,
    private val householdMembers: HouseholdMembers,
) {

    companion object {
        private val log = LoggerFactory.getLogger(CompleteChoreUseCase::class.java)
    }

    fun completeChore(id: UUID): CompletionOutcome {
        val chore = choreRepository.findById(id)
        if (chore == null) {
            log.warn("Chore not found for completion [id={}]", id)
            throw ChoreNotFoundException(id)
        }
        val outcome = ChoreCompletion.complete(chore, LocalDate.now(), householdMembers.all())
        return when (outcome) {
            is CompletionOutcome.Finished -> {
                choreRepository.delete(id)
                log.info("Chore completed and removed [id={}]", id)
                outcome
            }
            is CompletionOutcome.Continued -> {
                choreRepository.update(outcome.chore)
                log.info(
                    "Chore completed and rescheduled [id={}, nextDueDate={}, assigneeId={}]",
                    id,
                    outcome.chore.dueDate,
                    outcome.chore.assigneeId,
                )
                outcome
            }
        }
    }
}
