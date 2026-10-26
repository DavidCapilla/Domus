package com.domus.stool.adapters.web

import com.domus.stool.application.DEFAULT_DATE
import com.domus.stool.application.InMemoryIrritantExposureRepository
import com.domus.stool.application.irritantExposure
import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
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

@WebMvcTest(IrritantExposureController::class)
@Import(StoolControllerTestConfig::class)
class IrritantExposureControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: InMemoryIrritantExposureRepository

    private val date = DEFAULT_DATE.toString()

    @BeforeEach
    fun setUp() {
        repository.reset()
        repository.save(
            irritantExposure(
                date = DEFAULT_DATE,
                irritant = Irritant.DAIRY,
                state = ExposureState.PRESENT,
            )
        )
    }

    @Test
    fun `list returns stored exposures in range`() {
        mockMvc.perform(
            get("/api/stool/irritant-exposures")
                .param("from", date)
                .param("to", date)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].irritant.name").value("DAIRY"))
    }

    @Test
    fun `list for date returns full irritant matrix`() {
        mockMvc.perform(get("/api/stool/irritant-exposures/{date}", date))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(Irritant.entries.size))
            .andExpect(jsonPath("$[?(@.irritant.name=='DAIRY' && @.state=='PRESENT')]").exists())
            .andExpect(jsonPath("$[?(@.irritant.name=='CAFFEINE' && @.state=='UNKNOWN')]").exists())
    }

    @Test
    fun `record returns updated exposure`() {
        mockMvc.perform(
            put("/api/stool/irritant-exposures/{date}/{irritant}", date, "DAIRY")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"state":"ABSENT"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.irritant.name").value("DAIRY"))
            .andExpect(jsonPath("$.state").value("ABSENT"))
    }

    @Test
    fun `record returns 400 for invalid state`() {
        mockMvc.perform(
            put("/api/stool/irritant-exposures/{date}/{irritant}", date, "DAIRY")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"state":"MAYBE"}""")
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `delete returns 204 and removes exposure`() {
        mockMvc.perform(
            delete("/api/stool/irritant-exposures/{date}/{irritant}", date, "DAIRY")
        )
            .andExpect(status().isNoContent)

        assertEquals(0, repository.all().size)
    }

    @Test
    fun `delete returns 204 for unknown exposure`() {
        mockMvc.perform(
            delete("/api/stool/irritant-exposures/{date}/{irritant}", date, "CAFFEINE")
        )
            .andExpect(status().isNoContent)
    }
}
