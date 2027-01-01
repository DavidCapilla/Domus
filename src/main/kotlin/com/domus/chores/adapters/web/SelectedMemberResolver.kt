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
    fun resolve(
        request: HttpServletRequest,
        response: HttpServletResponse? = null,
    ): SelectedMemberState {
        val raw = cookies.read(request) ?: return SelectedMemberState(member = null, promptDismissed = false)
        val member = householdMembers.byId(raw)
        if (member != null) {
            response?.let { cookies.write(it, member.id) }
            return SelectedMemberState(member = member, promptDismissed = false)
        }
        return SelectedMemberState(
            member = null,
            promptDismissed = raw == SelectedMemberCookies.NONE_VALUE,
        )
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
