package com.domus.stool.adapters.web

import com.domus.stool.adapters.web.dto.BowelMovementCreatedResponse
import com.domus.stool.adapters.web.dto.BowelMovementRequest
import com.domus.stool.application.DeleteBowelMovementUseCase
import com.domus.stool.application.GetBowelMovementUseCase
import com.domus.stool.application.ListBowelMovementsUseCase
import com.domus.stool.application.LogBowelMovementUseCase
import com.domus.stool.application.UpdateBowelMovementUseCase
import com.domus.stool.application.dto.BowelMovementDto
import com.domus.stool.application.exception.BowelMovementNotFoundException
import com.domus.stool.core.BowelMovementId
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.net.URI
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/api/stool/bowel-movements")
class BowelMovementController(
    private val logBowelMovementUseCase: LogBowelMovementUseCase,
    private val getBowelMovementUseCase: GetBowelMovementUseCase,
    private val listBowelMovementsUseCase: ListBowelMovementsUseCase,
    private val updateBowelMovementUseCase: UpdateBowelMovementUseCase,
    private val deleteBowelMovementUseCase: DeleteBowelMovementUseCase,
) {

    @GetMapping
    fun listBowelMovements(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) from: Instant,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) to: Instant,
    ): List<BowelMovementDto> =
        listBowelMovementsUseCase.listBowelMovements(from, to)

    @GetMapping("/{id}")
    fun getBowelMovement(@PathVariable id: UUID): BowelMovementDto {
        val bowelMovementId = BowelMovementId(id)
        return getBowelMovementUseCase.getBowelMovement(bowelMovementId)
            ?: throw BowelMovementNotFoundException(bowelMovementId)
    }

    @PostMapping
    fun logBowelMovement(
        @Valid @RequestBody request: BowelMovementRequest,
    ): ResponseEntity<BowelMovementCreatedResponse> {
        val id = logBowelMovementUseCase.logBowelMovement(
            occurredAt = request.occurredAt,
            stoolForm = request.stoolForm,
            urgency = request.urgency,
            explosive = request.explosive,
            wipesNeeded = request.wipesNeeded,
            floating = request.floating,
            mucusObserved = request.mucusObserved,
            odor = request.odor,
            bloating = request.bloating,
            notes = request.notes,
        )
        val location = URI.create("/api/stool/bowel-movements/${id.value}")
        return ResponseEntity.created(location).body(BowelMovementCreatedResponse(id.value.toString()))
    }

    @PutMapping("/{id}")
    fun updateBowelMovement(
        @PathVariable id: UUID,
        @Valid @RequestBody request: BowelMovementRequest,
    ): BowelMovementDto =
        updateBowelMovementUseCase.updateBowelMovement(
            id = BowelMovementId(id),
            occurredAt = request.occurredAt,
            stoolForm = request.stoolForm,
            urgency = request.urgency,
            explosive = request.explosive,
            wipesNeeded = request.wipesNeeded,
            floating = request.floating,
            mucusObserved = request.mucusObserved,
            odor = request.odor,
            bloating = request.bloating,
            notes = request.notes,
        )

    @DeleteMapping("/{id}")
    fun deleteBowelMovement(@PathVariable id: UUID): ResponseEntity<Void> {
        deleteBowelMovementUseCase.deleteBowelMovement(BowelMovementId(id))
        return ResponseEntity.noContent().build()
    }
}
