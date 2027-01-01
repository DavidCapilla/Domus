package com.domus.chores.adapters.web

import com.domus.chores.adapters.web.dto.HouseholdMemberDto
import com.domus.chores.core.UnknownHouseholdMemberException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component

data class SelectedMemberState(
    val member: HouseholdMemberDto?,
    val promptDismissed: Boolean,
) {
    val showMemberPrompt: Boolean get() = member == null && !promptDismissed
}

@Component
class SelectedMemberResolver(
    private val householdMembers: HouseholdMembersView,
    private val cookies: SelectedMemberCookies,
) {
    companion object {
        private const val STATE_ATTRIBUTE = "com.domus.selectedMemberState"
        private const val RENEWED_ATTRIBUTE = "com.domus.selectedMemberRenewed"
    }

    fun resolve(
        request: HttpServletRequest,
        response: HttpServletResponse? = null,
    ): SelectedMemberState {
        val state = state(request)
        if (response != null && state.member != null && request.getAttribute(RENEWED_ATTRIBUTE) == null) {
            cookies.write(response, state.member.id)
            request.setAttribute(RENEWED_ATTRIBUTE, true)
        }
        return state
    }

    private fun state(request: HttpServletRequest): SelectedMemberState {
        (request.getAttribute(STATE_ATTRIBUTE) as? SelectedMemberState)?.let { return it }
        val raw = cookies.read(request)
        val state =
            when {
                raw == null -> {
                    SelectedMemberState(member = null, promptDismissed = false)
                }

                else -> {
                    val member = householdMembers.byId(raw)
                    if (member != null) {
                        SelectedMemberState(member = member, promptDismissed = false)
                    } else {
                        SelectedMemberState(
                            member = null,
                            promptDismissed = raw == SelectedMemberCookies.NONE_VALUE,
                        )
                    }
                }
            }
        request.setAttribute(STATE_ATTRIBUTE, state)
        return state
    }

    fun set(
        response: HttpServletResponse,
        memberId: String?,
    ): HouseholdMemberDto? {
        if (memberId.isNullOrBlank()) {
            cookies.clear(response)
            return null
        }
        val member = householdMembers.byId(memberId) ?: throw UnknownHouseholdMemberException(memberId)
        cookies.write(response, member.id)
        return member
    }
}
