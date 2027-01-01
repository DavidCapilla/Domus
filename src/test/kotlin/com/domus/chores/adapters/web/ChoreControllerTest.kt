package com.domus.chores.adapters.web

import com.domus.chores.core.ChoreName
import com.domus.chores.createChore
import jakarta.servlet.http.Cookie
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDate

@WebMvcTest(ChoreController::class)
@Import(ChoreControllerTestConfig::class)
class ChoreControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: FakeChoreRepository

    @Autowired
    private lateinit var historyRepository: FakeHistoryRepository

    @BeforeEach
    fun setUp() {
        repository.reset()
        historyRepository.reset()
    }

    @Test
    fun `getChores returns list of chores`() {
        mockMvc
            .perform(get("/api/chores"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[?(@.name=='Placeholder chore')]").exists())
    }

    @Test
    fun `getChores orders chores by due date`() {
        repository.save(createChore(name = "Later chore", dueDate = LocalDate.now().plusDays(10)))
        repository.save(createChore(name = "Earlier chore", dueDate = LocalDate.now().minusDays(10)))

        mockMvc
            .perform(get("/api/chores"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("Earlier chore"))
            .andExpect(jsonPath("$[1].name").value("Placeholder chore"))
            .andExpect(jsonPath("$[2].name").value("Later chore"))
    }

    @Test
    fun `completeChore returns 200 for existing chore`() {
        val id = repository.allChores.first().id
        mockMvc
            .perform(post("/api/chores/{id}/complete", id))
            .andExpect(status().isOk)
    }

    @Test
    fun `completeChore returns 404 for non-existent chore`() {
        mockMvc
            .perform(post("/api/chores/{id}/complete", "00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `addChore returns 200 for new chore`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        val json = """{"name":"New chore","dueDate":"$dueDate"}"""

        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json),
            ).andExpect(status().isOk)
    }

    @Test
    fun `addChore with assignee exposes the assigned household member`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        val json = """{"name":"Assigned chore","dueDate":"$dueDate","assigneeId":"david"}"""

        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json),
            ).andExpect(status().isOk)

        mockMvc
            .perform(get("/api/chores"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[?(@.name=='Assigned chore')].assignee.id").value("david"))
            .andExpect(jsonPath("$[?(@.name=='Assigned chore')].assignee.displayName").value("David"))
    }

    @Test
    fun `addChore with unknown assignee returns 400`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        val json = """{"name":"Bad assignee","dueDate":"$dueDate","assigneeId":"unknown"}"""

        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `addChore with autoRotate persists the flag`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        val json = """{"name":"Rotating chore","dueDate":"$dueDate","assigneeId":"david","autoRotate":true}"""

        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json),
            ).andExpect(status().isOk)

        mockMvc
            .perform(get("/api/chores"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[?(@.name=='Rotating chore')].autoRotate").value(true))
    }

    @Test
    fun `addChore returns 409 for duplicate chore`() {
        val dueDate = LocalDate.now().plusDays(21).toString()
        val json = """{"name":"Placeholder chore","dueDate":"$dueDate"}"""

        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json),
            ).andExpect(status().isConflict)
    }

    @Test
    fun `updateChore returns 200 for existing chore`() {
        val id = repository.allChores.first().id
        val dueDate = LocalDate.now().plusDays(7).toString()
        val json = """{"name":"Placeholder chore","dueDate":"$dueDate"}"""

        mockMvc
            .perform(
                put("/api/chores/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json),
            ).andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Placeholder chore"))
    }

    @Test
    fun `updateChore returns 404 for non-existent chore`() {
        val dueDate = LocalDate.now().plusDays(7).toString()
        val json = """{"name":"Anything","dueDate":"$dueDate"}"""

        mockMvc
            .perform(
                put("/api/chores/{id}", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json),
            ).andExpect(status().isNotFound)
    }

    @Test
    fun `rotateChore advances the assignee`() {
        val chore = repository.allChores.first()
        repository.update(chore.copy(assigneeId = "david"))

        mockMvc
            .perform(post("/api/chores/{id}/rotate", chore.id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.assignee.id").value("partner"))
    }

    @Test
    fun `rotateChore returns 404 for a missing chore`() {
        mockMvc
            .perform(post("/api/chores/{id}/rotate", "00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `addChore trims the name and allows update`() {
        val dueDate = LocalDate.now().plusDays(10).toString()

        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":" Take out trash ","dueDate":"$dueDate"}"""),
            ).andExpect(status().isOk())

        val saved = repository.findByName(ChoreName.of("Take out trash"))
        assertThat(saved).isNotNull

        mockMvc
            .perform(
                put("/api/chores/{id}", saved!!.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Take out trash","dueDate":"$dueDate"}"""),
            ).andExpect(status().isOk())
    }

    @Test
    fun `deleteChore returns 200 when chore exists`() {
        val id = repository.allChores.first().id
        mockMvc
            .perform(delete("/api/chores/{id}", id))
            .andExpect(status().isOk)
    }

    @Test
    fun `deleteChore returns 404 when chore not found`() {
        mockMvc
            .perform(delete("/api/chores/{id}", "00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `getChoreHistory returns events newest first`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"History chore","dueDate":"$dueDate"}"""),
            ).andExpect(status().isOk)
        val id = repository.findByName(ChoreName.of("History chore"))!!.id
        val newDueDate = LocalDate.now().plusDays(20).toString()

        mockMvc
            .perform(
                put("/api/chores/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"History chore","dueDate":"$newDueDate"}"""),
            ).andExpect(status().isOk)

        mockMvc
            .perform(get("/api/chores/{id}/history", id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].type").value("UPDATED"))
            .andExpect(jsonPath("$[1].type").value("CREATED"))
    }

    @Test
    fun `getChoreHistory resolves after the chore is deleted`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Deleted history","dueDate":"$dueDate"}"""),
            ).andExpect(status().isOk)
        val id = repository.findByName(ChoreName.of("Deleted history"))!!.id

        mockMvc.perform(delete("/api/chores/{id}", id)).andExpect(status().isOk)

        mockMvc
            .perform(get("/api/chores/{id}/history", id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].type").value("DELETED"))
            .andExpect(jsonPath("$[1].type").value("CREATED"))
    }

    @Test
    fun `createChore records the selected member as actor`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        mockMvc
            .perform(
                post("/api/chores")
                    .cookie(Cookie("domus.selected-user", "david"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Actored create","dueDate":"$dueDate"}"""),
            ).andExpect(status().isOk)

        assertThat(historyRepository.allEvents.single().actorId).isEqualTo("david")
    }

    @Test
    fun `createChore records no actor without a selected member`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        mockMvc
            .perform(
                post("/api/chores")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Anon create","dueDate":"$dueDate"}"""),
            ).andExpect(status().isOk)

        assertThat(historyRepository.allEvents.single().actorId).isNull()
    }

    @Test
    fun `update rotate and delete record the selected member as actor`() {
        val chore = createChore(name = "Actor mutations", assigneeId = "david")
        repository.save(chore)
        val dueDate = LocalDate.now().plusDays(14).toString()
        val cookie = Cookie("domus.selected-user", "partner")

        mockMvc
            .perform(
                put("/api/chores/{id}", chore.id)
                    .cookie(cookie)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Actor mutations","dueDate":"$dueDate","assigneeId":"david"}"""),
            ).andExpect(status().isOk)
        assertThat(historyRepository.allEvents.last().actorId).isEqualTo("partner")

        mockMvc
            .perform(post("/api/chores/{id}/rotate", chore.id).cookie(cookie))
            .andExpect(status().isOk)
        assertThat(historyRepository.allEvents.last().actorId).isEqualTo("partner")

        mockMvc
            .perform(delete("/api/chores/{id}", chore.id).cookie(cookie))
            .andExpect(status().isOk)
        val deleted = historyRepository.allEvents.last()
        assertThat(deleted.type.name).isEqualTo("DELETED")
        assertThat(deleted.actorId).isEqualTo("partner")
    }

    @Test
    fun `completeChore uses the cookie actor when no body is sent`() {
        val chore = createChore(name = "Complete no body")
        repository.save(chore)

        mockMvc
            .perform(post("/api/chores/{id}/complete", chore.id).cookie(Cookie("domus.selected-user", "david")))
            .andExpect(status().isOk)

        assertThat(historyRepository.allEvents.single().actorId).isEqualTo("david")
    }

    @Test
    fun `completeChore uses the cookie actor when actorId is omitted from the body`() {
        val chore = createChore(name = "Complete omitted")
        repository.save(chore)

        mockMvc
            .perform(
                post("/api/chores/{id}/complete", chore.id)
                    .cookie(Cookie("domus.selected-user", "david"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"),
            ).andExpect(status().isOk)

        assertThat(historyRepository.allEvents.single().actorId).isEqualTo("david")
    }

    @Test
    fun `completeChore explicit actorId overrides the cookie actor`() {
        val chore = createChore(name = "Complete override")
        repository.save(chore)

        mockMvc
            .perform(
                post("/api/chores/{id}/complete", chore.id)
                    .cookie(Cookie("domus.selected-user", "david"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"actorId":"partner"}"""),
            ).andExpect(status().isOk)

        assertThat(historyRepository.allEvents.single().actorId).isEqualTo("partner")
    }

    @Test
    fun `completeChore explicit null clears the cookie actor`() {
        val chore = createChore(name = "Complete none")
        repository.save(chore)

        mockMvc
            .perform(
                post("/api/chores/{id}/complete", chore.id)
                    .cookie(Cookie("domus.selected-user", "david"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"actorId":null}"""),
            ).andExpect(status().isOk)

        assertThat(historyRepository.allEvents.single().actorId).isNull()
    }

    @Test
    fun `completeChore rejects an unknown actor and records nothing`() {
        val chore = createChore(name = "Complete ghost")
        repository.save(chore)

        mockMvc
            .perform(
                post("/api/chores/{id}/complete", chore.id)
                    .cookie(Cookie("domus.selected-user", "david"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"actorId":"ghost"}"""),
            ).andExpect(status().isBadRequest)

        assertThat(historyRepository.allEvents).isEmpty()
        assertThat(repository.findById(chore.id)).isNotNull()
    }

    @Test
    fun `completeChore rejects a non-text actorId and records nothing`() {
        val chore = createChore(name = "Complete bad type")
        repository.save(chore)

        mockMvc
            .perform(
                post("/api/chores/{id}/complete", chore.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"actorId":123}"""),
            ).andExpect(status().isBadRequest)

        assertThat(historyRepository.allEvents).isEmpty()
    }

    @Test
    fun `getChoreHistory exposes and describes the actor`() {
        val dueDate = LocalDate.now().plusDays(14).toString()
        mockMvc
            .perform(
                post("/api/chores")
                    .cookie(Cookie("domus.selected-user", "david"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Actor history","dueDate":"$dueDate"}"""),
            ).andExpect(status().isOk)
        val id = repository.findByName(ChoreName.of("Actor history"))!!.id

        mockMvc
            .perform(get("/api/chores/{id}/history", id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].actorId").value("david"))
            .andExpect(jsonPath("$[0].actor.displayName").value("David"))
            .andExpect(jsonPath("$[0].description", containsString("by David")))
    }
}
