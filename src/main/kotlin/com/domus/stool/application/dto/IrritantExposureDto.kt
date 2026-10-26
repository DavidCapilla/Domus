package com.domus.stool.application.dto

import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposure
import java.time.LocalDate

data class IrritantExposureDto(
    val date: String,
    val irritant: IrritantDto,
    val state: String,
    val stateLabel: String,
) {
    companion object {
        private const val UNKNOWN_STATE = "UNKNOWN"
        private const val UNKNOWN_STATE_LABEL = "Unknown (not recorded)"

        fun fromDomain(exposure: IrritantExposure) = IrritantExposureDto(
            date = exposure.date.toString(),
            irritant = IrritantDto.fromDomain(exposure.irritant),
            state = exposure.state.name,
            stateLabel = exposure.state.label,
        )

        fun unknown(date: LocalDate, irritant: Irritant) = IrritantExposureDto(
            date = date.toString(),
            irritant = IrritantDto.fromDomain(irritant),
            state = UNKNOWN_STATE,
            stateLabel = UNKNOWN_STATE_LABEL,
        )
    }
}
