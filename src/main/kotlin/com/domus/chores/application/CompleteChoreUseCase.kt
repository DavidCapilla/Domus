package com.domus.chores.application

import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.CompletionOutcome
import com.domus.chores.core.HouseholdMembers
import com.domus.chores.core.nextAssignee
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
        val outcome = chore.complete(LocalDate.now())
        return when (outcome) {
            is CompletionOutcome.Finished -> {
                choreRepository.delete(id)
                log.info("Chore completed and removed [id={}]", id)
                outcome
            }
            is CompletionOutcome.Continued -> {
                val nextChore = if (chore.autoRotate) {
                    val next = nextAssignee(chore.assigneeId, householdMembers.all())
                    outcome.chore.copy(assigneeId = next?.id)
                } else {
                    outcome.chore
                }
                choreRepository.update(nextChore)
                log.info(
                    "Chore completed and rescheduled [id={}, nextDueDate={}, assigneeId={}]",
                    id,
                    nextChore.dueDate,
                    nextChore.assigneeId,
                )
                CompletionOutcome.Continued(nextChore)
            }
        }
    }
}
