package com.domus.stool.adapters.web

import com.domus.stool.application.DEFAULT_NOW
import com.domus.stool.application.DeleteBowelMovementUseCase
import com.domus.stool.application.DeleteDailyContextUseCase
import com.domus.stool.application.GetBowelMovementUseCase
import com.domus.stool.application.GetDailyContextUseCase
import com.domus.stool.application.InMemoryBowelMovementRepository
import com.domus.stool.application.InMemoryDailyContextRepository
import com.domus.stool.application.InMemoryIrritantExposureRepository
import com.domus.stool.application.ListBowelMovementsUseCase
import com.domus.stool.application.ListDailyContextsUseCase
import com.domus.stool.application.ListIrritantExposuresForDateUseCase
import com.domus.stool.application.ListIrritantExposuresUseCase
import com.domus.stool.application.LogBowelMovementUseCase
import com.domus.stool.application.RecordDailyContextNotesUseCase
import com.domus.stool.application.RecordIrritantExposureUseCase
import com.domus.stool.application.RecordSleepQualityUseCase
import com.domus.stool.application.RecordStressLevelUseCase
import com.domus.stool.application.RecordUnusualExerciseUseCase
import com.domus.stool.application.RemoveIrritantExposureUseCase
import com.domus.stool.application.UpdateBowelMovementUseCase
import com.domus.stool.core.BowelMovementRepository
import com.domus.stool.core.DailyContextRepository
import com.domus.stool.core.IrritantExposureRepository
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import java.time.Clock
import java.time.ZoneOffset

@TestConfiguration
class StoolControllerTestConfig {

    @Bean
    fun bowelMovementRepository(): InMemoryBowelMovementRepository =
        InMemoryBowelMovementRepository()

    @Bean
    fun dailyContextRepository(): InMemoryDailyContextRepository =
        InMemoryDailyContextRepository()

    @Bean
    fun irritantExposureRepository(): InMemoryIrritantExposureRepository =
        InMemoryIrritantExposureRepository()

    @Bean
    fun clock(): Clock = Clock.fixed(DEFAULT_NOW, ZoneOffset.UTC)

    @Bean
    fun logBowelMovementUseCase(
        repository: BowelMovementRepository,
        clock: Clock,
    ): LogBowelMovementUseCase =
        LogBowelMovementUseCase(repository, clock)

    @Bean
    fun getBowelMovementUseCase(repository: BowelMovementRepository): GetBowelMovementUseCase =
        GetBowelMovementUseCase(repository)

    @Bean
    fun listBowelMovementsUseCase(repository: BowelMovementRepository): ListBowelMovementsUseCase =
        ListBowelMovementsUseCase(repository)

    @Bean
    fun updateBowelMovementUseCase(
        repository: BowelMovementRepository,
        clock: Clock,
    ): UpdateBowelMovementUseCase =
        UpdateBowelMovementUseCase(repository, clock)

    @Bean
    fun deleteBowelMovementUseCase(repository: BowelMovementRepository): DeleteBowelMovementUseCase =
        DeleteBowelMovementUseCase(repository)

    @Bean
    fun recordStressLevelUseCase(
        repository: DailyContextRepository,
        clock: Clock,
    ): RecordStressLevelUseCase =
        RecordStressLevelUseCase(repository, clock)

    @Bean
    fun recordSleepQualityUseCase(
        repository: DailyContextRepository,
        clock: Clock,
    ): RecordSleepQualityUseCase =
        RecordSleepQualityUseCase(repository, clock)

    @Bean
    fun recordUnusualExerciseUseCase(
        repository: DailyContextRepository,
        clock: Clock,
    ): RecordUnusualExerciseUseCase =
        RecordUnusualExerciseUseCase(repository, clock)

    @Bean
    fun recordDailyContextNotesUseCase(
        repository: DailyContextRepository,
        clock: Clock,
    ): RecordDailyContextNotesUseCase =
        RecordDailyContextNotesUseCase(repository, clock)

    @Bean
    fun getDailyContextUseCase(repository: DailyContextRepository): GetDailyContextUseCase =
        GetDailyContextUseCase(repository)

    @Bean
    fun listDailyContextsUseCase(repository: DailyContextRepository): ListDailyContextsUseCase =
        ListDailyContextsUseCase(repository)

    @Bean
    fun deleteDailyContextUseCase(repository: DailyContextRepository): DeleteDailyContextUseCase =
        DeleteDailyContextUseCase(repository)

    @Bean
    fun recordIrritantExposureUseCase(
        repository: IrritantExposureRepository,
        clock: Clock,
    ): RecordIrritantExposureUseCase =
        RecordIrritantExposureUseCase(repository, clock)

    @Bean
    fun removeIrritantExposureUseCase(
        repository: IrritantExposureRepository,
    ): RemoveIrritantExposureUseCase =
        RemoveIrritantExposureUseCase(repository)

    @Bean
    fun listIrritantExposuresForDateUseCase(
        repository: IrritantExposureRepository,
    ): ListIrritantExposuresForDateUseCase =
        ListIrritantExposuresForDateUseCase(repository)

    @Bean
    fun listIrritantExposuresUseCase(
        repository: IrritantExposureRepository,
    ): ListIrritantExposuresUseCase =
        ListIrritantExposuresUseCase(repository)
}
