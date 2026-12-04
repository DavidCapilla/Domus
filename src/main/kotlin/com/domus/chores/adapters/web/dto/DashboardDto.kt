package com.domus.chores.adapters.web.dto

import com.domus.chores.core.Dashboard
import com.domus.chores.core.HouseholdMembers

data class DashboardResponse(
    val overdue: List<ChoreResponse>,
    val dueToday: List<ChoreResponse>,
    val upcoming: List<ChoreResponse>,
) {
    companion object {
        fun fromDomain(dashboard: Dashboard, householdMembers: HouseholdMembers) = DashboardResponse(
            overdue = dashboard.overdue.map { ChoreResponse.fromDomain(it, householdMembers) },
            dueToday = dashboard.dueToday.map { ChoreResponse.fromDomain(it, householdMembers) },
            upcoming = dashboard.upcoming.map { ChoreResponse.fromDomain(it, householdMembers) },
        )
    }
}
