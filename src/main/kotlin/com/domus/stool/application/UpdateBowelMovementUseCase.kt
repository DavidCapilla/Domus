package com.domus.stool.application

import com.domus.stool.application.dto.BowelMovementView
import com.domus.stool.application.exception.BowelMovementNotFoundException
import com.domus.stool.application.exception.translatingDomainErrors
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.BowelMovementRepository
import com.domus.stool.core.Odor
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant

@Service
class UpdateBowelMovementUseCase(
    private val bowelMovementRepository: BowelMovementRepository,
    private val clock: Clock,
) {

    companion object {
        private val log = LoggerFactory.getLogger(UpdateBowelMovementUseCase::class.java)
    }

    fun updateBowelMovement(
        id: BowelMovementId,
        occurredAt: Instant,
        stoolForm: StoolForm,
        urgency: Urgency,
        explosive: Boolean,
        wipesNeeded: Int? = null,
        floating: Boolean? = null,
        mucusObserved: Boolean? = null,
        odor: Odor? = null,
        bloating: Boolean? = null,
        notes: String? = null,
    ): BowelMovementView {
        val existing = bowelMovementRepository.findById(id)
            ?: throw BowelMovementNotFoundException(id)
        val updated = translatingDomainErrors {
            existing.update(
                occurredAt = occurredAt,
                stoolForm = stoolForm,
                urgency = urgency,
                explosive = explosive,
                wipesNeeded = wipesNeeded,
                floating = floating,
                mucusObserved = mucusObserved,
                odor = odor,
                bloating = bloating,
                notes = notes,
                now = clock.instant(),
            )
        }
        bowelMovementRepository.save(updated)
        log.info("Bowel movement updated [id={}]", id.value)
        return BowelMovementView.fromDomain(updated)
    }
}
