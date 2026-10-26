package com.domus.stool.core

import java.time.Instant
import java.time.LocalDate

class IrritantExposure private constructor(
    val id: IrritantExposureId,
    val date: LocalDate,
    val irritant: Irritant,
    val state: ExposureState,
    val recordedAt: Instant,
) {

    fun changeState(state: ExposureState, now: Instant): IrritantExposure =
        IrritantExposure(
            id = id,
            date = date,
            irritant = irritant,
            state = state,
            recordedAt = now,
        )

    companion object {
        fun restore(
            id: IrritantExposureId,
            date: LocalDate,
            irritant: Irritant,
            state: ExposureState,
            recordedAt: Instant,
        ): IrritantExposure =
            IrritantExposure(
                id = id,
                date = date,
                irritant = irritant,
                state = state,
                recordedAt = recordedAt,
            )

        fun record(
            id: IrritantExposureId,
            date: LocalDate,
            irritant: Irritant,
            state: ExposureState,
            now: Instant,
        ): IrritantExposure =
            IrritantExposure(
                id = id,
                date = date,
                irritant = irritant,
                state = state,
                recordedAt = now,
            )
    }
}
