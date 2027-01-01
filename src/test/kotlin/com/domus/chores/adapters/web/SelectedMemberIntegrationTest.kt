package com.domus.chores.adapters.web

import com.domus.chores.adapters.config.SessionProperties
import jakarta.servlet.http.Cookie
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.nullValue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class SelectedMemberIntegrationTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var sessionProperties: SessionProperties

    @Test
    fun `binds session properties from configuration`() {
        assertThat(sessionProperties.cookieName).isEqualTo("domus.selected-user")
        assertThat(sessionProperties.maxAgeDays).isEqualTo(30)
    }

    @Test
    fun `sets reads and clears the selected member through the api`() {
        mockMvc
            .perform(put("/api/session/user").contentType(MediaType.APPLICATION_JSON).content("""{"memberId":"partner"}"""))
            .andExpect(status().isOk)
            .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=partner")))
            .andExpect(jsonPath("$.member.id").value("partner"))

        mockMvc
            .perform(get("/api/session").cookie(Cookie("domus.selected-user", "partner")))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.member.id").value("partner"))

        mockMvc
            .perform(put("/api/session/user").contentType(MediaType.APPLICATION_JSON).content("""{"memberId":null}"""))
            .andExpect(status().isOk)
            .andExpect(header().string("Set-Cookie", containsString("domus.selected-user=none")))
            .andExpect(jsonPath("$.member").value(nullValue()))
    }

    @Test
    fun `dashboard renders the switcher prompt and combined filter for the selected member`() {
        mockMvc
            .perform(get("/"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("id=\"member-prompt\"")))
            .andExpect(content().string(containsString("data-default-assignee-filter=\"ALL\"")))

        mockMvc
            .perform(get("/").cookie(Cookie("domus.selected-user", "david")))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("data-default-assignee-filter=\"MINE_AND_UNASSIGNED\"")))
            .andExpect(content().string(containsString("🙂 David + Unassigned")))
            .andExpect(content().string(containsString("selected=\"selected\">🙂 David</option>")))
    }
}
