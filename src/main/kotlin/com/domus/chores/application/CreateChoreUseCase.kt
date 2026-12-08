package com.domus.chores.application

import com.domus.chores.core.Area
import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HouseholdMembers
import com.domus.chores.core.Schedule
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.UUID

@Service
class CreateChoreUseCase(
    val choreRepository: ChoreRepository,
    private val householdMembers: HouseholdMembers,
    private val historyRecorder: HistoryRecorder,
) {

    companion object {
        private val log = LoggerFactory.getLogger(CreateChoreUseCase::class.java)
    }

    fun addChore(
        name: String,
        dueDate: LocalDate,
        schedule: Schedule,
        area: Area,
        assigneeId: String? = null,
        autoRotate: Boolean = false,
    ) {
        val resolvedAssigneeId = householdMembers.requireKnownAssignee(assigneeId)
        if (choreRepository.findByName(ChoreName.of(name)) != null) {
            log.warn("Chore not created: name already exists [name={}]", name)
            throw ChoreAlreadyExistsException(name)
        }
        val chore = Chore(
            id = UUID.randomUUID(),
            name = ChoreName.of(name),
            dueDate = dueDate,
            schedule = schedule,
            area = area,
            assigneeId = resolvedAssigneeId,
            autoRotate = autoRotate,
        )
        if (!choreRepository.save(chore)) {
            log.warn(
                "Chore not created, try again [id={}, name={}, dueDate={}, schedule={}, area={}, assigneeId={}, autoRotate={}]",
                chore.id,
                chore.name.value,
                chore.dueDate,
                chore.schedule,
                chore.area,
                chore.assigneeId,
                chore.autoRotate,
            )
            throw ChoreAlreadyExistsException(name)
        }
        try {
            historyRecorder.record(HistoryEventType.CREATED, chore)
        } catch (e: Exception) {
            runCatching { choreRepository.delete(chore.id) }
            log.error("Chore created but history failed; rolled back [id={}]", chore.id, e)
            throw e
        }
        log.info(
            "Chore created [id={}, name={}, dueDate={}, schedule={}, area={}, assigneeId={}, autoRotate={}]",
            chore.id,
            chore.name.value,
            chore.dueDate,
            chore.schedule,
            chore.area,
            chore.assigneeId,
            chore.autoRotate,
        )
    }
}