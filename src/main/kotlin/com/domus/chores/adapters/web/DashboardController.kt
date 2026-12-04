package com.domus.chores.adapters.web

import com.domus.chores.adapters.web.dto.DashboardResponse
import com.domus.chores.application.GetDashboardUseCase
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/dashboard")
class DashboardController(
    private val getDashboardUseCase: GetDashboardUseCase,
    private val householdMembers: HouseholdMembersView,
) {

    @GetMapping
    fun getDashboard(): DashboardResponse {
        val dashboard = getDashboardUseCase.getDashboard()
        return DashboardResponse.fromDomain(dashboard, householdMembers)
    }
}
