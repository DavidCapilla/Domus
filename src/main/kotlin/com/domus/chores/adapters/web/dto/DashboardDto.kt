package com.domus.chores.adapters.web.dto

import com.domus.chores.adapters.web.HouseholdMemberDirectory
import com.domus.chores.core.Dashboard

data class DashboardResponse(
    val overdue: List<ChoreResponse>,
    val dueToday: List<ChoreResponse>,
    val upcoming: List<ChoreResponse>,
) {
    companion object {
        fun fromDomain(dashboard: Dashboard, assignees: HouseholdMemberDirectory) = DashboardResponse(
            overdue = dashboard.overdue.map { ChoreResponse.fromDomain(it, assignees) },
            dueToday = dashboard.dueToday.map { ChoreResponse.fromDomain(it, assignees) },
            upcoming = dashboard.upcoming.map { ChoreResponse.fromDomain(it, assignees) },
        )
    }
}
