package com.domus.chores.application

import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HouseholdMembers
import com.domus.chores.core.nextAssignee
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class RotateChoreUseCase(
    private val choreRepository: ChoreRepository,
    private val householdMembers: HouseholdMembers,
    private val historyRecorder: HistoryRecorder,
) {

    companion object {
        private val log = LoggerFactory.getLogger(RotateChoreUseCase::class.java)
    }

    fun rotate(id: UUID): Chore {
        val chore = choreRepository.findById(id)
        if (chore == null) {
            log.warn("Chore not found for rotation [id={}]", id)
            throw ChoreNotFoundException(id)
        }
        val next = nextAssignee(chore.assigneeId, householdMembers.all())
        val updated = chore.copy(assigneeId = next?.id)
        if (updated.assigneeId == chore.assigneeId) return chore
        if (!choreRepository.update(updated)) {
            log.warn("Chore not rotated: gone before write [id={}]", id)
            throw ChoreNotFoundException(id)
        }
        try {
            historyRecorder.record(HistoryEventType.UPDATED, updated)
        } catch (e: Exception) {
            runCatching { choreRepository.update(chore) }
            log.error("Chore rotated but history failed; rolled back [id={}]", id, e)
            throw e
        }
        log.info("Chore assignee rotated [id={}, from={}, to={}]", id, chore.assigneeId, updated.assigneeId)
        return updated
    }
}
