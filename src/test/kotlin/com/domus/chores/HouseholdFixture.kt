package com.domus.chores

import com.domus.chores.core.HouseholdMember
import com.domus.chores.core.HouseholdMembers

val david = HouseholdMember(id = "david", displayName = "David", emoji = "🙂", color = "#2563eb")
val partner = HouseholdMember(id = "partner", displayName = "Partner", emoji = "🌷", color = "#db2777")
val testHouseholdMembers = listOf(david, partner)

class FakeHouseholdMembers(
    private val members: List<HouseholdMember> = testHouseholdMembers,
) : HouseholdMembers {

    override fun all(): List<HouseholdMember> = members

    override fun byId(id: String): HouseholdMember? = members.find { it.id == id }
}
