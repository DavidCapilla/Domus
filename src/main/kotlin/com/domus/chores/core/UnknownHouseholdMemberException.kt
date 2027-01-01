package com.domus.chores.core

class UnknownHouseholdMemberException(
    val memberId: String,
) : RuntimeException("Unknown household member: $memberId")
