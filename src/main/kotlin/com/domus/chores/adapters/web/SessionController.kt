package com.domus.chores.adapters.web

import com.domus.chores.adapters.web.dto.SessionResponse
import com.domus.chores.adapters.web.dto.SetSelectedMemberRequest
import com.domus.chores.core.UnknownHouseholdMemberException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/session")
class SessionController(
    private val selectedMemberResolver: SelectedMemberResolver,
) {
    @GetMapping
    fun getSession(
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): SessionResponse = SessionResponse(selectedMemberResolver.resolve(request, response).member)

    @PutMapping("/user")
    fun setSelectedMember(
        @RequestBody payload: SetSelectedMemberRequest,
        response: HttpServletResponse,
    ): SessionResponse = SessionResponse(selectedMemberResolver.set(response, payload.memberId))

    @ExceptionHandler(UnknownHouseholdMemberException::class)
    fun handleUnknownMember(): ResponseEntity<String> = ResponseEntity("Unknown household member", HttpStatus.BAD_REQUEST)
}
