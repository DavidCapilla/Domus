package com.domus.chores.adapters.web.dto

import com.domus.chores.adapters.web.HouseholdMembersView
import com.domus.chores.core.Dashboard

data class DashboardResponse(
    val overdue: List<ChoreResponse>,
    val dueToday: List<ChoreResponse>,
    val upcoming: List<ChoreResponse>,
) {
    companion object {
        fun fromDomain(
            dashboard: Dashboard,
            householdMembers: HouseholdMembersView,
        ) = DashboardResponse(
            overdue = dashboard.overdue.map { ChoreResponse.fromDomain(it, householdMembers) },
            dueToday = dashboard.dueToday.map { ChoreResponse.fromDomain(it, householdMembers) },
            upcoming = dashboard.upcoming.map { ChoreResponse.fromDomain(it, householdMembers) },
        )
    }
}
