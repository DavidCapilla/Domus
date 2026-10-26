package com.domus.stool.application

import com.domus.stool.application.dto.DailyContextDto
import com.domus.stool.core.DailyContextRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ListDailyContextsUseCase(
    private val dailyContextRepository: DailyContextRepository,
) {

    fun listDailyContexts(from: LocalDate, to: LocalDate): List<DailyContextDto> =
        dailyContextRepository.findByDateBetween(from, to)
            .sortedBy { it.date }
            .map(DailyContextDto::fromDomain)
}
