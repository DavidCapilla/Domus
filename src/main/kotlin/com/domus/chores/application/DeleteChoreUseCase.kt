package com.domus.chores.application

import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class DeleteChoreUseCase(
    private val choreRepository: ChoreRepository,
    private val choreMutationService: ChoreMutationService,
) {

    companion object {
        private val log = LoggerFactory.getLogger(DeleteChoreUseCase::class.java)
    }

    fun deleteChore(id: UUID) {
        val chore = choreRepository.findById(id)
        if (chore == null) {
            log.warn("Chore not found for deletion [id={}]", id)
            throw ChoreNotFoundException(id)
        }
        choreMutationService.delete(chore)
        log.info("Chore deleted [id={}]", id)
    }
}
