package com.domus.chores.adapters.web.dto

data class SessionResponse(
    val member: HouseholdMemberDto?,
)

data class SetSelectedMemberRequest(
    val memberId: String? = null,
)
