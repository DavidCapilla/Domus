package com.domus.stool.adapters.web.dto

import com.domus.stool.core.SleepQuality
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size

data class RecordStressRequest(
    @field:Min(1)
    @field:Max(5)
    val level: Int,
)

data class RecordSleepQualityRequest(
    val quality: SleepQuality,
)

data class RecordUnusualExerciseRequest(
    val unusualExercise: Boolean,
)

data class RecordNotesRequest(
    @field:Size(max = 2000)
    val notes: String?,
)
