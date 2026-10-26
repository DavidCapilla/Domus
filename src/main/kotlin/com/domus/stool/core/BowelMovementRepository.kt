package com.domus.stool.core

import java.time.Instant

interface BowelMovementRepository {

    fun save(bm: BowelMovement): BowelMovement

    fun findById(id: BowelMovementId): BowelMovement?

    fun delete(id: BowelMovementId): Boolean

    fun findByOccurredAtBetween(from: Instant, to: Instant): List<BowelMovement>
}
