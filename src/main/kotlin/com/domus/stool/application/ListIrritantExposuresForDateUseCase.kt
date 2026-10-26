package com.domus.stool.application

import com.domus.stool.application.dto.IrritantExposureView
import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposureRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ListIrritantExposuresForDateUseCase(
    private val irritantExposureRepository: IrritantExposureRepository,
) {

    fun listIrritantExposuresForDate(date: LocalDate): List<IrritantExposureView> {
        val stored = irritantExposureRepository.findByDate(date).associateBy { it.irritant }
        return Irritant.entries.map { irritant ->
            stored[irritant]?.let(IrritantExposureView::fromDomain)
                ?: IrritantExposureView.unknown(date, irritant)
        }
    }
}
