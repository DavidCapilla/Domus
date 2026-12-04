package com.domus.chores.core

data class HouseholdMember(
    val id: String,
    val displayName: String,
    val emoji: String? = null,
    val color: String? = null,
) {
    init {
        require(id.isNotBlank()) { "Household member id cannot be blank" }
        require(displayName.isNotBlank()) { "Household member display name cannot be blank" }
    }
}
