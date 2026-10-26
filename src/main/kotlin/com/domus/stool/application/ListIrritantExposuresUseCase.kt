package com.domus.stool.application

import com.domus.stool.application.dto.IrritantExposureView
import com.domus.stool.core.IrritantExposureRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class ListIrritantExposuresUseCase(
    private val irritantExposureRepository: IrritantExposureRepository,
) {

    fun listIrritantExposures(from: LocalDate, to: LocalDate): List<IrritantExposureView> =
        irritantExposureRepository.findByDateBetween(from, to)
            .sortedWith(compareBy({ it.date }, { it.irritant.ordinal }))
            .map(IrritantExposureView::fromDomain)
}
