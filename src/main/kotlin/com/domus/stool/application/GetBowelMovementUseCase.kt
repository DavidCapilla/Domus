package com.domus.stool.application

import com.domus.stool.application.dto.BowelMovementView
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.BowelMovementRepository
import org.springframework.stereotype.Service

@Service
class GetBowelMovementUseCase(
    private val bowelMovementRepository: BowelMovementRepository,
) {

    fun getBowelMovement(id: BowelMovementId): BowelMovementView? =
        bowelMovementRepository.findById(id)?.let(BowelMovementView::fromDomain)
}
