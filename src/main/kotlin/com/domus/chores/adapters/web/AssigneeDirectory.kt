package com.domus.chores.adapters.web

import com.domus.chores.adapters.config.HouseholdProperties
import com.domus.chores.adapters.web.dto.AssigneeDto
import org.springframework.stereotype.Component

interface AssigneeDirectory {
    fun all(): List<AssigneeDto>
    fun byId(id: String): AssigneeDto?
}

@Component
class ConfiguredAssigneeDirectory(
    properties: HouseholdProperties,
) : AssigneeDirectory {

    private val assignees: List<AssigneeDto> = properties.members.map {
        AssigneeDto(
            id = it.id,
            displayName = it.displayName,
            emoji = it.emoji,
            color = it.color,
        )
    }

    override fun all(): List<AssigneeDto> = assignees

    override fun byId(id: String): AssigneeDto? = assignees.find { it.id == id }
}
