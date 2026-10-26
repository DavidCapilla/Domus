package com.domus.stool.adapters.web

import com.domus.stool.application.InMemoryBowelMovementRepository
import com.domus.stool.application.bowelMovement
import com.domus.stool.core.BowelMovementId
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@WebMvcTest(BowelMovementController::class)
@Import(StoolControllerTestConfig::class)
class BowelMovementControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: InMemoryBowelMovementRepository

    private val movementId = BowelMovementId(UUID.fromString("11111111-1111-1111-1111-111111111111"))
    private val missingId = "00000000-0000-0000-0000-000000000000"
    private val from = "2026-06-07T00:00:00Z"
    private val to = "2026-06-09T00:00:00Z"

    @BeforeEach
    fun setUp() {
        repository.reset()
        repository.save(bowelMovement(id = movementId))
    }

    @Test
    fun `list returns bowel movements in range`() {
        mockMvc.perform(
            get("/api/stool/bowel-movements")
                .param("from", from)
                .param("to", to)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(movementId.value.toString()))
    }

    @Test
    fun `get returns bowel movement`() {
        mockMvc.perform(get("/api/stool/bowel-movements/{id}", movementId.value))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.stoolForm.name").value("SMOOTH_SOFT_SAUSAGE"))
            .andExpect(jsonPath("$.urgency.name").value("MILD"))
    }

    @Test
    fun `get returns 404 for unknown bowel movement`() {
        mockMvc.perform(get("/api/stool/bowel-movements/{id}", missingId))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `log returns 201 with id and location`() {
        val json = """
            {
              "occurredAt": "2026-06-08T09:00:00Z",
              "stoolForm": "FORMED_BUT_SOFT",
              "urgency": "MILD",
              "explosive": false,
              "wipesNeeded": 2,
              "notes": "after lunch"
            }
        """.trimIndent()

        mockMvc.perform(
            post("/api/stool/bowel-movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
            .andExpect(status().isCreated)
            .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/stool/bowel-movements/")))
            .andExpect(jsonPath("$.id").isNotEmpty)

        assertEquals(2, repository.all().size)
    }

    @Test
    fun `log returns 400 for future occurredAt`() {
        val json = """
            {
              "occurredAt": "2026-06-08T10:06:00Z",
              "stoolForm": "FORMED_BUT_SOFT",
              "urgency": "MILD",
              "explosive": false
            }
        """.trimIndent()

        mockMvc.perform(
            post("/api/stool/bowel-movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.field").value("occurredAt"))
    }

    @Test
    fun `log returns 400 for invalid wipes`() {
        val json = """
            {
              "occurredAt": "2026-06-08T09:00:00Z",
              "stoolForm": "FORMED_BUT_SOFT",
              "urgency": "MILD",
              "explosive": false,
              "wipesNeeded": 51
            }
        """.trimIndent()

        mockMvc.perform(
            post("/api/stool/bowel-movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.field").value("wipesNeeded"))
    }

    @Test
    fun `log returns 400 when required field is missing`() {
        val json = """
            {
              "stoolForm": "FORMED_BUT_SOFT",
              "urgency": "MILD",
              "explosive": false
            }
        """.trimIndent()

        mockMvc.perform(
            post("/api/stool/bowel-movements")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `update returns updated bowel movement`() {
        val json = """
            {
              "occurredAt": "2026-06-08T09:30:00Z",
              "stoolForm": "MUSHY_NO_SHAPE",
              "urgency": "URGENT",
              "explosive": true,
              "notes": "updated"
            }
        """.trimIndent()

        mockMvc.perform(
            put("/api/stool/bowel-movements/{id}", movementId.value)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.stoolForm.name").value("MUSHY_NO_SHAPE"))
            .andExpect(jsonPath("$.urgency.name").value("URGENT"))
            .andExpect(jsonPath("$.notes").value("updated"))
    }

    @Test
    fun `update returns 404 for unknown bowel movement`() {
        val json = """
            {
              "occurredAt": "2026-06-08T09:30:00Z",
              "stoolForm": "MUSHY_NO_SHAPE",
              "urgency": "URGENT",
              "explosive": true
            }
        """.trimIndent()

        mockMvc.perform(
            put("/api/stool/bowel-movements/{id}", missingId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
            .andExpect(status().isNotFound)
    }

    @Test
    fun `delete returns 204 and removes bowel movement`() {
        mockMvc.perform(delete("/api/stool/bowel-movements/{id}", movementId.value))
            .andExpect(status().isNoContent)

        assertEquals(0, repository.all().size)
    }

    @Test
    fun `delete returns 204 for unknown bowel movement`() {
        mockMvc.perform(delete("/api/stool/bowel-movements/{id}", missingId))
            .andExpect(status().isNoContent)
    }
}
