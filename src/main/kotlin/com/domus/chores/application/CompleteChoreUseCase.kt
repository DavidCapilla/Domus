package com.domus.chores.application

import com.domus.chores.core.ChoreCompletion
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.CompletionOutcome
import com.domus.chores.core.HouseholdMembers
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

@Service
class CompleteChoreUseCase(
    private val choreRepository: ChoreRepository,
    private val householdMembers: HouseholdMembers,
    private val choreMutationService: ChoreMutationService,
    private val clock: Clock,
) {
    companion object {
        private val log = LoggerFactory.getLogger(CompleteChoreUseCase::class.java)
    }

    fun completeChore(
        id: UUID,
        actorId: String? = null,
    ): CompletionOutcome {
        val resolvedActorId = householdMembers.requireKnownActor(actorId)
        val chore = choreRepository.findById(id)
        if (chore == null) {
            log.warn("Chore not found for completion [id={}]", id)
            throw ChoreNotFoundException(id)
        }
        val outcome = ChoreCompletion.complete(chore, LocalDate.now(clock), householdMembers.all())
        when (outcome) {
            is CompletionOutcome.Finished -> {
                choreMutationService.completeFinished(chore, resolvedActorId)
                log.info("Chore completed and removed [id={}, actorId={}]", id, resolvedActorId)
            }

            is CompletionOutcome.Continued -> {
                choreMutationService.completeContinued(chore, outcome.chore, resolvedActorId)
                log.info(
                    "Chore completed and rescheduled [id={}, nextDueDate={}, assigneeId={}, actorId={}]",
                    id,
                    outcome.chore.dueDate,
                    outcome.chore.assigneeId,
                    resolvedActorId,
                )
            }
        }
        return outcome
    }
}
