package com.domus.stool.application

import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposureRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class RemoveIrritantExposureUseCase(
    private val irritantExposureRepository: IrritantExposureRepository,
) {

    companion object {
        private val log = LoggerFactory.getLogger(RemoveIrritantExposureUseCase::class.java)
    }

    fun removeIrritantExposure(date: LocalDate, irritant: Irritant) {
        irritantExposureRepository.deleteByDateAndIrritant(date, irritant)
        log.info("Irritant exposure removed [date={}, irritant={}]", date, irritant)
    }
}
