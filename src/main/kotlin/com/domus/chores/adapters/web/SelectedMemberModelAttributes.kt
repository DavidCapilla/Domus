package com.domus.chores.adapters.web

import com.domus.chores.adapters.web.dto.HouseholdMemberDto
import com.domus.shopping.adapters.web.ShoppingWebController
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ModelAttribute

@ControllerAdvice(assignableTypes = [ChoreWebController::class, ShoppingWebController::class])
class SelectedMemberModelAttributes(
    private val householdMembers: HouseholdMembersView,
    private val selectedMemberResolver: SelectedMemberResolver,
) {
    @ModelAttribute("members")
    fun members(): List<HouseholdMemberDto> = householdMembers.all()

    @ModelAttribute
    fun selectedMemberAttributes(
        model: Model,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ) {
        val state = selectedMemberResolver.resolve(request, response)
        model.addAttribute("selectedMember", state.member)
        model.addAttribute("showMemberPrompt", state.showMemberPrompt)
        model.addAttribute("currentPath", request.requestURI)
    }
}
