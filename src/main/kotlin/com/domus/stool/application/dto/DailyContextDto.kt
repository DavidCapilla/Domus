package com.domus.stool.application.dto

import com.domus.stool.core.DailyContext

data class DailyContextDto(
    val date: String,
    val stressLevel: Int?,
    val sleepQuality: SleepQualityDto?,
    val unusualExercise: Boolean?,
    val notes: String?,
) {
    companion object {
        fun fromDomain(context: DailyContext) = DailyContextDto(
            date = context.date.toString(),
            stressLevel = context.stressLevel,
            sleepQuality = context.sleepQuality?.let(SleepQualityDto::fromDomain),
            unusualExercise = context.unusualExercise,
            notes = context.notes,
        )
    }
}
