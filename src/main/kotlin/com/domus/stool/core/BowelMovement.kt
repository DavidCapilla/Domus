package com.domus.stool.core

import java.time.Duration
import java.time.Instant

class BowelMovement private constructor(
    val id: BowelMovementId,
    val occurredAt: Instant,
    val stoolForm: StoolForm,
    val urgency: Urgency,
    val explosive: Boolean,
    val wipesNeeded: Int?,
    val floating: Boolean?,
    val mucusObserved: Boolean?,
    val odor: Odor?,
    val bloating: Boolean?,
    val notes: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {

    fun update(
        occurredAt: Instant,
        stoolForm: StoolForm,
        urgency: Urgency,
        explosive: Boolean,
        wipesNeeded: Int?,
        floating: Boolean?,
        mucusObserved: Boolean?,
        odor: Odor?,
        bloating: Boolean?,
        notes: String?,
        now: Instant,
        toleratedFutureSkew: Duration = DEFAULT_TOLERATED_FUTURE_SKEW,
    ): BowelMovement {
        validateOccurredAt(occurredAt, now, toleratedFutureSkew)
        validateWipes(wipesNeeded)
        val normalizedNotes = normalizeNotes(notes)
        return BowelMovement(
            id = id,
            occurredAt = occurredAt,
            stoolForm = stoolForm,
            urgency = urgency,
            explosive = explosive,
            wipesNeeded = wipesNeeded,
            floating = floating,
            mucusObserved = mucusObserved,
            odor = odor,
            bloating = bloating,
            notes = normalizedNotes,
            createdAt = createdAt,
            updatedAt = now,
        )
    }

    companion object {
        val DEFAULT_TOLERATED_FUTURE_SKEW: Duration = Duration.ofMinutes(5)

        fun restore(
            id: BowelMovementId,
            occurredAt: Instant,
            stoolForm: StoolForm,
            urgency: Urgency,
            explosive: Boolean,
            wipesNeeded: Int?,
            floating: Boolean?,
            mucusObserved: Boolean?,
            odor: Odor?,
            bloating: Boolean?,
            notes: String?,
            createdAt: Instant,
            updatedAt: Instant,
        ): BowelMovement {
            validateWipes(wipesNeeded)
            return BowelMovement(
                id = id,
                occurredAt = occurredAt,
                stoolForm = stoolForm,
                urgency = urgency,
                explosive = explosive,
                wipesNeeded = wipesNeeded,
                floating = floating,
                mucusObserved = mucusObserved,
                odor = odor,
                bloating = bloating,
                notes = normalizeNotes(notes),
                createdAt = createdAt,
                updatedAt = updatedAt,
            )
        }

        fun log(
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
            now: Instant,
            toleratedFutureSkew: Duration = DEFAULT_TOLERATED_FUTURE_SKEW,
        ): BowelMovement {
            validateOccurredAt(occurredAt, now, toleratedFutureSkew)
            validateWipes(wipesNeeded)
            val normalizedNotes = normalizeNotes(notes)
            return BowelMovement(
                id = id,
                occurredAt = occurredAt,
                stoolForm = stoolForm,
                urgency = urgency,
                explosive = explosive,
                wipesNeeded = wipesNeeded,
                floating = floating,
                mucusObserved = mucusObserved,
                odor = odor,
                bloating = bloating,
                notes = normalizedNotes,
                createdAt = now,
                updatedAt = now,
            )
        }

        private fun validateOccurredAt(
            occurredAt: Instant,
            now: Instant,
            toleratedFutureSkew: Duration,
        ) {
            if (occurredAt.isAfter(now.plus(toleratedFutureSkew))) {
                throw InvalidBowelMovement(
                    "occurredAt",
                    "must not be in the future (allowed skew: $toleratedFutureSkew)",
                )
            }
        }

        private fun validateWipes(wipesNeeded: Int?) {
            if (wipesNeeded != null && (wipesNeeded !in 0..50)) {
                throw InvalidBowelMovement("wipesNeeded", "must be between 0 and 50")
            }
        }

        private fun normalizeNotes(notes: String?): String? {
            val trimmed = notes?.trim()
            if (trimmed.isNullOrEmpty()) return null
            if (trimmed.length > 2000) {
                throw InvalidBowelMovement("notes", "must be at most 2000 characters")
            }
            return trimmed
        }
    }
}
