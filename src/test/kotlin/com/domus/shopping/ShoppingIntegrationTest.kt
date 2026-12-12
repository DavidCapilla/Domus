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
import java.util.UUID

@SpringBootTest(webEnvironment = RANDOM_PORT)
class ShoppingIntegrationTest {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var repository: ShoppingListRepository

    @Value("\${domus.persistence.shopping.dir}")
    private lateinit var shoppingDir: String

    private lateinit var listId: UUID

    @BeforeEach
    fun setUp() {
        val dir = Path.of(shoppingDir)
        if (Files.exists(dir)) {
            val files = Files.list(dir).use { it.toList() }
            files.forEach { Files.deleteIfExists(it) }
        }
        val list = createShoppingList(name = "Groceries")
        repository.save(list)
        listId = list.id
    }

    private fun jsonHeaders() =
        HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
        }

    private fun add(name: String) =
        restTemplate.postForEntity(
            "/api/shopping/lists/{listId}/items",
            HttpEntity("""{"name":"$name"}""", jsonHeaders()),
            String::class.java,
            listId,
        )

    private fun items(sort: String? = null): List<ShoppingItemResponse> {
        val path = sort?.let { "/api/shopping/lists/{listId}/items?sort=$it" } ?: "/api/shopping/lists/{listId}/items"
        return restTemplate.getForEntity(path, Array<ShoppingItemResponse>::class.java, listId).body!!.toList()
    }

    @Test
    fun `adds lists and deletes an item through the API`() {
        val createResponse =
            restTemplate.postForEntity(
                "/api/shopping/lists/{listId}/items",
                HttpEntity("""{"name":"Milk"}""", jsonHeaders()),
                ShoppingItemResponse::class.java,
                listId,
            )
        assertThat(createResponse.statusCode).isEqualTo(HttpStatus.CREATED)
        val item = createResponse.body!!
        assertThat(item.listId).isEqualTo(listId.toString())

        val listed = items()
        assertThat(listed.map { it.name }).containsExactly("Milk")
        assertThat(listed.map { it.listId }).containsOnly(item.listId)

        val deleteResponse =
            restTemplate.exchange(
                "/api/shopping/lists/{listId}/items/{itemId}",
                HttpMethod.DELETE,
                null,
                String::class.java,
                listId,
                item.id,
            )
        assertThat(deleteResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(repository.findAll().single().items).isEmpty()
    }

    @Test
    fun `reuses the list across adds`() {
        listOf("banana", "Apple", "cherry").forEach { add(it) }

        val lists = repository.findAll()
        assertThat(lists).hasSize(1)
        assertThat(lists.single().name.value).isEqualTo("Groceries")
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

    @Test
    fun `unknown list returns 404`() {
        val response =
            restTemplate.getForEntity("/api/shopping/lists/{listId}/items", String::class.java, UUID.randomUUID())

        assertThat(response.statusCode).isEqualTo(HttpStatus.NOT_FOUND)
    }

    @Test
    fun `purchases unpurchases and clears items`() {
        add("Milk")
        add("Eggs")
        val milk = items().first { it.name == "Milk" }

        restTemplate.exchange(
            "/api/shopping/lists/{listId}/items/{itemId}/purchase",
            HttpMethod.POST,
            null,
            ShoppingItemResponse::class.java,
            listId,
            milk.id,
        )
        assertThat(items().first { it.id == milk.id }.purchased).isTrue()

        restTemplate.exchange(
            "/api/shopping/lists/{listId}/items/{itemId}/unpurchase",
            HttpMethod.POST,
            null,
            ShoppingItemResponse::class.java,
            listId,
            milk.id,
        )
        assertThat(items().first { it.id == milk.id }.purchased).isFalse()

        restTemplate.exchange(
            "/api/shopping/lists/{listId}/items/{itemId}/purchase",
            HttpMethod.POST,
            null,
            ShoppingItemResponse::class.java,
            listId,
            milk.id,
        )
        val clear = restTemplate.exchange("/api/shopping/lists/{listId}/purchased", HttpMethod.DELETE, null, String::class.java, listId)

        assertThat(clear.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(items().map { it.name }).containsExactly("Eggs")
    }

    @Test
    fun `re-adding a purchased name reactivates it`() {
        add("Milk")
        val milk = items().single()
        restTemplate.exchange(
            "/api/shopping/lists/{listId}/items/{itemId}/purchase",
            HttpMethod.POST,
            null,
            ShoppingItemResponse::class.java,
            listId,
            milk.id,
        )

        val response = add("milk")

        assertThat(response.statusCode).isEqualTo(HttpStatus.CREATED)
        val reactivated = items().single()
        assertThat(reactivated.id).isEqualTo(milk.id)
        assertThat(reactivated.purchased).isFalse()
    }

    @Test
    fun `renames an item through the API`() {
        add("Milk")
        val milk = items().single()

        val response =
            restTemplate.exchange(
                "/api/shopping/lists/{listId}/items/{itemId}",
                HttpMethod.PUT,
                HttpEntity("""{"name":"Oat milk"}""", jsonHeaders()),
                ShoppingItemResponse::class.java,
                listId,
                milk.id,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.name).isEqualTo("Oat milk")
        assertThat(items().single().name).isEqualTo("Oat milk")
    }

    @Test
    fun `sets a category and returns it resolved`() {
        add("Milk")
        val milk = items().single()

        val response =
            restTemplate.exchange(
                "/api/shopping/lists/{listId}/items/{itemId}/category",
                HttpMethod.PUT,
                HttpEntity("""{"categoryId":"dairy"}""", jsonHeaders()),
                ShoppingItemResponse::class.java,
                listId,
                milk.id,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.category!!.id).isEqualTo("dairy")
        assertThat(response.body!!.category!!.name).isEqualTo("Dairy")
        assertThat(items().single().category!!.id).isEqualTo("dairy")
    }

    @Test
    fun `rejects an unknown category`() {
        add("Milk")
        val milk = items().single()

        val response =
            restTemplate.exchange(
                "/api/shopping/lists/{listId}/items/{itemId}/category",
                HttpMethod.PUT,
                HttpEntity("""{"categoryId":"nope"}""", jsonHeaders()),
                String::class.java,
                listId,
                milk.id,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `reorders items and exposes the manual order`() {
        add("Milk")
        add("Eggs")
        val milk = items().first { it.name == "Milk" }
        val eggs = items().first { it.name == "Eggs" }

        val response =
            restTemplate.exchange(
                "/api/shopping/lists/{listId}/items/order",
                HttpMethod.PUT,
                HttpEntity("""{"itemIds":["${eggs.id}","${milk.id}"]}""", jsonHeaders()),
                Array<ShoppingItemResponse>::class.java,
                listId,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body!!.map { it.name }).containsExactly("Eggs", "Milk")
        assertThat(items("manual").map { it.name }).containsExactly("Eggs", "Milk")
    }
}
