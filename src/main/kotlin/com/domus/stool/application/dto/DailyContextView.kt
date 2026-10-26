package com.domus.stool.application.dto

import com.domus.stool.core.DailyContext

data class DailyContextView(
    val date: String,
    val stressLevel: Int?,
    val sleepQuality: SleepQualityView?,
    val unusualExercise: Boolean?,
    val notes: String?,
) {
    companion object {
        fun fromDomain(context: DailyContext) = DailyContextView(
            date = context.date.toString(),
            stressLevel = context.stressLevel,
            sleepQuality = context.sleepQuality?.let(SleepQualityView::fromDomain),
            unusualExercise = context.unusualExercise,
            notes = context.notes,
        )
    }
}
