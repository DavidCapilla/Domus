package com.domus.stool.application.dto

import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposure
import java.time.LocalDate

data class IrritantExposureView(
    val date: String,
    val irritant: IrritantView,
    val state: String,
    val stateLabel: String,
) {
    companion object {
        private const val UNKNOWN_STATE = "UNKNOWN"
        private const val UNKNOWN_STATE_LABEL = "Unknown (not recorded)"

        fun fromDomain(exposure: IrritantExposure) = IrritantExposureView(
            date = exposure.date.toString(),
            irritant = IrritantView.fromDomain(exposure.irritant),
            state = exposure.state.name,
            stateLabel = exposure.state.label,
        )

        fun unknown(date: LocalDate, irritant: Irritant) = IrritantExposureView(
            date = date.toString(),
            irritant = IrritantView.fromDomain(irritant),
            state = UNKNOWN_STATE,
            stateLabel = UNKNOWN_STATE_LABEL,
        )
    }
}
