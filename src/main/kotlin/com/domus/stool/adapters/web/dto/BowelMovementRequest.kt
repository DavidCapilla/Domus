package com.domus.stool.adapters.web.dto

import com.domus.stool.core.Odor
import com.domus.stool.core.StoolForm
import com.domus.stool.core.Urgency
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import java.time.Instant

data class BowelMovementRequest(
    val occurredAt: Instant,
    val stoolForm: StoolForm,
    val urgency: Urgency,
    val explosive: Boolean,
    @field:Min(0)
    @field:Max(50)
    val wipesNeeded: Int? = null,
    val floating: Boolean? = null,
    val mucusObserved: Boolean? = null,
    val odor: Odor? = null,
    val bloating: Boolean? = null,
    @field:Size(max = 2000)
    val notes: String? = null,
)

data class BowelMovementCreatedResponse(
    val id: String,
)
