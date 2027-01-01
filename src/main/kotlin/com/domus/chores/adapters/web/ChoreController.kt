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
import com.domus.chores.core.UnknownHouseholdMemberException
import com.fasterxml.jackson.databind.JsonNode
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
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
import org.springframework.web.server.ResponseStatusException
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
    private val selectedMemberResolver: SelectedMemberResolver,
) {
    @GetMapping
    fun getChores(): List<ChoreResponse> =
        listChoresUseCase
            .getChores()
            .map { ChoreResponse.fromDomain(it, householdMembers) }

    @PostMapping
    fun addChore(
        @Valid @RequestBody request: ChoreRequest,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
    ) {
        createChoreUseCase.addChore(
            name = request.name,
            dueDate = request.dueDate,
            schedule = request.schedule.toDomain(),
            area = request.area.toDomain(),
            assigneeId = request.assigneeId,
            autoRotate = request.autoRotate,
            actorId = currentActor(httpRequest, httpResponse),
        )
    }

    @PostMapping("/{id}/complete")
    fun completeChore(
        @PathVariable id: UUID,
        @RequestBody(required = false) body: JsonNode?,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
    ) {
        if (body != null && !body.isNull && !body.isObject) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request body")
        }
        val actorId =
            if (body == null || body.isNull || !body.has("actorId")) {
                currentActor(httpRequest, httpResponse)
            } else {
                val actor = body.get("actorId")
                when {
                    actor.isNull -> {
                        null
                    }

                    actor.isTextual -> {
                        actor.asText()
                    }

                    else -> {
                        throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid actorId")
                    }
                }
            }
        completeChoreUseCase.completeChore(id, actorId)
    }

    @PostMapping("/{id}/rotate")
    fun rotateChore(
        @PathVariable id: UUID,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
    ): ChoreResponse =
        ChoreResponse.fromDomain(
            rotateChoreUseCase.rotate(id, currentActor(httpRequest, httpResponse)),
            householdMembers,
        )

    @GetMapping("/{id}/history")
    fun getChoreHistory(
        @PathVariable id: UUID,
    ): List<HistoryEventResponse> = HistoryEventResponse.fromDomain(getChoreHistoryUseCase.getHistory(id), householdMembers)

    @PutMapping("/{id}")
    fun updateChore(
        @PathVariable id: UUID,
        @Valid @RequestBody request: ChoreRequest,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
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
                    actorId = currentActor(httpRequest, httpResponse),
                ),
            householdMembers = householdMembers,
        )

    @DeleteMapping("/{id}")
    fun deleteChore(
        @PathVariable id: UUID,
        httpRequest: HttpServletRequest,
        httpResponse: HttpServletResponse,
    ) {
        deleteChoreUseCase.deleteChore(id, currentActor(httpRequest, httpResponse))
    }

    private fun currentActor(
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): String? = selectedMemberResolver.resolve(request, response).member?.id

    @ExceptionHandler(ChoreAlreadyExistsException::class)
    fun handleChoreAlreadyExists(): ResponseEntity<String> = ResponseEntity("Chore already exists", HttpStatus.CONFLICT)

    @ExceptionHandler(ChoreNotFoundException::class)
    fun handleChoreNotFound(): ResponseEntity<String> = ResponseEntity("Chore not found", HttpStatus.NOT_FOUND)

    @ExceptionHandler(UnknownAssigneeException::class)
    fun handleUnknownAssignee(exception: UnknownAssigneeException): ResponseEntity<String> =
        ResponseEntity("Unknown assignee: ${exception.assigneeId}", HttpStatus.BAD_REQUEST)

    @ExceptionHandler(UnknownHouseholdMemberException::class)
    fun handleUnknownHouseholdMember(): ResponseEntity<String> = ResponseEntity("Unknown household member", HttpStatus.BAD_REQUEST)
}
