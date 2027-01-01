package com.domus.chores.adapters.web

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.ui.Model

@Component
class SelectedMemberModelAttributes(
    private val selectedMemberResolver: SelectedMemberResolver,
) {
    fun populate(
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
