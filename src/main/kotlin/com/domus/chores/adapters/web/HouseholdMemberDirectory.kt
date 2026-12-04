package com.domus.chores.adapters.web

import com.domus.chores.adapters.config.HouseholdProperties
import com.domus.chores.adapters.web.dto.HouseholdMemberDto
import org.springframework.stereotype.Component

interface HouseholdMemberDirectory {
    fun all(): List<HouseholdMemberDto>
    fun byId(id: String): HouseholdMemberDto?
}

@Component
class ConfiguredHouseholdMemberDirectory(
    properties: HouseholdProperties,
) : HouseholdMemberDirectory {

    private val members: List<HouseholdMemberDto> = properties.members.map {
        HouseholdMemberDto(
            id = it.id,
            displayName = it.displayName,
            emoji = it.emoji,
            color = it.color,
        )
    }

    override fun all(): List<HouseholdMemberDto> = members

    override fun byId(id: String): HouseholdMemberDto? = members.find { it.id == id }
}
