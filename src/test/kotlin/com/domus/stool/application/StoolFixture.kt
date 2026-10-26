package com.domus.stool.application

import com.domus.stool.core.BowelMovement
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.DailyContext
import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposure
import com.domus.stool.core.IrritantExposureId
import com.domus.stool.core.Odor
import com.domus.stool.core.SleepQuality
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

val DEFAULT_NOW: Instant = Instant.parse("2026-06-08T10:00:00Z")
val DEFAULT_DATE: LocalDate = LocalDate.of(2026, 6, 8)

fun bowelMovement(
    id: BowelMovementId = BowelMovementId(UUID.randomUUID()),
    occurredAt: Instant = DEFAULT_NOW.minusSeconds(7200),
    stoolForm: StoolForm = StoolForm.SMOOTH_SOFT_SAUSAGE,
    urgency: Urgency = Urgency.MILD,
    explosive: Boolean = false,
    wipesNeeded: Int? = 2,
    floating: Boolean? = null,
    mucusObserved: Boolean? = null,
    odor: Odor? = null,
    bloating: Boolean? = null,
    notes: String? = null,
    createdAt: Instant = DEFAULT_NOW,
): BowelMovement = BowelMovement.log(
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
    notes = notes,
    now = createdAt,
)

fun dailyContext(
    date: LocalDate = DEFAULT_DATE,
    createdAt: Instant = DEFAULT_NOW,
    stressLevel: Int? = 3,
    sleepQuality: SleepQuality? = null,
    unusualExercise: Boolean? = null,
    notes: String? = null,
): DailyContext = DailyContext.first(
    date = date,
    now = createdAt,
    stressLevel = stressLevel,
    sleepQuality = sleepQuality,
    unusualExercise = unusualExercise,
    notes = notes,
)

fun irritantExposure(
    id: IrritantExposureId = IrritantExposureId(UUID.randomUUID()),
    date: LocalDate = DEFAULT_DATE,
    irritant: Irritant = Irritant.DAIRY,
    state: ExposureState = ExposureState.PRESENT,
    recordedAt: Instant = DEFAULT_NOW,
): IrritantExposure = IrritantExposure.record(
    id = id,
    date = date,
    irritant = irritant,
    state = state,
    now = recordedAt,
)
