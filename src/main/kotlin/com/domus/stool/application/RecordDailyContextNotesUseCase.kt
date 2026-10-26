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
class RecordDailyContextNotesUseCase(
    private val dailyContextRepository: DailyContextRepository,
    private val clock: Clock,
) {

    companion object {
        private val log = LoggerFactory.getLogger(RecordDailyContextNotesUseCase::class.java)
    }

    fun recordDailyContextNotes(date: LocalDate, text: String?): DailyContextView? {
        val now = clock.instant()
        val existing = dailyContextRepository.findByDate(date)
        if (text.isNullOrBlank()) {
            if (existing == null) return null
            if (existing.stressLevel == null &&
                existing.sleepQuality == null &&
                existing.unusualExercise == null
            ) {
                dailyContextRepository.deleteByDate(date)
                log.info("Daily context notes cleared and context deleted [date={}]", date)
                return null
            }
            val cleared = translatingDomainErrors { existing.withNotes(null, now) }
            dailyContextRepository.save(cleared)
            log.info("Daily context notes cleared [date={}]", date)
            return DailyContextView.fromDomain(cleared)
        }

        val context = existing
            ?.let { translatingDomainErrors { it.withNotes(text, now) } }
            ?: translatingDomainErrors { DailyContext.first(date, now, notes = text) }
        dailyContextRepository.save(context)
        log.info("Daily context notes recorded [date={}]", date)
        return DailyContextView.fromDomain(context)
    }
}
