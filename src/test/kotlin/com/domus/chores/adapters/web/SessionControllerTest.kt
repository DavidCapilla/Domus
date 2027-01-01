package com.domus.chores.adapters.web

import jakarta.servlet.http.Cookie
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.nullValue
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(SessionController::class)
@Import(SessionTestConfig::class)
class SessionControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Nested
    inner class GetSession {
        @Test
        fun `returns null when no cookie is present`() {
            mockMvc
                .perform(get("/api/session"))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.member").value(nullValue()))
                .andExpect(header().doesNotExist("Set-Cookie"))
        }

        @Test
        fun `returns the selected member and renews the cookie`() {
            mockMvc
                .perform(get("/api/session").cookie(Cookie("domus.selected-user", "david")))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.member.id").value("david"))
                .andExpect(jsonPath("$.member.displayName").value("David"))
                .andExpect(jsonPath("$.member.emoji").value("🙂"))
                .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=david")))
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=2592000")))
                .andExpect(header().string("Set-Cookie", containsString("Path=/")))
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", containsString("SameSite=Lax")))
        }

        @Test
        fun `returns null for the dismissed sentinel without renewing`() {
            mockMvc
                .perform(get("/api/session").cookie(Cookie("domus.selected-user", "none")))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.member").value(nullValue()))
                .andExpect(header().doesNotExist("Set-Cookie"))
        }

        @Test
        fun `returns null for a stale unknown member without error`() {
            mockMvc
                .perform(get("/api/session").cookie(Cookie("domus.selected-user", "ghost")))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.member").value(nullValue()))
                .andExpect(header().doesNotExist("Set-Cookie"))
        }
    }

    @Nested
    inner class SetSelectedMember {
        @Test
        fun `sets the selected member and returns it`() {
            mockMvc
                .perform(put("/api/session/user").contentType(MediaType.APPLICATION_JSON).content("""{"memberId":"partner"}"""))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.member.id").value("partner"))
                .andExpect(jsonPath("$.member.displayName").value("Partner"))
                .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=partner")))
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=2592000")))
                .andExpect(header().string("Set-Cookie", containsString("HttpOnly")))
                .andExpect(header().string("Set-Cookie", containsString("SameSite=Lax")))
        }

        @Test
        fun `clears the selection with an explicit null`() {
            mockMvc
                .perform(put("/api/session/user").contentType(MediaType.APPLICATION_JSON).content("""{"memberId":null}"""))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.member").value(nullValue()))
                .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=none")))
        }

        @Test
        fun `clears the selection when memberId is omitted`() {
            mockMvc
                .perform(put("/api/session/user").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.member").value(nullValue()))
                .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=none")))
        }

        @Test
        fun `rejects an unknown member id`() {
            mockMvc
                .perform(put("/api/session/user").contentType(MediaType.APPLICATION_JSON).content("""{"memberId":"ghost"}"""))
                .andExpect(status().isBadRequest)
                .andExpect(header().doesNotExist("Set-Cookie"))
                .andExpect(content().string(containsString("Unknown household member")))
        }
    }
}
