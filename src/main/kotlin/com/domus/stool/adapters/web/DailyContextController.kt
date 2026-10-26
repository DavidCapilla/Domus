package com.domus.stool.adapters.web

import com.domus.stool.adapters.web.dto.RecordNotesRequest
import com.domus.stool.adapters.web.dto.RecordSleepQualityRequest
import com.domus.stool.adapters.web.dto.RecordStressRequest
import com.domus.stool.adapters.web.dto.RecordUnusualExerciseRequest
import com.domus.stool.application.DeleteDailyContextUseCase
import com.domus.stool.application.GetDailyContextUseCase
import com.domus.stool.application.ListDailyContextsUseCase
import com.domus.stool.application.RecordDailyContextNotesUseCase
import com.domus.stool.application.RecordSleepQualityUseCase
import com.domus.stool.application.RecordStressLevelUseCase
import com.domus.stool.application.RecordUnusualExerciseUseCase
import com.domus.stool.application.dto.DailyContextDto
import com.domus.stool.application.exception.NotFoundException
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
@RequestMapping("/api/stool/daily-contexts")
class DailyContextController(
    private val recordStressLevelUseCase: RecordStressLevelUseCase,
    private val recordSleepQualityUseCase: RecordSleepQualityUseCase,
    private val recordUnusualExerciseUseCase: RecordUnusualExerciseUseCase,
    private val recordDailyContextNotesUseCase: RecordDailyContextNotesUseCase,
    private val getDailyContextUseCase: GetDailyContextUseCase,
    private val listDailyContextsUseCase: ListDailyContextsUseCase,
    private val deleteDailyContextUseCase: DeleteDailyContextUseCase,
) {

    @GetMapping
    fun listDailyContexts(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate,
    ): List<DailyContextDto> =
        listDailyContextsUseCase.listDailyContexts(from, to)

    @GetMapping("/{date}")
    fun getDailyContext(@PathVariable date: LocalDate): DailyContextDto =
        getDailyContextUseCase.getDailyContext(date)
            ?: throw NotFoundException("DailyContext", date.toString())

    @PutMapping("/{date}/stress")
    fun recordStressLevel(
        @PathVariable date: LocalDate,
        @Valid @RequestBody request: RecordStressRequest,
    ): DailyContextDto =
        recordStressLevelUseCase.recordStressLevel(date, request.level)

    @PutMapping("/{date}/sleep-quality")
    fun recordSleepQuality(
        @PathVariable date: LocalDate,
        @Valid @RequestBody request: RecordSleepQualityRequest,
    ): DailyContextDto =
        recordSleepQualityUseCase.recordSleepQuality(date, request.quality)

    @PutMapping("/{date}/unusual-exercise")
    fun recordUnusualExercise(
        @PathVariable date: LocalDate,
        @Valid @RequestBody request: RecordUnusualExerciseRequest,
    ): DailyContextDto =
        recordUnusualExerciseUseCase.recordUnusualExercise(date, request.unusualExercise)

    @PutMapping("/{date}/notes")
    fun recordNotes(
        @PathVariable date: LocalDate,
        @Valid @RequestBody request: RecordNotesRequest,
    ): ResponseEntity<DailyContextDto> {
        val context = recordDailyContextNotesUseCase.recordDailyContextNotes(date, request.notes)
        return context
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.noContent().build()
    }

    @DeleteMapping("/{date}")
    fun deleteDailyContext(@PathVariable date: LocalDate): ResponseEntity<Void> {
        deleteDailyContextUseCase.deleteDailyContext(date)
        return ResponseEntity.noContent().build()
    }
}
