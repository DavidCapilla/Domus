package com.domus.stool.application.dto

import com.domus.stool.core.BowelMovement

data class BowelMovementView(
    val id: String,
    val occurredAt: String,
    val stoolForm: StoolFormView,
    val urgency: UrgencyView,
    val explosive: Boolean,
    val wipesNeeded: Int?,
    val floating: Boolean?,
    val mucusObserved: Boolean?,
    val odor: OdorView?,
    val bloating: Boolean?,
    val notes: String?,
) {
    companion object {
        fun fromDomain(bowelMovement: BowelMovement) = BowelMovementView(
            id = bowelMovement.id.value.toString(),
            occurredAt = bowelMovement.occurredAt.toString(),
            stoolForm = StoolFormView.fromDomain(bowelMovement.stoolForm),
            urgency = UrgencyView.fromDomain(bowelMovement.urgency),
            explosive = bowelMovement.explosive,
            wipesNeeded = bowelMovement.wipesNeeded,
            floating = bowelMovement.floating,
            mucusObserved = bowelMovement.mucusObserved,
            odor = bowelMovement.odor?.let(OdorView::fromDomain),
            bloating = bowelMovement.bloating,
            notes = bowelMovement.notes,
        )
    }
}
