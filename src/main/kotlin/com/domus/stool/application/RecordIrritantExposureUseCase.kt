package com.domus.stool.application

import com.domus.stool.application.dto.IrritantExposureView
import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposure
import com.domus.stool.core.IrritantExposureId
import com.domus.stool.core.IrritantExposureRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

@Service
class RecordIrritantExposureUseCase(
    private val irritantExposureRepository: IrritantExposureRepository,
    private val clock: Clock,
) {

    companion object {
        private val log = LoggerFactory.getLogger(RecordIrritantExposureUseCase::class.java)
    }

    fun recordIrritantExposure(
        date: LocalDate,
        irritant: Irritant,
        state: ExposureState,
    ): IrritantExposureView {
        val now = clock.instant()
        val exposure = irritantExposureRepository.findByDateAndIrritant(date, irritant)
            ?.changeState(state, now)
            ?: IrritantExposure.record(
                id = IrritantExposureId(UUID.randomUUID()),
                date = date,
                irritant = irritant,
                state = state,
                now = now,
            )
        irritantExposureRepository.save(exposure)
        log.info("Irritant exposure recorded [date={}, irritant={}, state={}]", date, irritant, state)
        return IrritantExposureView.fromDomain(exposure)
    }
}
