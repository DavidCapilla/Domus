package com.domus.chores.adapters.web

import com.domus.chores.adapters.web.dto.AssigneeDto

class FakeAssigneeDirectory(
    private val assignees: List<AssigneeDto> = listOf(
        AssigneeDto(id = "david", displayName = "David", emoji = "🙂", color = "#2563eb"),
        AssigneeDto(id = "partner", displayName = "Partner", emoji = "🌷", color = "#db2777"),
    ),
) : AssigneeDirectory {

    override fun all(): List<AssigneeDto> = assignees

    override fun byId(id: String): AssigneeDto? = assignees.find { it.id == id }
}
