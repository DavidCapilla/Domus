package com.domus.chores.application

import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryEventType
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class DeleteChoreUseCase(
    val choreRepository: ChoreRepository,
    private val historyRecorder: HistoryRecorder,
) {

    companion object {
        private val log = LoggerFactory.getLogger(DeleteChoreUseCase::class.java)
    }

    fun deleteChore(id: UUID) {
        val chore = choreRepository.findById(id)
        if (chore == null || !choreRepository.delete(id)) {
            log.warn("Chore not found for deletion [id={}]", id)
            throw ChoreNotFoundException(id)
        }
        try {
            historyRecorder.record(HistoryEventType.DELETED, chore)
        } catch (e: Exception) {
            runCatching { choreRepository.save(chore) }
            log.error("Chore deleted but history failed; rolled back [id={}]", id, e)
            throw e
        }
        log.info("Chore deleted [id={}]", id)
    }
}
