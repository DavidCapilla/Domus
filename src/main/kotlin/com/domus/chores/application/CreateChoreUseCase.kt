package com.domus.chores.application

import com.domus.chores.core.Area
import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HouseholdMembers
import com.domus.chores.core.Schedule
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.UUID

@Service
class CreateChoreUseCase(
    private val choreRepository: ChoreRepository,
    private val householdMembers: HouseholdMembers,
    private val choreMutationService: ChoreMutationService,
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
        actorId: String? = null,
    ) {
        val resolvedActorId = householdMembers.requireKnownActor(actorId)
        val resolvedAssigneeId = householdMembers.requireKnownAssignee(assigneeId)
        val existing = choreRepository.findByName(ChoreName.of(name))
        if (existing != null) {
            log.warn("Chore not created: name already exists [name={}]", name)
            throw ChoreAlreadyExistsException(name, existing)
        }
        val chore =
            Chore(
                id = UUID.randomUUID(),
                name = ChoreName.of(name),
                dueDate = dueDate,
                schedule = schedule,
                area = area,
                assigneeId = resolvedAssigneeId,
                autoRotate = autoRotate,
            )
        choreMutationService.create(chore, resolvedActorId)
        log.info(
            "Chore created [id={}, name={}, dueDate={}, schedule={}, area={}, assigneeId={}, autoRotate={}, actorId={}]",
            chore.id,
            chore.name.value,
            chore.dueDate,
            chore.schedule,
            chore.area,
            chore.assigneeId,
            chore.autoRotate,
            resolvedActorId,
        )
    }
}
