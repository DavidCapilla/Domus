package com.domus.chores.application

import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HouseholdMembers
import com.domus.chores.core.nextAssignee
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class RotateChoreUseCase(
    private val choreRepository: ChoreRepository,
    private val householdMembers: HouseholdMembers,
    private val choreMutationService: ChoreMutationService,
) {
    companion object {
        private val log = LoggerFactory.getLogger(RotateChoreUseCase::class.java)
    }

    fun rotate(
        id: UUID,
        actorId: String? = null,
    ): Chore {
        val resolvedActorId = householdMembers.requireKnownActor(actorId)
        val chore = choreRepository.findById(id)
        if (chore == null) {
            log.warn("Chore not found for rotation [id={}]", id)
            throw ChoreNotFoundException(id)
        }
        val next = nextAssignee(chore.assigneeId, householdMembers.all())
        val updated = chore.copy(assigneeId = next?.id)
        if (updated.assigneeId == chore.assigneeId) return chore
        choreMutationService.update(chore, updated, resolvedActorId)
        log.info(
            "Chore assignee rotated [id={}, from={}, to={}, actorId={}]",
            id,
            chore.assigneeId,
            updated.assigneeId,
            resolvedActorId,
        )
        return updated
    }
}
