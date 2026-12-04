package com.domus.chores.adapters.web

import com.domus.chores.application.CompleteChoreUseCase
import com.domus.chores.application.CreateChoreUseCase
import com.domus.chores.application.DeleteChoreUseCase
import com.domus.chores.application.ListChoresUseCase
import com.domus.chores.application.RotateChoreUseCase
import com.domus.chores.application.UpdateChoreUseCase
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HouseholdMembers
import com.domus.chores.FakeHouseholdMembers
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class ChoreControllerTestConfig {

    @Bean
    fun choreRepository(): ChoreRepository =
        FakeChoreRepository()

    @Bean
    fun householdMembers(): HouseholdMembers =
        FakeHouseholdMembers()

    @Bean
    fun householdMemberDirectory(): HouseholdMemberDirectory =
        FakeHouseholdMemberDirectory()

    @Bean
    fun listChoresUseCase(repo: ChoreRepository): ListChoresUseCase =
        ListChoresUseCase(repo)

    @Bean
    fun createChoreUseCase(repo: ChoreRepository, members: HouseholdMembers): CreateChoreUseCase =
        CreateChoreUseCase(repo, members)

    @Bean
    fun updateChoreUseCase(repo: ChoreRepository, members: HouseholdMembers): UpdateChoreUseCase =
        UpdateChoreUseCase(repo, members)

    @Bean
    fun rotateChoreUseCase(repo: ChoreRepository, members: HouseholdMembers): RotateChoreUseCase =
        RotateChoreUseCase(repo, members)

    @Bean
    fun completeChoreUseCase(repo: ChoreRepository, members: HouseholdMembers): CompleteChoreUseCase =
        CompleteChoreUseCase(repo, members)

    @Bean
    fun deleteChoreUseCase(repo: ChoreRepository): DeleteChoreUseCase =
        DeleteChoreUseCase(repo)
}