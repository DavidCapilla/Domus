package com.domus.stool.application.dto

import com.domus.stool.core.Irritant
import com.domus.stool.core.Odor
import com.domus.stool.core.SleepQuality
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency

data class StoolFormView(
    val name: String,
    val label: String,
    val sortOrder: Int,
    val bristolEquivalent: Double,
) {
    companion object {
        fun fromDomain(form: StoolForm) = StoolFormView(
            name = form.name,
            label = form.label,
            sortOrder = form.sortOrder,
            bristolEquivalent = form.bristolEquivalent,
        )
    }
}

data class UrgencyView(
    val name: String,
    val label: String,
    val level: Int,
) {
    companion object {
        fun fromDomain(urgency: Urgency) = UrgencyView(
            name = urgency.name,
            label = urgency.label,
            level = urgency.level,
        )
    }
}

data class OdorView(
    val name: String,
    val label: String,
) {
    companion object {
        fun fromDomain(odor: Odor) = OdorView(
            name = odor.name,
            label = odor.label,
        )
    }
}

data class SleepQualityView(
    val name: String,
    val label: String,
) {
    companion object {
        fun fromDomain(quality: SleepQuality) = SleepQualityView(
            name = quality.name,
            label = quality.label,
        )
    }
}

data class IrritantView(
    val name: String,
    val label: String,
) {
    companion object {
        fun fromDomain(irritant: Irritant) = IrritantView(
            name = irritant.name,
            label = irritant.label,
        )
    }
}
