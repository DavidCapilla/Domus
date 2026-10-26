package com.domus.stool.adapters.web

import com.domus.stool.adapters.web.dto.RecordIrritantExposureRequest
import com.domus.stool.application.ListIrritantExposuresForDateUseCase
import com.domus.stool.application.ListIrritantExposuresUseCase
import com.domus.stool.application.RecordIrritantExposureUseCase
import com.domus.stool.application.RemoveIrritantExposureUseCase
import com.domus.stool.application.dto.IrritantExposureDto
import com.domus.stool.core.Irritant
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/stool/irritant-exposures")
class IrritantExposureController(
    private val recordIrritantExposureUseCase: RecordIrritantExposureUseCase,
    private val removeIrritantExposureUseCase: RemoveIrritantExposureUseCase,
    private val listIrritantExposuresForDateUseCase: ListIrritantExposuresForDateUseCase,
    private val listIrritantExposuresUseCase: ListIrritantExposuresUseCase,
) {

    @GetMapping
    fun listIrritantExposures(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate,
    ): List<IrritantExposureDto> =
        listIrritantExposuresUseCase.listIrritantExposures(from, to)

    @GetMapping("/{date}")
    fun listIrritantExposuresForDate(@PathVariable date: LocalDate): List<IrritantExposureDto> =
        listIrritantExposuresForDateUseCase.listIrritantExposuresForDate(date)

    @PutMapping("/{date}/{irritant}")
    fun recordIrritantExposure(
        @PathVariable date: LocalDate,
        @PathVariable irritant: Irritant,
        @Valid @RequestBody request: RecordIrritantExposureRequest,
    ): IrritantExposureDto =
        recordIrritantExposureUseCase.recordIrritantExposure(date, irritant, request.state)

    @DeleteMapping("/{date}/{irritant}")
    fun removeIrritantExposure(
        @PathVariable date: LocalDate,
        @PathVariable irritant: Irritant,
    ): ResponseEntity<Void> {
        removeIrritantExposureUseCase.removeIrritantExposure(date, irritant)
        return ResponseEntity.noContent().build()
    }
}
