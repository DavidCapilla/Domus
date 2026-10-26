package com.domus.stool.application

import com.domus.stool.application.dto.DailyContextView
import com.domus.stool.application.exception.translatingDomainErrors
import com.domus.stool.core.DailyContext
import com.domus.stool.core.DailyContextRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate

@Service
class RecordStressLevelUseCase(
    private val dailyContextRepository: DailyContextRepository,
    private val clock: Clock,
) {

    companion object {
        private val log = LoggerFactory.getLogger(RecordStressLevelUseCase::class.java)
    }

    fun recordStressLevel(date: LocalDate, level: Int): DailyContextView {
        val now = clock.instant()
        val context = dailyContextRepository.findByDate(date)
            ?.let { translatingDomainErrors { it.withStressLevel(level, now) } }
            ?: translatingDomainErrors { DailyContext.first(date, now, stressLevel = level) }
        dailyContextRepository.save(context)
        log.info("Stress level recorded [date={}, level={}]", date, level)
        return DailyContextView.fromDomain(context)
    }
}
