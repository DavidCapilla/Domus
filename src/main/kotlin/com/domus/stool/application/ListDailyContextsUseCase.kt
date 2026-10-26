package com.domus.stool.application

import com.domus.stool.application.dto.DailyContextView
import com.domus.stool.core.DailyContextRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ListDailyContextsUseCase(
    private val dailyContextRepository: DailyContextRepository,
) {

    fun listDailyContexts(from: LocalDate, to: LocalDate): List<DailyContextView> =
        dailyContextRepository.findByDateBetween(from, to)
            .sortedBy { it.date }
            .map(DailyContextView::fromDomain)
}
