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

    private fun history(id: java.util.UUID): List<HistoryEventResponse> =
        restTemplate
            .getForEntity(
                "/api/chores/{id}/history",
                Array<HistoryEventResponse>::class.java,
                id,
            ).body!!
            .toList()
}
