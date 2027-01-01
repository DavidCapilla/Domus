package com.domus.chores.adapters.web

import com.domus.chores.core.UnknownHouseholdMemberException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import java.net.URI

@Controller
class SessionWebController(
    private val selectedMemberResolver: SelectedMemberResolver,
) {
    @PostMapping("/session/user")
    fun setSelectedMember(
        @RequestParam(defaultValue = "") memberId: String,
        @RequestParam(defaultValue = "/") returnTo: String,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): ResponseEntity<Void> {
        val target = safeReturnTo(returnTo)
        val isHtmx = request.getHeader("HX-Request") == "true"
        return try {
            selectedMemberResolver.set(response, memberId.takeIf { it.isNotBlank() })
            if (isHtmx) {
                ResponseEntity.ok().header("HX-Refresh", "true").build()
            } else {
                redirect(target)
            }
        } catch (_: UnknownHouseholdMemberException) {
            response.addHeader("HX-Trigger", """{"showToast":"Unknown member"}""")
            if (isHtmx) {
                ResponseEntity.ok().build()
            } else {
                redirect(target)
            }
        }
    }

    private fun redirect(target: String): ResponseEntity<Void> =
        ResponseEntity.status(HttpStatus.SEE_OTHER).location(URI.create(target)).build()

    private fun safeReturnTo(returnTo: String): String {
        val safe =
            returnTo.startsWith("/") &&
                !returnTo.startsWith("//") &&
                '\\' !in returnTo &&
                returnTo.none { it.isISOControl() }
        return if (safe) returnTo else "/"
    }
}
