package com.domus.chores.application

import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.CompletionOutcome
import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.domus.chores.core.HistoryRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
class ChoreMutationService(
    private val choreRepository: ChoreRepository,
    private val historyRepository: HistoryRepository,
    private val clock: Clock,
) {

    companion object {
        private val log = LoggerFactory.getLogger(ChoreMutationService::class.java)
    }

    fun create(chore: Chore) {
        if (!choreRepository.save(chore)) throw ChoreAlreadyExistsException(chore.name.value)
        persist(HistoryEventType.CREATED, chore) { choreRepository.delete(chore.id) }
    }

    fun update(previous: Chore, updated: Chore): Chore {
        if (!choreRepository.update(updated)) throw ChoreNotFoundException(previous.id)
        persist(HistoryEventType.UPDATED, updated) { choreRepository.update(previous) }
        return updated
    }

    fun delete(chore: Chore) {
        if (!choreRepository.delete(chore.id)) throw ChoreNotFoundException(chore.id)
        persist(HistoryEventType.DELETED, chore) { choreRepository.save(chore) }
    }

    fun complete(previous: Chore, outcome: CompletionOutcome): CompletionOutcome {
        when (outcome) {
            is CompletionOutcome.Finished -> {
                if (!choreRepository.delete(previous.id)) throw ChoreNotFoundException(previous.id)
                persist(HistoryEventType.COMPLETED, previous, HistoryOutcome.FINISHED) {
                    choreRepository.save(previous)
                }
            }
            is CompletionOutcome.Continued -> {
                if (!choreRepository.update(outcome.chore)) throw ChoreNotFoundException(previous.id)
                persist(HistoryEventType.COMPLETED, outcome.chore, HistoryOutcome.CONTINUED) {
                    choreRepository.update(previous)
                }
            }
        }
        return outcome
    }

    private fun persist(
        type: HistoryEventType,
        snapshot: Chore,
        outcome: HistoryOutcome? = null,
        compensate: () -> Unit,
    ) {
        try {
            historyRepository.append(
                HistoryEvent(
                    eventId = UUID.randomUUID(),
                    type = type,
                    occurredAt = Instant.now(clock),
                    snapshot = snapshot,
                    outcome = outcome,
                )
            )
        } catch (e: Exception) {
            runCatching(compensate)
            log.error("Chore mutation committed but history failed; rolled back [choreId={}, type={}]", snapshot.id, type, e)
            throw e
        }
    }
}
