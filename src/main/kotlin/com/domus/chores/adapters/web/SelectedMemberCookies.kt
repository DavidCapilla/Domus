package com.domus.chores.adapters.web

import com.domus.chores.adapters.config.SessionProperties
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseCookie
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class SelectedMemberCookies(
    private val properties: SessionProperties,
) {
    companion object {
        const val NONE_VALUE = "none"
    }

    fun read(request: HttpServletRequest): String? = request.cookies?.firstOrNull { it.name == properties.cookieName }?.value

    fun write(
        response: HttpServletResponse,
        value: String,
    ) {
        val cookie =
            ResponseCookie
                .from(properties.cookieName, value)
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(properties.maxAgeDays))
                .build()
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString())
    }

    fun clear(response: HttpServletResponse) = write(response, NONE_VALUE)
}
