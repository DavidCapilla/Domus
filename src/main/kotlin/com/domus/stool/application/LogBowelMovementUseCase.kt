package com.domus.stool.application

import com.domus.stool.application.exception.translatingDomainErrors
import com.domus.stool.core.BowelMovement
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.BowelMovementRepository
import com.domus.stool.core.Odor
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
class LogBowelMovementUseCase(
    private val bowelMovementRepository: BowelMovementRepository,
    private val clock: Clock,
) {

    companion object {
        private val log = LoggerFactory.getLogger(LogBowelMovementUseCase::class.java)
    }

    fun logBowelMovement(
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
    ): BowelMovementId {
        val bowelMovement = translatingDomainErrors {
            BowelMovement.log(
                id = BowelMovementId(UUID.randomUUID()),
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
        bowelMovementRepository.save(bowelMovement)
        log.info(
            "Bowel movement logged [id={}, occurredAt={}]",
            bowelMovement.id.value,
            bowelMovement.occurredAt,
        )
        return bowelMovement.id
    }
}
