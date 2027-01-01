package com.domus.chores.adapters.web

import com.domus.chores.adapters.config.SessionProperties
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class SessionTestConfig {
    @Bean
    fun sessionProperties(): SessionProperties = SessionProperties()

    @Bean
    fun householdMembersView(): HouseholdMembersView = FakeHouseholdMembersView()

    @Bean
    fun selectedMemberCookies(properties: SessionProperties): SelectedMemberCookies = SelectedMemberCookies(properties)

    @Bean
    fun selectedMemberResolver(
        householdMembersView: HouseholdMembersView,
        selectedMemberCookies: SelectedMemberCookies,
    ): SelectedMemberResolver = SelectedMemberResolver(householdMembersView, selectedMemberCookies)

    @Bean
    fun selectedMemberModelAttributes(selectedMemberResolver: SelectedMemberResolver): SelectedMemberModelAttributes =
        SelectedMemberModelAttributes(selectedMemberResolver)
}
