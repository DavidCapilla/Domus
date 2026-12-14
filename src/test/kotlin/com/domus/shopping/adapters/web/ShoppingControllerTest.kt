package com.domus.shopping.adapters.web

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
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
import java.util.UUID

@WebMvcTest(ShoppingController::class)
@Import(ShoppingControllerTestConfig::class)
class ShoppingControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: FakeShoppingListRepository

    private lateinit var listId: UUID

    @BeforeEach
    fun setUp() {
        repository.clear()
        val list = createShoppingList(name = "Shopping")
        repository.save(list)
        listId = list.id
    }

    private fun seed(vararg items: ShoppingItem) {
        repository.clear()
        val list = createShoppingList(items = items.toList())
        repository.save(list)
        listId = list.id
    }

    @Test
    fun `getItems returns 404 for an unknown list`() {
        mockMvc
            .perform(get("/api/shopping/lists/{listId}/items", UUID.randomUUID()))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `getItems returns items with the list id`() {
        seed(createShoppingItem(name = "Milk"))

        mockMvc
            .perform(get("/api/shopping/lists/{listId}/items", listId))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("Milk"))
            .andExpect(jsonPath("$[0].listId").value(listId.toString()))
    }

    @Test
    fun `getItems defaults to recent order`() {
        seed(createShoppingItem(name = "Older"), createShoppingItem(name = "Newer"))

        mockMvc
            .perform(get("/api/shopping/lists/{listId}/items", listId))
            .andExpect(jsonPath("$[0].name").value("Newer"))
            .andExpect(jsonPath("$[1].name").value("Older"))
    }

    @Test
    fun `getItems sorts by name when requested`() {
        seed(createShoppingItem(name = "banana"), createShoppingItem(name = "Apple"))

        mockMvc
            .perform(get("/api/shopping/lists/{listId}/items", listId).param("sort", "name"))
            .andExpect(jsonPath("$[0].name").value("Apple"))
            .andExpect(jsonPath("$[1].name").value("banana"))
    }

    @Test
    fun `getItems returns 400 for an unknown sort`() {
        mockMvc
            .perform(get("/api/shopping/lists/{listId}/items", listId).param("sort", "bogus"))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `getItems includes the purchased state and position`() {
        seed(
            createShoppingItem(name = "Milk", position = 3),
            createShoppingItem(name = "Eggs", purchased = true),
        )

        mockMvc
            .perform(get("/api/shopping/lists/{listId}/items", listId))
            .andExpect(jsonPath("$[?(@.name=='Milk')].purchased").value(false))
            .andExpect(jsonPath("$[?(@.name=='Eggs')].purchased").value(true))
            .andExpect(jsonPath("$[?(@.name=='Milk')].position").value(3))
    }

    @Test
    fun `addItem adds to the list and returns the item`() {
        mockMvc
            .perform(
                post("/api/shopping/lists/{listId}/items", listId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":" Milk "}"""),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("Milk"))
            .andExpect(jsonPath("$.listId").value(listId.toString()))

        val storedList = repository.findAll().single()
        val stored = storedList.items.single()
        assertThat(stored.name.value).isEqualTo("Milk")
    }

    @Test
    fun `addItem returns 400 for a blank name`() {
        mockMvc
            .perform(
                post("/api/shopping/lists/{listId}/items", listId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"   "}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `addItem returns 400 for a line break in the name`() {
        mockMvc
            .perform(
                post("/api/shopping/lists/{listId}/items", listId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk\nEggs"}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `addItem returns 409 for a duplicate name`() {
        seed(createShoppingItem(name = "Milk"))

        mockMvc
            .perform(
                post("/api/shopping/lists/{listId}/items", listId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"milk"}"""),
            ).andExpect(status().isConflict)
    }

    @Test
    fun `addItem returns 404 for an unknown list`() {
        mockMvc
            .perform(
                post("/api/shopping/lists/{listId}/items", UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk"}"""),
            ).andExpect(status().isNotFound)
    }

    @Test
    fun `addItem with a category resolves it in the response`() {
        mockMvc
            .perform(
                post("/api/shopping/lists/{listId}/items", listId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk","categoryId":"dairy"}"""),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.category.id").value("dairy"))
            .andExpect(jsonPath("$.category.name").value("Dairy"))
            .andExpect(jsonPath("$.category.emoji").value("🥛"))
    }

    @Test
    fun `addItem with an unknown category returns 400`() {
        mockMvc
            .perform(
                post("/api/shopping/lists/{listId}/items", listId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk","categoryId":"nope"}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `getItems includes the resolved category and an unknown fallback`() {
        seed(
            createShoppingItem(name = "Milk", categoryId = "dairy"),
            createShoppingItem(name = "Old", categoryId = "legacy"),
        )

        mockMvc
            .perform(get("/api/shopping/lists/{listId}/items", listId))
            .andExpect(jsonPath("$[?(@.name=='Milk')].category.id").value("dairy"))
            .andExpect(jsonPath("$[?(@.name=='Milk')].category.name").value("Dairy"))
            .andExpect(jsonPath("$[?(@.name=='Old')].category.id").value("legacy"))
            .andExpect(jsonPath("$[?(@.name=='Old')].category.name").value("legacy"))
    }

    @Test
    fun `setCategory sets and clears it`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/{itemId}/category", listId, item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"categoryId":"dairy"}"""),
            ).andExpect(status().isOk)
            .andExpect(jsonPath("$.category.id").value("dairy"))

        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/{itemId}/category", listId, item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"categoryId":null}"""),
            ).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        assertThat(storedList.items.single().categoryId).isNull()
    }

    @Test
    fun `setCategory returns 400 for an unknown category`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/{itemId}/category", listId, item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"categoryId":"nope"}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `purchaseItem marks the item purchased`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(post("/api/shopping/lists/{listId}/items/{itemId}/purchase", listId, item.id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.purchased").value(true))
    }

    @Test
    fun `unpurchaseItem marks the item pending`() {
        val item = createShoppingItem(name = "Milk", purchased = true)
        seed(item)

        mockMvc
            .perform(post("/api/shopping/lists/{listId}/items/{itemId}/unpurchase", listId, item.id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.purchased").value(false))
    }

    @Test
    fun `purchaseItem returns 404 when missing`() {
        mockMvc
            .perform(post("/api/shopping/lists/{listId}/items/{itemId}/purchase", listId, UUID.randomUUID()))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `clearPurchased removes purchased items only`() {
        seed(
            createShoppingItem(name = "Milk"),
            createShoppingItem(name = "Eggs", purchased = true),
        )

        mockMvc.perform(delete("/api/shopping/lists/{listId}/purchased", listId)).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        val storedItems = storedList.items
        assertThat(storedItems.map { it.name.value }).containsExactly("Milk")
    }

    @Test
    fun `renameItem renames the item`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/{itemId}", listId, item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Oat milk"}"""),
            ).andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Oat milk"))
    }

    @Test
    fun `renameItem returns 409 for a duplicate name`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs")
        seed(milk, eggs)

        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/{itemId}", listId, eggs.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"milk"}"""),
            ).andExpect(status().isConflict)
    }

    @Test
    fun `renameItem returns 400 for a blank name`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/{itemId}", listId, item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"  "}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `renameItem returns 404 when missing`() {
        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/{itemId}", listId, UUID.randomUUID())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk"}"""),
            ).andExpect(status().isNotFound)
    }

    @Test
    fun `deleteItem removes the item`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc.perform(delete("/api/shopping/lists/{listId}/items/{itemId}", listId, item.id)).andExpect(status().isOk)
        assertThat(repository.findAll().single().items).isEmpty()
    }

    @Test
    fun `deleteItem returns 404 when missing`() {
        mockMvc
            .perform(delete("/api/shopping/lists/{listId}/items/{itemId}", listId, UUID.randomUUID()))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `reorders items and returns the manual order`() {
        val a = createShoppingItem(name = "A")
        val b = createShoppingItem(name = "B")
        seed(a, b)

        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/order", listId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"itemIds":["${b.id}","${a.id}"]}"""),
            ).andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("B"))
            .andExpect(jsonPath("$[0].position").value(0))
            .andExpect(jsonPath("$[1].name").value("A"))
            .andExpect(jsonPath("$[1].position").value(1))
    }

    @Test
    fun `reorder with an unknown item returns 404`() {
        val a = createShoppingItem(name = "A")
        seed(a)

        mockMvc
            .perform(
                put("/api/shopping/lists/{listId}/items/order", listId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"itemIds":["00000000-0000-0000-0000-000000000000"]}"""),
            ).andExpect(status().isNotFound)
    }
}
