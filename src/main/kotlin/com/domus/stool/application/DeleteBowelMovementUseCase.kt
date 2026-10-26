package com.domus.stool.application

import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.BowelMovementRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class DeleteBowelMovementUseCase(
    private val bowelMovementRepository: BowelMovementRepository,
) {

    companion object {
        private val log = LoggerFactory.getLogger(DeleteBowelMovementUseCase::class.java)
    }

    fun deleteBowelMovement(id: BowelMovementId) {
        bowelMovementRepository.delete(id)
        log.info("Bowel movement delete requested [id={}]", id.value)
    }
}
