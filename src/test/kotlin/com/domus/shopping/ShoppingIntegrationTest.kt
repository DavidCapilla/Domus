package com.domus.shopping

import com.domus.shopping.adapters.web.dto.ShoppingItemResponse
import com.domus.shopping.core.ShoppingListRepository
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

@SpringBootTest(webEnvironment = RANDOM_PORT)
class ShoppingIntegrationTest {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var repository: ShoppingListRepository

    @Value("\${domus.persistence.shopping.dir}")
    private lateinit var shoppingDir: String

    @BeforeEach
    fun setUp() {
        val dir = Path.of(shoppingDir)
        if (Files.exists(dir)) {
            val files = Files.list(dir).use { it.toList() }
            files.forEach { Files.deleteIfExists(it) }
        }
    }

    private fun jsonHeaders() =
        HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }

    private fun add(name: String) =
        restTemplate.postForEntity(
            "/api/shopping",
            HttpEntity("""{"name":"$name"}""", jsonHeaders()),
            String::class.java,
        )

    private fun items(sort: String? = null): List<ShoppingItemResponse> {
        val path = sort?.let { "/api/shopping?sort=$it" } ?: "/api/shopping"
        return restTemplate.getForEntity(path, Array<ShoppingItemResponse>::class.java).body!!.toList()
    }

    @Test
    fun `adds lists and deletes an item through the API`() {
        val createResponse =
            restTemplate.postForEntity(
                "/api/shopping",
                HttpEntity("""{"name":"Milk"}""", jsonHeaders()),
                ShoppingItemResponse::class.java,
            )
        assertThat(createResponse.statusCode).isEqualTo(HttpStatus.CREATED)
        val item = createResponse.body!!
        assertThat(item.listId).isNotBlank()

        val listed = items()
        assertThat(listed.map { it.name }).containsExactly("Milk")
        assertThat(listed.map { it.listId }).containsOnly(item.listId)

        val deleteResponse = restTemplate.exchange("/api/shopping/{id}", HttpMethod.DELETE, null, String::class.java, item.id)
        assertThat(deleteResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(repository.findAll().single().items).isEmpty()
    }

    @Test
    fun `reuses one default list across adds`() {
        listOf("banana", "Apple", "cherry").forEach { add(it) }

        val lists = repository.findAll()
        assertThat(lists).hasSize(1)
        assertThat(lists.single().name.value).isEqualTo("Shopping")
        assertThat(lists.single().items).hasSize(3)
    }

    @Test
    fun `recent is newest first and name sort is alphabetical`() {
        listOf("banana", "Apple", "cherry").forEach { add(it) }

        assertThat(items().map { it.name }).containsExactly("cherry", "Apple", "banana")
        assertThat(items("name").map { it.name }).containsExactly("Apple", "banana", "cherry")
    }

    @Test
    fun `duplicate names are rejected case-insensitively`() {
        add("Milk")

        val response = add("milk")

        assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
    }
}
