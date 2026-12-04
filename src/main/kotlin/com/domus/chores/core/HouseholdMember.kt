package com.domus.chores.core

data class HouseholdMember(
    val id: String,
    val name: String,
) {
    init {
        require(id.isNotBlank()) { "Household member id cannot be blank" }
        require(name.isNotBlank()) { "Household member name cannot be blank" }
    }
}
