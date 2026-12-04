package com.domus.chores

import com.domus.chores.core.HouseholdMember
import com.domus.chores.core.HouseholdMembers

val david = HouseholdMember(id = "david", name = "David")
val partner = HouseholdMember(id = "partner", name = "Partner")
val testHouseholdMembers = listOf(david, partner)

class FakeHouseholdMembers(
    private val members: List<HouseholdMember> = testHouseholdMembers,
) : HouseholdMembers {

    override fun all(): List<HouseholdMember> = members

    override fun byId(id: String): HouseholdMember? = members.find { it.id == id }
}
