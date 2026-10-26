package com.domus.stool.application

import com.domus.stool.core.DailyContextRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class DeleteDailyContextUseCase(
    private val dailyContextRepository: DailyContextRepository,
) {

    companion object {
        private val log = LoggerFactory.getLogger(DeleteDailyContextUseCase::class.java)
    }

    fun deleteDailyContext(date: LocalDate) {
        dailyContextRepository.deleteByDate(date)
        log.info("Daily context delete requested [date={}]", date)
    }
}
