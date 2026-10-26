package com.domus.stool.application

import com.domus.stool.application.dto.DailyContextDto
import com.domus.stool.core.DailyContextRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class GetDailyContextUseCase(
    private val dailyContextRepository: DailyContextRepository,
) {

    fun getDailyContext(date: LocalDate): DailyContextDto? =
        dailyContextRepository.findByDate(date)?.let(DailyContextDto::fromDomain)
}
