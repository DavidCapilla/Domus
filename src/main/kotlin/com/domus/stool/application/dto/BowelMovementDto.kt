package com.domus.stool.application.dto

import com.domus.stool.core.BowelMovement

data class BowelMovementDto(
    val id: String,
    val occurredAt: String,
    val stoolForm: StoolFormDto,
    val urgency: UrgencyDto,
    val explosive: Boolean,
    val wipesNeeded: Int?,
    val floating: Boolean?,
    val mucusObserved: Boolean?,
    val odor: OdorDto?,
    val bloating: Boolean?,
    val notes: String?,
) {
    companion object {
        fun fromDomain(bowelMovement: BowelMovement) = BowelMovementDto(
            id = bowelMovement.id.value.toString(),
            occurredAt = bowelMovement.occurredAt.toString(),
            stoolForm = StoolFormDto.fromDomain(bowelMovement.stoolForm),
            urgency = UrgencyDto.fromDomain(bowelMovement.urgency),
            explosive = bowelMovement.explosive,
            wipesNeeded = bowelMovement.wipesNeeded,
            floating = bowelMovement.floating,
            mucusObserved = bowelMovement.mucusObserved,
            odor = bowelMovement.odor?.let(OdorDto::fromDomain),
            bloating = bowelMovement.bloating,
            notes = bowelMovement.notes,
        )
    }
}
