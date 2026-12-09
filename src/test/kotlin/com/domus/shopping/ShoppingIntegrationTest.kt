package com.domus.shopping

import com.domus.shopping.adapters.web.dto.ShoppingItemResponse
import com.domus.shopping.core.ShoppingItemRepository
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

@SpringBootTest(webEnvironment = RANDOM_PORT)
class ShoppingIntegrationTest {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var repository: ShoppingItemRepository

    @BeforeEach
    fun setUp() {
        repository.findAll().forEach { repository.delete(it.id) }
    }

    private fun jsonHeaders() =
        HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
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
        val id = createResponse.body!!.id

        val list = restTemplate.getForEntity("/api/shopping", Array<ShoppingItemResponse>::class.java).body!!.toList()
        assertThat(list.map { it.name }).containsExactly("Milk")

        val deleteResponse = restTemplate.exchange("/api/shopping/{id}", HttpMethod.DELETE, null, String::class.java, id)
        assertThat(deleteResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(repository.findAll()).isEmpty()
    }

    @Test
    fun `recent is newest first and name sort is alphabetical`() {
        listOf("banana", "Apple", "cherry").forEach {
            restTemplate.postForEntity("/api/shopping", HttpEntity("""{"name":"$it"}""", jsonHeaders()), String::class.java)
        }

        val recent = restTemplate.getForEntity("/api/shopping", Array<ShoppingItemResponse>::class.java).body!!.toList()
        assertThat(recent.map { it.name }).containsExactly("cherry", "Apple", "banana")

        val byName = restTemplate.getForEntity("/api/shopping?sort=name", Array<ShoppingItemResponse>::class.java).body!!.toList()
        assertThat(byName.map { it.name }).containsExactly("Apple", "banana", "cherry")
    }

    @Test
    fun `duplicate names are rejected case-insensitively`() {
        restTemplate.postForEntity("/api/shopping", HttpEntity("""{"name":"Milk"}""", jsonHeaders()), String::class.java)

        val response =
            restTemplate.postForEntity("/api/shopping", HttpEntity("""{"name":"milk"}""", jsonHeaders()), String::class.java)

        assertThat(response.statusCode).isEqualTo(HttpStatus.CONFLICT)
    }
}
