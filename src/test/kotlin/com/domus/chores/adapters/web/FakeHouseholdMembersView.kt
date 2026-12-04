package com.domus.chores.adapters.web

import com.domus.chores.adapters.web.dto.HouseholdMemberDto

class FakeHouseholdMembersView(
    private val members: List<HouseholdMemberDto> = listOf(
        HouseholdMemberDto(id = "david", displayName = "David", emoji = "🙂", color = "#2563eb"),
        HouseholdMemberDto(id = "partner", displayName = "Partner", emoji = "🌷", color = "#db2777"),
    ),
) : HouseholdMembersView {

    override fun all(): List<HouseholdMemberDto> = members

    override fun byId(id: String): HouseholdMemberDto? = members.find { it.id == id }
}
