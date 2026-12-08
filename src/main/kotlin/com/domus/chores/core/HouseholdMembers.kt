package com.domus.chores.core

interface HouseholdMembers {
    fun all(): List<HouseholdMember>

    fun byId(id: String): HouseholdMember?
}
