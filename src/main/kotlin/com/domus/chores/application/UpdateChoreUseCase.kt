package com.domus.chores.application

import com.domus.chores.core.Area
import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HouseholdMembers
import com.domus.chores.core.Schedule
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.UUID

@Service
class UpdateChoreUseCase(
    val choreRepository: ChoreRepository,
    private val householdMembers: HouseholdMembers,
    private val historyRecorder: HistoryRecorder,
) {

    companion object {
        private val log = LoggerFactory.getLogger(UpdateChoreUseCase::class.java)
    }

    fun updateChore(
        id: UUID,
        name: String,
        dueDate: LocalDate,
        schedule: Schedule,
        area: Area,
        assigneeId: String? = null,
        autoRotate: Boolean = false,
    ): Chore {
        val resolvedAssigneeId = householdMembers.requireKnownAssignee(assigneeId)
        val choreName = ChoreName.of(name)
        val existing = choreRepository.findById(id)
        if (existing == null) {
            log.warn("Chore not found for update [id={}]", id)
            throw ChoreNotFoundException(id)
        }

        if (existing.name != choreName && choreRepository.findByName(choreName) != null) {
            log.warn("Chore not updated: name already exists [id={}, name={}]", id, name)
            throw ChoreAlreadyExistsException(name)
        }

        val updated = Chore(existing.id, choreName, dueDate, schedule, area, resolvedAssigneeId, autoRotate)
        if (updated == existing) return existing
        if (!choreRepository.update(updated)) {
            log.warn("Chore not updated: gone before write [id={}]", id)
            throw ChoreNotFoundException(id)
        }
        try {
            historyRecorder.record(HistoryEventType.UPDATED, updated)
        } catch (e: Exception) {
            runCatching { choreRepository.update(existing) }
            log.error("Chore updated but history failed; rolled back [id={}]", id, e)
            throw e
        }
        log.info(
            "Chore updated [id={}, newName={}, dueDate={}, schedule={}, area={}, assigneeId={}, autoRotate={}]",
            id,
            name,
            dueDate,
            schedule,
            area,
            resolvedAssigneeId,
            autoRotate,
        )
        return updated
    }
}
