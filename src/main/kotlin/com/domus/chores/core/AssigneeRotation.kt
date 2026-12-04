package com.domus.chores.core

fun nextAssignee(
    currentAssigneeId: String?,
    members: List<HouseholdMember>,
): HouseholdMember? {
    if (members.isEmpty()) return null
    val currentIndex = members.indexOfFirst { it.id == currentAssigneeId }
    val nextIndex = if (currentIndex == -1) 0 else (currentIndex + 1) % members.size
    return members[nextIndex]
}
