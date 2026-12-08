package com.domus.chores

import com.domus.chores.adapters.web.dto.ChoreResponse
import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.Schedule
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import java.time.LocalDate

@SpringBootTest(webEnvironment = RANDOM_PORT)
class ChoreIntegrationTest {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var repository: ChoreRepository

    @BeforeEach
    fun setUp() {
        repository.findAll().forEach { repository.delete(it.id) }
    }

    @Test
    fun `creates updates and reads a chore with an assigned household member`() {
        val headers = jsonHeaders()
        val dueDate = LocalDate.now().plusDays(30).toString()

        val createResponse =
            restTemplate.postForEntity(
                "/api/chores",
                HttpEntity("""{"name":"Assigned via api","dueDate":"$dueDate","assigneeId":"david"}""", headers),
                String::class.java,
            )
        assertThat(createResponse.statusCode).isEqualTo(HttpStatus.OK)

        val created = chores().first { it.name == "Assigned via api" }
        assertThat(created.assignee!!.id).isEqualTo("david")
        assertThat(created.assignee!!.displayName).isEqualTo("David")

        val newDueDate = LocalDate.now().plusDays(40).toString()
        val updateResponse =
            restTemplate.exchange(
                "/api/chores/{id}",
                HttpMethod.PUT,
                HttpEntity(
                    """{"name":"Assigned via api","dueDate":"$newDueDate","assigneeId":"partner"}""",
                    headers,
                ),
                ChoreResponse::class.java,
                created.id,
            )
        assertThat(updateResponse.statusCode).isEqualTo(HttpStatus.OK)

        val updated = chores().first { it.name == "Assigned via api" }
        assertThat(updated.dueDate.toString()).isEqualTo(newDueDate)
        assertThat(updated.assignee!!.id).isEqualTo("partner")
    }

    @Test
    fun `rotateChore advances the assignee`() {
        repository.save(createChore(name = "Rotate api", assigneeId = "david"))
        val id = repository.findByName(ChoreName.of("Rotate api"))!!.id

        val response =
            restTemplate.exchange(
                "/api/chores/{id}/rotate",
                HttpMethod.POST,
                null,
                ChoreResponse::class.java,
                id,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.assignee!!.id).isEqualTo("partner")
        assertThat(repository.findById(id)!!.assigneeId).isEqualTo("partner")
    }

    @Test
    fun `completes a one-time chore and removes it`() {
        repository.save(createChore(name = "One-off task", schedule = Schedule.OneTime))
        val id = repository.findByName(ChoreName.of("One-off task"))!!.id

        val response =
            restTemplate.exchange(
                "/api/chores/{id}/complete",
                HttpMethod.POST,
                null,
                String::class.java,
                id,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(repository.findByName(ChoreName.of("One-off task"))).isNull()
    }

    @Test
    fun `completes a recurring chore and persists the next due date`() {
        repository.save(createChore(name = "Recurring task", schedule = Schedule.EveryNDays(7)))
        val id = repository.findByName(ChoreName.of("Recurring task"))!!.id

        val response =
            restTemplate.exchange(
                "/api/chores/{id}/complete",
                HttpMethod.POST,
                null,
                String::class.java,
                id,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(repository.findById(id)!!.dueDate).isEqualTo(LocalDate.now().plusDays(7))
    }

    @Test
    fun `completeChore auto rotates the assignee when enabled`() {
        repository.save(
            createChore(
                name = "Rotating task",
                schedule = Schedule.EveryNDays(7),
                assigneeId = "david",
                autoRotate = true,
            ),
        )
        val id = repository.findByName(ChoreName.of("Rotating task"))!!.id

        val response =
            restTemplate.exchange(
                "/api/chores/{id}/complete",
                HttpMethod.POST,
                null,
                String::class.java,
                id,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(repository.findById(id)!!.assigneeId).isEqualTo("partner")
    }

    @Test
    fun `completeChore keeps the assignee when auto rotate is disabled`() {
        repository.save(
            createChore(
                name = "Non rotating task",
                schedule = Schedule.EveryNDays(7),
                assigneeId = "david",
            ),
        )
        val id = repository.findByName(ChoreName.of("Non rotating task"))!!.id

        restTemplate.exchange(
            "/api/chores/{id}/complete",
            HttpMethod.POST,
            null,
            String::class.java,
            id,
        )

        assertThat(repository.findById(id)!!.assigneeId).isEqualTo("david")
    }

    private fun chores(): List<ChoreResponse> = restTemplate.getForEntity("/api/chores", Array<ChoreResponse>::class.java).body!!.toList()

    private fun jsonHeaders() =
        HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }
}
