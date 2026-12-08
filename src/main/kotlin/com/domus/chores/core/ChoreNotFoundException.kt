package com.domus.chores.core

import java.util.UUID

class ChoreNotFoundException(
    val id: UUID,
    val chore: Chore? = null,
) : RuntimeException("Chore '$id' not found" + (chore?.let { " [${it.describe()}]" } ?: ""))
