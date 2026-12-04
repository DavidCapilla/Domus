package com.domus.chores.application

import com.domus.chores.core.HouseholdMembers
import com.domus.chores.core.UnknownAssigneeException

internal fun HouseholdMembers.requireKnownAssignee(assigneeId: String?): String? {
    val normalized = assigneeId?.takeIf { it.isNotBlank() } ?: return null
    if (byId(normalized) == null) throw UnknownAssigneeException(normalized)
    return normalized
}
