package com.domus.stool.adapters.web

import com.domus.stool.application.DEFAULT_DATE
import com.domus.stool.application.InMemoryDailyContextRepository
import com.domus.stool.application.dailyContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(DailyContextController::class)
@Import(StoolControllerTestConfig::class)
class DailyContextControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: InMemoryDailyContextRepository

    private val date = DEFAULT_DATE.toString()
    private val missingDate = DEFAULT_DATE.plusDays(1).toString()

    @BeforeEach
    fun setUp() {
        repository.reset()
        repository.save(dailyContext(date = DEFAULT_DATE, stressLevel = 3))
    }

    @Test
    fun `list returns daily contexts in range`() {
        mockMvc.perform(
            get("/api/stool/daily-contexts")
                .param("from", date)
                .param("to", date)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].stressLevel").value(3))
    }

    @Test
    fun `get returns daily context`() {
        mockMvc.perform(get("/api/stool/daily-contexts/{date}", date))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.date").value(date))
            .andExpect(jsonPath("$.stressLevel").value(3))
    }

    @Test
    fun `get returns 404 for unknown daily context`() {
        mockMvc.perform(get("/api/stool/daily-contexts/{date}", missingDate))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `record stress returns updated context`() {
        mockMvc.perform(
            put("/api/stool/daily-contexts/{date}/stress", date)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"level":4}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.stressLevel").value(4))
    }

    @Test
    fun `record stress returns 400 for invalid level`() {
        mockMvc.perform(
            put("/api/stool/daily-contexts/{date}/stress", date)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"level":6}""")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.field").value("level"))
    }

    @Test
    fun `record sleep quality returns updated context`() {
        mockMvc.perform(
            put("/api/stool/daily-contexts/{date}/sleep-quality", date)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"quality":"GOOD"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.sleepQuality.name").value("GOOD"))
    }

    @Test
    fun `record unusual exercise returns updated context`() {
        mockMvc.perform(
            put("/api/stool/daily-contexts/{date}/unusual-exercise", date)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"unusualExercise":true}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.unusualExercise").value(true))
    }

    @Test
    fun `record notes returns updated context`() {
        mockMvc.perform(
            put("/api/stool/daily-contexts/{date}/notes", date)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"notes":"hello"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.notes").value("hello"))
    }

    @Test
    fun `clearing notes keeps context when another field remains`() {
        mockMvc.perform(
            put("/api/stool/daily-contexts/{date}/notes", date)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"notes":null}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.stressLevel").value(3))
    }

    @Test
    fun `clearing notes removes context when it only had notes`() {
        repository.reset()

        mockMvc.perform(
            put("/api/stool/daily-contexts/{date}/notes", date)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"notes":"hello"}""")
        )
            .andExpect(status().isOk)

        mockMvc.perform(
            put("/api/stool/daily-contexts/{date}/notes", date)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"notes":null}""")
        )
            .andExpect(status().isNoContent)

        assertEquals(0, repository.all().size)
    }

    @Test
    fun `delete returns 204 for existing context`() {
        mockMvc.perform(delete("/api/stool/daily-contexts/{date}", date))
            .andExpect(status().isNoContent)

        assertEquals(0, repository.all().size)
    }

    @Test
    fun `delete returns 204 for unknown context`() {
        mockMvc.perform(delete("/api/stool/daily-contexts/{date}", missingDate))
            .andExpect(status().isNoContent)
    }
}
