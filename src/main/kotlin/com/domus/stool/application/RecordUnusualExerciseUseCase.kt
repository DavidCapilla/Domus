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
class RecordUnusualExerciseUseCase(
    private val dailyContextRepository: DailyContextRepository,
    private val clock: Clock,
) {

    companion object {
        private val log = LoggerFactory.getLogger(RecordUnusualExerciseUseCase::class.java)
    }

    fun recordUnusualExercise(date: LocalDate, unusualExercise: Boolean): DailyContextView {
        val now = clock.instant()
        val context = dailyContextRepository.findByDate(date)
            ?.let { translatingDomainErrors { it.withUnusualExercise(unusualExercise, now) } }
            ?: translatingDomainErrors {
                DailyContext.first(date, now, unusualExercise = unusualExercise)
            }
        dailyContextRepository.save(context)
        log.info("Unusual exercise recorded [date={}, unusualExercise={}]", date, unusualExercise)
        return DailyContextView.fromDomain(context)
    }
}
