package com.domus.chores.adapters.web

import com.domus.chores.adapters.web.dto.ChoreRequest
import com.domus.chores.adapters.web.dto.ChoreResponse
import com.domus.chores.adapters.web.dto.HistoryEventResponse
import com.domus.chores.adapters.web.dto.toDomain
import com.domus.chores.application.CompleteChoreUseCase
import com.domus.chores.application.CreateChoreUseCase
import com.domus.chores.application.DeleteChoreUseCase
import com.domus.chores.application.GetChoreHistoryUseCase
import com.domus.chores.application.ListChoresUseCase
import com.domus.chores.application.RotateChoreUseCase
import com.domus.chores.application.UpdateChoreUseCase
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.UnknownAssigneeException
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/chores")
class ChoreController(
    private val listChoresUseCase: ListChoresUseCase,
    private val createChoreUseCase: CreateChoreUseCase,
    private val updateChoreUseCase: UpdateChoreUseCase,
    private val completeChoreUseCase: CompleteChoreUseCase,
    private val deleteChoreUseCase: DeleteChoreUseCase,
    private val rotateChoreUseCase: RotateChoreUseCase,
    private val getChoreHistoryUseCase: GetChoreHistoryUseCase,
    private val householdMembers: HouseholdMembersView,
) {
    @GetMapping
    fun getChores(): List<ChoreResponse> =
        listChoresUseCase
            .getChores()
            .map { ChoreResponse.fromDomain(it, householdMembers) }

    @PostMapping
    fun addChore(
        @Valid @RequestBody request: ChoreRequest,
    ) {
        createChoreUseCase.addChore(
            name = request.name,
            dueDate = request.dueDate,
            schedule = request.schedule.toDomain(),
            area = request.area.toDomain(),
            assigneeId = request.assigneeId,
            autoRotate = request.autoRotate,
        )
    }

    @PostMapping("/{id}/complete")
    fun completeChore(
        @PathVariable id: UUID,
    ) {
        completeChoreUseCase.completeChore(id)
    }

    @PostMapping("/{id}/rotate")
    fun rotateChore(
        @PathVariable id: UUID,
    ): ChoreResponse = ChoreResponse.fromDomain(rotateChoreUseCase.rotate(id), householdMembers)

    @GetMapping("/{id}/history")
    fun getChoreHistory(
        @PathVariable id: UUID,
    ): List<HistoryEventResponse> = HistoryEventResponse.fromDomain(getChoreHistoryUseCase.getHistory(id), householdMembers)

    @PutMapping("/{id}")
    fun updateChore(
        @PathVariable id: UUID,
        @Valid @RequestBody request: ChoreRequest,
    ): ChoreResponse =
        ChoreResponse.fromDomain(
            chore =
                updateChoreUseCase.updateChore(
                    id = id,
                    name = request.name,
                    dueDate = request.dueDate,
                    schedule = request.schedule.toDomain(),
                    area = request.area.toDomain(),
                    assigneeId = request.assigneeId,
                    autoRotate = request.autoRotate,
                ),
            householdMembers = householdMembers,
        )

    @DeleteMapping("/{id}")
    fun deleteChore(
        @PathVariable id: UUID,
    ) {
        deleteChoreUseCase.deleteChore(id)
    }

    @ExceptionHandler(ChoreAlreadyExistsException::class)
    fun handleChoreAlreadyExists(): ResponseEntity<String> = ResponseEntity("Chore already exists", HttpStatus.CONFLICT)

    @ExceptionHandler(ChoreNotFoundException::class)
    fun handleChoreNotFound(): ResponseEntity<String> = ResponseEntity("Chore not found", HttpStatus.NOT_FOUND)

    @ExceptionHandler(UnknownAssigneeException::class)
    fun handleUnknownAssignee(exception: UnknownAssigneeException): ResponseEntity<String> =
        ResponseEntity("Unknown assignee: ${exception.assigneeId}", HttpStatus.BAD_REQUEST)
}
