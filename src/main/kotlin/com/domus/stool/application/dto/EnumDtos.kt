package com.domus.stool.application.dto

import com.domus.stool.core.Irritant
import com.domus.stool.core.Odor
import com.domus.stool.core.SleepQuality
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency

data class StoolFormDto(
    val name: String,
    val label: String,
    val sortOrder: Int,
    val bristolEquivalent: Double,
) {
    companion object {
        fun fromDomain(form: StoolForm) = StoolFormDto(
            name = form.name,
            label = form.label,
            sortOrder = form.sortOrder,
            bristolEquivalent = form.bristolEquivalent,
        )
    }
}

data class UrgencyDto(
    val name: String,
    val label: String,
    val level: Int,
) {
    companion object {
        fun fromDomain(urgency: Urgency) = UrgencyDto(
            name = urgency.name,
            label = urgency.label,
            level = urgency.level,
        )
    }
}

data class OdorDto(
    val name: String,
    val label: String,
) {
    companion object {
        fun fromDomain(odor: Odor) = OdorDto(
            name = odor.name,
            label = odor.label,
        )
    }
}

data class SleepQualityDto(
    val name: String,
    val label: String,
) {
    companion object {
        fun fromDomain(quality: SleepQuality) = SleepQualityDto(
            name = quality.name,
            label = quality.label,
        )
    }
}

data class IrritantDto(
    val name: String,
    val label: String,
) {
    companion object {
        fun fromDomain(irritant: Irritant) = IrritantDto(
            name = irritant.name,
            label = irritant.label,
        )
    }
}
