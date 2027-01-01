package com.domus.chores

import com.domus.chores.adapters.web.dto.HistoryEventResponse
import com.domus.chores.core.ChoreName
import com.domus.chores.core.ChoreRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate

@SpringBootTest(webEnvironment = RANDOM_PORT)
class HistoryIntegrationTest {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var repository: ChoreRepository

    @Value("\${domus.persistence.history.path}")
    private lateinit var historyPath: Path

    @BeforeEach
    fun setUp() {
        repository.findAll().forEach { repository.delete(it.id) }
        Files.deleteIfExists(historyPath)
    }

    @Test
    fun `records the lifecycle newest first and survives deletion`() {
        val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
        val dueDate = LocalDate.now().plusDays(10).toString()

        restTemplate
            .postForEntity(
                "/api/chores",
                HttpEntity("""{"name":"History lifecycle","dueDate":"$dueDate","assigneeId":"david"}""", headers),
                String::class.java,
            ).also { assertThat(it.statusCode).isEqualTo(HttpStatus.OK) }

        val id = repository.findByName(ChoreName.of("History lifecycle"))!!.id

        restTemplate.exchange(
            "/api/chores/{id}",
            HttpMethod.PUT,
            HttpEntity("""{"name":"History lifecycle","dueDate":"$dueDate","assigneeId":"david"}""", headers),
            String::class.java,
            id,
        )
        restTemplate.exchange("/api/chores/{id}/rotate", HttpMethod.POST, null, String::class.java, id)
        restTemplate.exchange("/api/chores/{id}/complete", HttpMethod.POST, null, String::class.java, id)

        assertThat(repository.findById(id)).isNull()
        assertThat(history(id).map { it.type.name }).containsExactly(
            "COMPLETED",
            "UPDATED",
            "CREATED",
        )
    }

    @Test
    fun `records the actor from the selected-member cookie and honors the completion override`() {
        val cookieHeaders =
            HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
                add(HttpHeaders.COOKIE, "domus.selected-user=partner")
            }
        val dueDate = LocalDate.now().plusDays(10).toString()

        restTemplate
            .postForEntity(
                "/api/chores",
                HttpEntity("""{"name":"Actor lifecycle","dueDate":"$dueDate"}""", cookieHeaders),
                String::class.java,
            ).also { assertThat(it.statusCode).isEqualTo(HttpStatus.OK) }

        val id = repository.findByName(ChoreName.of("Actor lifecycle"))!!.id

        restTemplate
            .exchange(
                "/api/chores/{id}/complete",
                HttpMethod.POST,
                HttpEntity("""{"actorId":"david"}""", cookieHeaders),
                String::class.java,
                id,
            ).also { assertThat(it.statusCode).isEqualTo(HttpStatus.OK) }

        val events = history(id)
        assertThat(events.map { it.type.name }).containsExactly("COMPLETED", "CREATED")
        assertThat(events[0].actorId).isEqualTo("david")
        assertThat(events[0].actor?.displayName).isEqualTo("David")
        assertThat(events[0].description).contains("by David")
        assertThat(events[1].actorId).isEqualTo("partner")
        assertThat(events[1].actor?.displayName).isEqualTo("Partner")
        assertThat(events[1].description).contains("by Partner")
    }

    private fun history(id: java.util.UUID): List<HistoryEventResponse> =
        restTemplate
            .getForEntity(
                "/api/chores/{id}/history",
                Array<HistoryEventResponse>::class.java,
                id,
            ).body!!
            .toList()
}
