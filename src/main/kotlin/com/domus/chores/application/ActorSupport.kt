package com.domus.chores.application

import com.domus.chores.core.HouseholdMembers
import com.domus.chores.core.UnknownHouseholdMemberException

internal fun HouseholdMembers.requireKnownActor(actorId: String?): String? {
    val normalized = actorId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (byId(normalized) == null) throw UnknownHouseholdMemberException(normalized)
    return normalized
}
