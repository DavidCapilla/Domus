package com.domus.chores.application

import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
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
        if (!choreRepository.save(chore)) throw ChoreAlreadyExistsException(chore.name.value, chore)
        persist(HistoryEventType.CREATED, chore) { choreRepository.delete(chore.id) }
    }

    fun update(
        previous: Chore,
        updated: Chore,
    ): Chore {
        if (!choreRepository.update(updated)) throw ChoreNotFoundException(previous.id, previous)
        persist(HistoryEventType.UPDATED, updated) { choreRepository.update(previous) }
        return updated
    }

    fun delete(chore: Chore) {
        if (!choreRepository.delete(chore.id)) throw ChoreNotFoundException(chore.id, chore)
        persist(HistoryEventType.DELETED, chore) { choreRepository.save(chore) }
    }

    fun completeFinished(previous: Chore) {
        if (!choreRepository.delete(previous.id)) throw ChoreNotFoundException(previous.id, previous)
        persist(HistoryEventType.COMPLETED, previous, HistoryOutcome.FINISHED) {
            choreRepository.save(previous)
        }
    }

    fun completeContinued(
        previous: Chore,
        next: Chore,
    ) {
        if (!choreRepository.update(next)) throw ChoreNotFoundException(previous.id, previous)
        persist(HistoryEventType.COMPLETED, next, HistoryOutcome.CONTINUED) {
            choreRepository.update(previous)
        }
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
                ),
            )
        } catch (e: Exception) {
            runCatching(compensate)
            log.error("Chore mutation committed but history failed; rolled back [choreId={}, type={}]", snapshot.id, type, e)
            throw e
        }
    }
}
