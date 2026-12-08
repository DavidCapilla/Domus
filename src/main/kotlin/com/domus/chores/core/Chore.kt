package com.domus.chores.core

import java.time.LocalDate
import java.util.UUID

data class Chore(
    val id: UUID,
    val name: ChoreName,
    val dueDate: LocalDate,
    val schedule: Schedule,
    val area: Area = Area.NONE,
    val assigneeId: String? = null,
    val autoRotate: Boolean = false,
) {
    companion object {
        val byDueDate: Comparator<Chore> =
            compareBy<Chore> { it.dueDate }.thenBy { it.name.value.lowercase() }
    }
}

data class ChoreName private constructor(val value: String) {

    init {
        require(value.isNotBlank()) { "Name cannot be blank" }
    }

    companion object {
        fun of(raw: String): ChoreName =
            ChoreName(raw.trim())
    }

    override fun equals(other: Any?): Boolean =
        other is ChoreName && value.equals(other.value, ignoreCase = true)

    override fun hashCode(): Int = value.lowercase().hashCode()
}

internal fun Chore.describe(): String =
    "id=$id, name=${name.value}, dueDate=$dueDate, schedule=$schedule, area=$area, assigneeId=$assigneeId, autoRotate=$autoRotate"
