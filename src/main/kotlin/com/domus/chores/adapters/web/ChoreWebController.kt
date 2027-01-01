package com.domus.chores.adapters.web

import com.domus.chores.adapters.web.dto.AreaDto
import com.domus.chores.adapters.web.dto.ChoreResponse
import com.domus.chores.adapters.web.dto.DashboardResponse
import com.domus.chores.adapters.web.dto.HistoryEventResponse
import com.domus.chores.adapters.web.dto.toDomain
import com.domus.chores.application.CompleteChoreUseCase
import com.domus.chores.application.CreateChoreUseCase
import com.domus.chores.application.DeleteChoreUseCase
import com.domus.chores.application.GetChoreHistoryUseCase
import com.domus.chores.application.GetChoreUseCase
import com.domus.chores.application.GetDashboardUseCase
import com.domus.chores.application.RotateChoreUseCase
import com.domus.chores.application.UpdateChoreUseCase
import com.domus.chores.core.ChoreAlreadyExistsException
import com.domus.chores.core.ChoreNotFoundException
import com.domus.chores.core.UnknownAssigneeException
import com.domus.chores.core.UnknownHouseholdMemberException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestParam
import java.time.LocalDate
import java.util.UUID

@Controller
class ChoreWebController(
    private val getChoreUseCase: GetChoreUseCase,
    private val getDashboardUseCase: GetDashboardUseCase,
    private val createChoreUseCase: CreateChoreUseCase,
    private val updateChoreUseCase: UpdateChoreUseCase,
    private val completeChoreUseCase: CompleteChoreUseCase,
    private val deleteChoreUseCase: DeleteChoreUseCase,
    private val rotateChoreUseCase: RotateChoreUseCase,
    private val getChoreHistoryUseCase: GetChoreHistoryUseCase,
    private val householdMembers: HouseholdMembersView,
    private val selectedMemberResolver: SelectedMemberResolver,
) {
    @ModelAttribute("today")
    fun today(): LocalDate = LocalDate.now()

    @ModelAttribute("dashboard")
    fun dashboard(): DashboardResponse = DashboardResponse.fromDomain(getDashboardUseCase.getDashboard(), householdMembers)

    @ModelAttribute("areas")
    fun areas(): Array<AreaDto> = AreaDto.entries.toTypedArray()

    @GetMapping("/")
    fun index(): String = "dashboard/page"

    @GetMapping("/chores")
    fun getChores(): String = "dashboard/list :: chore-list"

    @PostMapping("/chores")
    fun addChore(
        @ModelAttribute form: ChoreForm,
        model: Model,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): String {
        if (form.name.isBlank()) {
            toast(response, "Name is required")
            return "dashboard/list :: chore-list"
        }
        val schedule =
            try {
                form.toSchedule()
            } catch (e: IllegalArgumentException) {
                toast(response, e.message ?: "Invalid schedule")
                return "dashboard/list :: chore-list"
            }
        try {
            createChoreUseCase.addChore(
                name = form.name,
                dueDate = form.dueDate,
                schedule = schedule,
                area = form.area.toDomain(),
                assigneeId = form.assigneeId,
                autoRotate = form.autoRotate ?: false,
                actorId = currentActor(request, response),
            )
        } catch (e: ChoreAlreadyExistsException) {
            toast(response, "A chore with this name already exists")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        } catch (e: UnknownAssigneeException) {
            toast(response, "Unknown assignee")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        }
        model.addAttribute("dashboard", dashboard())
        return "dashboard/list :: chore-list"
    }

    @GetMapping("/chores/{id}/edit")
    fun editChoreForm(
        @PathVariable id: UUID,
        model: Model,
    ): String {
        val chore = getChoreUseCase.getChore(id)
        if (chore == null) {
            model.addAttribute("error", "Chore not found")
            return "fragments/error :: error-message"
        }
        model.addAttribute("chore", ChoreResponse.fromDomain(chore, householdMembers))
        return "dashboard/edit-chore :: chore-edit"
    }

    @GetMapping("/chores/{id}/detail")
    fun choreDetail(
        @PathVariable id: UUID,
        model: Model,
    ): String {
        val chore = getChoreUseCase.getChore(id)
        if (chore == null) {
            model.addAttribute("error", "Chore not found")
            return "fragments/error :: error-message"
        }
        model.addAttribute("chore", ChoreResponse.fromDomain(chore, householdMembers))
        model.addAttribute(
            "history",
            HistoryEventResponse.fromDomain(getChoreHistoryUseCase.getHistory(id), householdMembers),
        )
        return "dashboard/detail-chore :: chore-detail"
    }

    @PutMapping("/chores/{id}")
    fun updateChore(
        @PathVariable id: UUID,
        @ModelAttribute form: ChoreUpdateForm,
        model: Model,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): String {
        if (form.name.isBlank()) {
            toast(response, "Name is required")
            return "dashboard/list :: chore-list"
        }
        val schedule =
            try {
                form.toSchedule()
            } catch (e: IllegalArgumentException) {
                toast(response, e.message ?: "Invalid schedule")
                return "dashboard/list :: chore-list"
            }
        try {
            updateChoreUseCase.updateChore(
                id = id,
                name = form.name,
                dueDate = form.dueDate,
                schedule = schedule,
                area = form.area.toDomain(),
                assigneeId = form.assigneeId,
                autoRotate = form.autoRotate ?: false,
                actorId = currentActor(request, response),
            )
        } catch (e: ChoreAlreadyExistsException) {
            toast(response, "A chore with this name already exists")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        } catch (e: ChoreNotFoundException) {
            toast(response, "Chore not found.")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        } catch (e: UnknownAssigneeException) {
            toast(response, "Unknown assignee")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        }
        model.addAttribute("dashboard", dashboard())
        return "dashboard/list :: chore-list"
    }

    @PostMapping("/chores/{id}/rotate")
    fun rotateChore(
        @PathVariable id: UUID,
        model: Model,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): String {
        try {
            rotateChoreUseCase.rotate(id, currentActor(request, response))
        } catch (e: ChoreNotFoundException) {
            toast(response, "Chore not found.")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        }
        model.addAttribute("dashboard", dashboard())
        return "dashboard/list :: chore-list"
    }

    @GetMapping("/chores/{id}/complete")
    fun completeChoreForm(
        @PathVariable id: UUID,
        model: Model,
    ): String {
        val chore = getChoreUseCase.getChore(id)
        if (chore == null) {
            model.addAttribute("error", "Chore not found")
            return "fragments/error :: error-message"
        }
        model.addAttribute("chore", ChoreResponse.fromDomain(chore, householdMembers))
        return "dashboard/complete-chore :: complete-form"
    }

    @PostMapping("/chores/{id}/complete")
    fun completeChore(
        @PathVariable id: UUID,
        @RequestParam(required = false) actorId: String?,
        model: Model,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): String {
        val resolvedActorId = if (actorId == null) currentActor(request, response) else actorId
        try {
            completeChoreUseCase.completeChore(id, resolvedActorId)
        } catch (e: UnknownHouseholdMemberException) {
            toast(response, "Unknown member")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        } catch (e: ChoreNotFoundException) {
            toast(response, "Chore not found.")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        }
        model.addAttribute("dashboard", dashboard())
        return "dashboard/list :: chore-list"
    }

    @DeleteMapping("/chores/{id}")
    fun deleteChore(
        @PathVariable id: UUID,
        model: Model,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): String {
        try {
            deleteChoreUseCase.deleteChore(id, currentActor(request, response))
        } catch (e: ChoreNotFoundException) {
            toast(response, "Chore not found.")
            model.addAttribute("dashboard", dashboard())
            return "dashboard/list :: chore-list"
        }
        model.addAttribute("dashboard", dashboard())
        return "dashboard/list :: chore-list"
    }

    private fun currentActor(
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): String? = selectedMemberResolver.resolve(request, response).member?.id

    private fun toast(
        response: HttpServletResponse,
        message: String,
    ) {
        response.addHeader("HX-Trigger", """{"showToast":"$message"}""")
    }
}
