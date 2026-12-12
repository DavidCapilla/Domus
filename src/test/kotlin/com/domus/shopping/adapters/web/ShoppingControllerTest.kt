package com.domus.shopping.adapters.web

import com.domus.shopping.FakeShoppingListRepository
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

@WebMvcTest(ShoppingController::class)
@Import(ShoppingControllerTestConfig::class)
class ShoppingControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: FakeShoppingListRepository

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `getItems returns an empty list when there is no list`() {
        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(0))
    }

    @Test
    fun `getItems returns items with the list id`() {
        val list = createShoppingList(items = listOf(createShoppingItem(name = "Milk")))
        repository.save(list)

        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("Milk"))
            .andExpect(jsonPath("$[0].listId").value(list.id.toString()))
    }

    @Test
    fun `getItems defaults to recent order`() {
        repository.save(
            createShoppingList(items = listOf(createShoppingItem(name = "Older"), createShoppingItem(name = "Newer"))),
        )

        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(jsonPath("$[0].name").value("Newer"))
            .andExpect(jsonPath("$[1].name").value("Older"))
    }

    @Test
    fun `getItems sorts by name when requested`() {
        repository.save(
            createShoppingList(items = listOf(createShoppingItem(name = "banana"), createShoppingItem(name = "Apple"))),
        )

        mockMvc
            .perform(get("/api/shopping").param("sort", "name"))
            .andExpect(jsonPath("$[0].name").value("Apple"))
            .andExpect(jsonPath("$[1].name").value("banana"))
    }

    @Test
    fun `getItems returns 400 for an unknown sort`() {
        mockMvc.perform(get("/api/shopping").param("sort", "bogus")).andExpect(status().isBadRequest)
    }

    @Test
    fun `addItem creates the default list and returns the item`() {
        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk"}"""),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("Milk"))
            .andExpect(jsonPath("$.listId").isNotEmpty)

        assertThat(repository.allLists).hasSize(1)
        val list = repository.allLists.single()
        assertThat(list.name.value).isEqualTo("Shopping")
    }

    @Test
    fun `addItem trims the name`() {
        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"  Milk  "}"""),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("Milk"))
    }

    @Test
    fun `addItem returns 400 for a blank name`() {
        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"   "}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `addItem returns 400 for a line break in the name`() {
        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk\nEggs"}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `addItem returns 409 for a duplicate name`() {
        repository.save(createShoppingList(items = listOf(createShoppingItem(name = "Milk"))))

        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"milk"}"""),
            ).andExpect(status().isConflict)
    }

    @Test
    fun `deleteItem removes the item`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        mockMvc.perform(delete("/api/shopping/{id}", item.id)).andExpect(status().isOk)
    }

    @Test
    fun `deleteItem returns 404 when missing`() {
        mockMvc
            .perform(delete("/api/shopping/{id}", "00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `getItems includes the purchased state`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs", purchased = true)
        repository.save(createShoppingList(items = listOf(milk, eggs)))

        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(jsonPath("$[?(@.name=='Milk')].purchased").value(false))
            .andExpect(jsonPath("$[?(@.name=='Eggs')].purchased").value(true))
    }

    @Test
    fun `addItem reactivates a purchased item`() {
        val purchased = createShoppingItem(name = "Milk", purchased = true)
        repository.save(createShoppingList(items = listOf(purchased)))

        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"milk"}"""),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.purchased").value(false))

        val storedList = repository.allLists.single()
        val storedItem = storedList.items.single()
        assertThat(storedItem.id).isEqualTo(purchased.id)
    }

    @Test
    fun `purchaseItem marks the item purchased`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        mockMvc
            .perform(post("/api/shopping/{id}/purchase", item.id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.purchased").value(true))
    }

    @Test
    fun `purchaseItem returns 404 when missing`() {
        mockMvc
            .perform(post("/api/shopping/{id}/purchase", "00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `unpurchaseItem marks the item pending`() {
        val item = createShoppingItem(name = "Milk", purchased = true)
        repository.save(createShoppingList(items = listOf(item)))

        mockMvc
            .perform(post("/api/shopping/{id}/unpurchase", item.id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.purchased").value(false))
    }

    @Test
    fun `clearPurchased removes purchased items only`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs", purchased = true)
        repository.save(createShoppingList(items = listOf(milk, eggs)))

        mockMvc.perform(delete("/api/shopping/purchased")).andExpect(status().isOk)

        val storedList = repository.allLists.single()
        val storedItems = storedList.items
        assertThat(storedItems.map { it.name.value }).containsExactly("Milk")
    }

    @Test
    fun `renameItem renames the item`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        mockMvc
            .perform(
                put("/api/shopping/{id}", item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Oat milk"}"""),
            ).andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Oat milk"))
    }

    @Test
    fun `renameItem returns 409 for a duplicate name`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs")
        repository.save(createShoppingList(items = listOf(milk, eggs)))

        mockMvc
            .perform(
                put("/api/shopping/{id}", eggs.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"milk"}"""),
            ).andExpect(status().isConflict)
    }

    @Test
    fun `renameItem returns 400 for a blank name`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        mockMvc
            .perform(
                put("/api/shopping/{id}", item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"  "}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `renameItem returns 404 when missing`() {
        mockMvc
            .perform(
                put("/api/shopping/{id}", "00000000-0000-0000-0000-000000000000")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk"}"""),
            ).andExpect(status().isNotFound)
    }

    @Test
    fun `addItem with a category resolves it in the response`() {
        mockMvc
            .perform(
                post("/api/shopping")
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
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk","categoryId":"nope"}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `getItems includes the resolved category`() {
        repository.save(createShoppingList(items = listOf(createShoppingItem(name = "Milk", categoryId = "dairy"))))

        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(jsonPath("$[0].category.id").value("dairy"))
            .andExpect(jsonPath("$[0].category.name").value("Dairy"))
    }

    @Test
    fun `setCategory sets and clears it`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        mockMvc
            .perform(
                put("/api/shopping/{id}/category", item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"categoryId":"dairy"}"""),
            ).andExpect(status().isOk)
            .andExpect(jsonPath("$.category.id").value("dairy"))

        mockMvc
            .perform(
                put("/api/shopping/{id}/category", item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"categoryId":null}"""),
            ).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        assertThat(storedList.items.single().categoryId).isNull()
    }

    @Test
    fun `setCategory returns 400 for an unknown category`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        mockMvc
            .perform(
                put("/api/shopping/{id}/category", item.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"categoryId":"nope"}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `an unconfigured category id falls back to its raw label`() {
        repository.save(createShoppingList(items = listOf(createShoppingItem(name = "Milk", categoryId = "legacy"))))

        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(jsonPath("$[0].category.id").value("legacy"))
            .andExpect(jsonPath("$[0].category.name").value("legacy"))
    }

    @Test
    fun `getItems includes the position`() {
        repository.save(createShoppingList(items = listOf(createShoppingItem(name = "Milk", position = 3))))

        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(jsonPath("$[0].position").value(3))
    }

    @Test
    fun `reorders items and returns the manual order`() {
        val a = createShoppingItem(name = "A")
        val b = createShoppingItem(name = "B")
        repository.save(createShoppingList(items = listOf(a, b)))

        mockMvc
            .perform(
                put("/api/shopping/order")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"itemIds":["${b.id}","${a.id}"]}"""),
            ).andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("B"))
            .andExpect(jsonPath("$[0].position").value(0))
            .andExpect(jsonPath("$[1].name").value("A"))
            .andExpect(jsonPath("$[1].position").value(1))
    }

    @Test
    fun `reorder with an unknown id returns 404`() {
        val a = createShoppingItem(name = "A")
        repository.save(createShoppingList(items = listOf(a)))

        mockMvc
            .perform(
                put("/api/shopping/order")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"itemIds":["00000000-0000-0000-0000-000000000000"]}"""),
            ).andExpect(status().isNotFound)
    }
}
