package com.domus.stool.application

import com.domus.stool.application.dto.BowelMovementView
import com.domus.stool.core.BowelMovementRepository
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class ListBowelMovementsUseCase(
    private val bowelMovementRepository: BowelMovementRepository,
) {

    fun listBowelMovements(from: Instant, to: Instant): List<BowelMovementView> =
        bowelMovementRepository.findByOccurredAtBetween(from, to)
            .sortedBy { it.occurredAt }
            .map(BowelMovementView::fromDomain)
}
