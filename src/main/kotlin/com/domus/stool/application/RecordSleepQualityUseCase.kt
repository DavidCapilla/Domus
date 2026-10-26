package com.domus.stool.application

import com.domus.stool.application.dto.DailyContextView
import com.domus.stool.application.exception.translatingDomainErrors
import com.domus.stool.core.DailyContext
import com.domus.stool.core.DailyContextRepository
import com.domus.stool.core.SleepQuality
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate

@Service
class RecordSleepQualityUseCase(
    private val dailyContextRepository: DailyContextRepository,
    private val clock: Clock,
) {

    companion object {
        private val log = LoggerFactory.getLogger(RecordSleepQualityUseCase::class.java)
    }

    fun recordSleepQuality(date: LocalDate, quality: SleepQuality): DailyContextView {
        val now = clock.instant()
        val context = dailyContextRepository.findByDate(date)
            ?.let { translatingDomainErrors { it.withSleepQuality(quality, now) } }
            ?: translatingDomainErrors { DailyContext.first(date, now, sleepQuality = quality) }
        dailyContextRepository.save(context)
        log.info("Sleep quality recorded [date={}, quality={}]", date, quality)
        return DailyContextView.fromDomain(context)
    }
}
