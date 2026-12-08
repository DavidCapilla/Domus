package com.domus.chores.application

import com.domus.chores.core.ChoreCompletion
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.CompletionOutcome
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.domus.chores.core.HouseholdMembers
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

@Service
class CompleteChoreUseCase(
    val choreRepository: ChoreRepository,
    private val householdMembers: HouseholdMembers,
    private val historyRecorder: HistoryRecorder,
    private val clock: Clock,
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
        val outcome = ChoreCompletion.complete(chore, LocalDate.now(clock), householdMembers.all())
        return when (outcome) {
            is CompletionOutcome.Finished -> {
                if (!choreRepository.delete(id)) throw ChoreNotFoundException(id)
                try {
                    historyRecorder.record(HistoryEventType.COMPLETED, chore, HistoryOutcome.FINISHED)
                } catch (e: Exception) {
                    runCatching { choreRepository.save(chore) }
                    log.error("Chore completed but history failed; rolled back [id={}]", id, e)
                    throw e
                }
                log.info("Chore completed and removed [id={}]", id)
                outcome
            }
            is CompletionOutcome.Continued -> {
                if (!choreRepository.update(outcome.chore)) throw ChoreNotFoundException(id)
                try {
                    historyRecorder.record(HistoryEventType.COMPLETED, outcome.chore, HistoryOutcome.CONTINUED)
                } catch (e: Exception) {
                    runCatching { choreRepository.update(chore) }
                    log.error("Chore completed but history failed; rolled back [id={}]", id, e)
                    throw e
                }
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
