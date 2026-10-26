package com.domus.stool.application

import com.domus.stool.application.dto.DailyContextView
import com.domus.stool.core.DailyContextRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class GetDailyContextUseCase(
    private val dailyContextRepository: DailyContextRepository,
) {

    fun getDailyContext(date: LocalDate): DailyContextView? =
        dailyContextRepository.findByDate(date)?.let(DailyContextView::fromDomain)
}
