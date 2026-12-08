package com.domus.chores.adapters.web

import com.domus.chores.application.CompleteChoreUseCase
import com.domus.chores.application.CreateChoreUseCase
import com.domus.chores.application.DeleteChoreUseCase
import com.domus.chores.application.GetChoreHistoryUseCase
import com.domus.chores.application.GetChoreUseCase
import com.domus.chores.application.GetDashboardUseCase
import com.domus.chores.application.HistoryRecorder
import com.domus.chores.application.ListChoresUseCase
import com.domus.chores.application.RotateChoreUseCase
import com.domus.chores.application.UpdateChoreUseCase
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.HistoryRepository
import com.domus.chores.core.HouseholdMembers
import com.domus.chores.FakeHouseholdMembers
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@TestConfiguration
class ChoreWebControllerTestConfig {

    @Bean
    fun clock(): Clock = Clock.fixed(
        Instant.parse("2026-06-09T00:00:00Z"),
        ZoneOffset.UTC,
    )

    @Bean
    fun choreRepository(): ChoreRepository = FakeChoreRepository()

    @Bean
    fun historyRepository(): HistoryRepository = FakeHistoryRepository()

    @Bean
    fun householdMembers(): HouseholdMembers = FakeHouseholdMembers()

    @Bean
    fun householdMembersView(): HouseholdMembersView = FakeHouseholdMembersView()

    @Bean
    fun historyRecorder(historyRepository: HistoryRepository, clock: Clock): HistoryRecorder =
        HistoryRecorder(historyRepository, clock)

    @Bean
    fun getChoreHistoryUseCase(historyRepository: HistoryRepository): GetChoreHistoryUseCase =
        GetChoreHistoryUseCase(historyRepository)

    @Bean
    fun getChoreUseCase(repo: ChoreRepository): GetChoreUseCase =
        GetChoreUseCase(repo)

    @Bean
    fun listChoresUseCase(repo: ChoreRepository): ListChoresUseCase =
        ListChoresUseCase(repo)

    @Bean
    fun createChoreUseCase(
        repo: ChoreRepository,
        members: HouseholdMembers,
        historyRecorder: HistoryRecorder,
    ): CreateChoreUseCase =
        CreateChoreUseCase(repo, members, historyRecorder)

    @Bean
    fun updateChoreUseCase(
        repo: ChoreRepository,
        members: HouseholdMembers,
        historyRecorder: HistoryRecorder,
    ): UpdateChoreUseCase =
        UpdateChoreUseCase(repo, members, historyRecorder)

    @Bean
    fun rotateChoreUseCase(
        repo: ChoreRepository,
        members: HouseholdMembers,
        historyRecorder: HistoryRecorder,
    ): RotateChoreUseCase =
        RotateChoreUseCase(repo, members, historyRecorder)

    @Bean
    fun completeChoreUseCase(
        repo: ChoreRepository,
        members: HouseholdMembers,
        historyRecorder: HistoryRecorder,
        clock: Clock,
    ): CompleteChoreUseCase =
        CompleteChoreUseCase(repo, members, historyRecorder, clock)

    @Bean
    fun deleteChoreUseCase(repo: ChoreRepository, historyRecorder: HistoryRecorder): DeleteChoreUseCase =
        DeleteChoreUseCase(repo, historyRecorder)

    @Bean
    fun getDashboardUseCase(repo: ChoreRepository, clock: Clock): GetDashboardUseCase =
        GetDashboardUseCase(repo, clock)
}
