package com.domus.chores.adapters.web

import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(SessionWebController::class)
@Import(SessionTestConfig::class)
class SessionWebControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `sets the member cookie and asks htmx to refresh`() {
        mockMvc
            .perform(post("/session/user").header("HX-Request", "true").param("memberId", "partner"))
            .andExpect(status().isOk)
            .andExpect(header().string("HX-Refresh", "true"))
            .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=partner")))
            .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
    }

    @Test
    fun `blank member clears the selection with the dismissed sentinel`() {
        mockMvc
            .perform(post("/session/user").header("HX-Request", "true").param("memberId", ""))
            .andExpect(status().isOk)
            .andExpect(header().string("HX-Refresh", "true"))
            .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=none")))
    }

    @Test
    fun `unknown member shows a toast and sets no cookie`() {
        mockMvc
            .perform(post("/session/user").header("HX-Request", "true").param("memberId", "ghost"))
            .andExpect(status().isOk)
            .andExpect(header().doesNotExist("HX-Refresh"))
            .andExpect(header().doesNotExist("Set-Cookie"))
            .andExpect(header().string("HX-Trigger", containsString("Unknown member")))
    }

    @Nested
    inner class PlainFormFallback {
        @Test
        fun `redirects back to returnTo after setting a member`() {
            mockMvc
                .perform(post("/session/user").param("memberId", "david").param("returnTo", "/shopping"))
                .andExpect(status().isSeeOther)
                .andExpect(header().string("Location", "/shopping"))
                .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=david")))
        }

        @Test
        fun `redirects to root when returnTo is absent`() {
            mockMvc
                .perform(post("/session/user").param("memberId", "david"))
                .andExpect(status().isSeeOther)
                .andExpect(header().string("Location", "/"))
        }

        @Test
        fun `rejects an absolute external returnTo`() {
            mockMvc
                .perform(post("/session/user").param("memberId", "david").param("returnTo", "//evil.example"))
                .andExpect(status().isSeeOther)
                .andExpect(header().string("Location", "/"))
        }

        @Test
        fun `rejects a backslash external returnTo`() {
            mockMvc
                .perform(post("/session/user").param("memberId", "david").param("returnTo", "/\\evil.example"))
                .andExpect(status().isSeeOther)
                .andExpect(header().string("Location", "/"))
        }

        @Test
        fun `rejects a control character in returnTo`() {
            mockMvc
                .perform(post("/session/user").param("memberId", "david").param("returnTo", "/\t/evil.example"))
                .andExpect(status().isSeeOther)
                .andExpect(header().string("Location", "/"))
        }
    }
}
