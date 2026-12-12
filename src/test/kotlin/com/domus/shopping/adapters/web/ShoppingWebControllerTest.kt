package com.domus.shopping.adapters.web

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.not
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(ShoppingWebController::class)
@Import(ShoppingControllerTestConfig::class)
class ShoppingWebControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: FakeShoppingListRepository

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `renders the page with nav and add form`() {
        mockMvc
            .perform(get("/shopping"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("Shopping List")))
            .andExpect(content().string(containsString("aria-current=\"page\"")))
            .andExpect(content().string(containsString("New shopping item")))
            .andExpect(content().string(containsString("hx-post=\"/shopping/items\"")))
    }

    @Test
    fun `serves local assets only`() {
        mockMvc
            .perform(get("/shopping"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("/css/app.css")))
            .andExpect(content().string(containsString("/vendor/htmx.min.js")))
            .andExpect(content().string(containsString("/js/shopping.js")))
            .andExpect(content().string(not(containsString("cdn."))))
            .andExpect(content().string(not(containsString("unpkg.com"))))
    }

    @Test
    fun `returns only the list fragment`() {
        mockMvc
            .perform(get("/shopping/items"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("shopping-list")))
            .andExpect(content().string(not(containsString("<html"))))
    }

    @Test
    fun `separates pending and purchased items`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs", purchased = true)
        repository.save(createShoppingList(items = listOf(milk, eggs)))

        val content =
            mockMvc
                .perform(get("/shopping/items"))
                .andReturn()
                .response.contentAsString

        assertTrue(content.contains(">Milk<"))
        assertTrue(content.contains(">Eggs<"))
        assertTrue(content.indexOf("Milk") < content.indexOf("Purchased"))
        assertTrue(content.indexOf("Purchased") < content.indexOf("Eggs"))
    }

    @Test
    fun `renders purchase and rename controls for pending items`() {
        val milk = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(get("/shopping/items"))
            .andExpect(content().string(containsString("hx-trigger=\"change\"")))
            .andExpect(content().string(containsString("/shopping/items/${milk.id}/purchase")))
            .andExpect(content().string(containsString("data-action=\"rename-shopping-item\"")))
            .andExpect(content().string(containsString("data-item-id=\"${milk.id}\"")))
    }

    @Test
    fun `renders item names as plain text`() {
        repository.save(createShoppingList(items = listOf(createShoppingItem(name = "Merluza"))))

        mockMvc
            .perform(get("/shopping/items"))
            .andExpect(content().string(containsString(">Merluza<")))
            .andExpect(content().string(containsString("data-item-name=\"Merluza\"")))
            .andExpect(content().string(not(containsString("ShoppingItemName("))))
    }

    @Test
    fun `defaults to recent order`() {
        val older = createShoppingItem(name = "Older")
        val newer = createShoppingItem(name = "Newer")
        repository.save(createShoppingList(items = listOf(older, newer)))

        val content =
            mockMvc
                .perform(get("/shopping/items"))
                .andReturn()
                .response.contentAsString

        assertTrue(content.indexOf("Newer") < content.indexOf("Older"))
    }

    @Test
    fun `sorts by name`() {
        val banana = createShoppingItem(name = "banana")
        val apple = createShoppingItem(name = "Apple")
        repository.save(createShoppingList(items = listOf(banana, apple)))

        val content =
            mockMvc
                .perform(get("/shopping/items").param("sort", "name"))
                .andReturn()
                .response.contentAsString

        assertTrue(content.indexOf("Apple") < content.indexOf("banana"))
    }

    @Test
    fun `shows the empty state`() {
        mockMvc
            .perform(get("/shopping/items"))
            .andExpect(content().string(containsString("Nothing to buy")))
    }

    @Test
    fun `adds an item`() {
        mockMvc
            .perform(post("/shopping/items").param("name", " Milk "))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString(">Milk<")))
            .andExpect(content().string(not(containsString("ShoppingItemName"))))
    }

    @Test
    fun `blank name shows a toast`() {
        mockMvc
            .perform(post("/shopping/items").param("name", "   "))
            .andExpect(header().string("HX-Trigger", containsString("Name is required")))
    }

    @Test
    fun `duplicate name shows a toast`() {
        repository.save(createShoppingList(items = listOf(createShoppingItem(name = "Milk"))))

        mockMvc
            .perform(post("/shopping/items").param("name", "milk"))
            .andExpect(header().string("HX-Trigger", containsString("already exists")))
    }

    @Test
    fun `deletes an item`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        mockMvc
            .perform(delete("/shopping/items/{id}", item.id))
            .andExpect(status().isOk)
            .andExpect(content().string(not(containsString("Milk"))))
    }

    @Test
    fun `missing delete shows a toast`() {
        mockMvc
            .perform(delete("/shopping/items/{id}", "00000000-0000-0000-0000-000000000000"))
            .andExpect(header().string("HX-Trigger", containsString("not found")))
    }

    @Test
    fun `purchases an item`() {
        val milk = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(post("/shopping/items/{id}/purchase", milk.id))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("Purchased")))

        val storedList = repository.findAll().single()
        assertTrue(storedList.items.single().purchased)
    }

    @Test
    fun `unpurchases an item`() {
        val milk = createShoppingItem(name = "Milk", purchased = true)
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(post("/shopping/items/{id}/unpurchase", milk.id))
            .andExpect(status().isOk)

        val storedList = repository.findAll().single()
        assertFalse(storedList.items.single().purchased)
    }

    @Test
    fun `purchase missing shows a toast`() {
        mockMvc
            .perform(post("/shopping/items/{id}/purchase", "00000000-0000-0000-0000-000000000000"))
            .andExpect(header().string("HX-Trigger", containsString("not found")))
    }

    @Test
    fun `clears purchased items and keeps pending`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs", purchased = true)
        repository.save(createShoppingList(items = listOf(milk, eggs)))

        mockMvc
            .perform(delete("/shopping/purchased"))
            .andExpect(status().isOk)

        val storedList = repository.findAll().single()
        val items = storedList.items
        assertTrue(items.any { it.name.value == "Milk" })
        assertFalse(items.any { it.name.value == "Eggs" })
    }

    @Test
    fun `renames an item`() {
        val milk = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(put("/shopping/items/{id}", milk.id).param("name", "Oat milk"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString(">Oat milk<")))

        val storedList = repository.findAll().single()
        val renamed = storedList.items.single()
        assertEquals("Oat milk", renamed.name.value)
    }

    @Test
    fun `rename blank shows a toast`() {
        val milk = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(put("/shopping/items/{id}", milk.id).param("name", "   "))
            .andExpect(header().string("HX-Trigger", containsString("Name is required")))
    }

    @Test
    fun `rename duplicate shows a toast`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs")
        repository.save(createShoppingList(items = listOf(milk, eggs)))

        mockMvc
            .perform(put("/shopping/items/{id}", eggs.id).param("name", "milk"))
            .andExpect(header().string("HX-Trigger", containsString("already exists")))
    }

    @Test
    fun `rename missing shows a toast`() {
        mockMvc
            .perform(
                put("/shopping/items/{id}", "00000000-0000-0000-0000-000000000000")
                    .param("name", "Milk"),
            ).andExpect(header().string("HX-Trigger", containsString("not found")))
    }

    @Test
    fun `renders category options in the add form`() {
        mockMvc
            .perform(get("/shopping"))
            .andExpect(content().string(containsString("name=\"categoryId\"")))
            .andExpect(content().string(containsString("value=\"produce\"")))
            .andExpect(content().string(containsString("🥬 Produce")))
    }

    @Test
    fun `renders the per-row category selector`() {
        val milk = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(get("/shopping/items"))
            .andExpect(content().string(containsString("/shopping/items/${milk.id}/category")))
            .andExpect(content().string(containsString("Category for Milk")))
    }

    @Test
    fun `adds an item with a category`() {
        mockMvc
            .perform(
                post("/shopping/items")
                    .param("name", "Milk")
                    .param("categoryId", "dairy"),
            ).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        assertEquals("dairy", storedList.items.single().categoryId)
    }

    @Test
    fun `unknown category on add shows a toast`() {
        mockMvc
            .perform(
                post("/shopping/items")
                    .param("name", "Milk")
                    .param("categoryId", "nope"),
            ).andExpect(header().string("HX-Trigger", containsString("Unknown category")))
    }

    @Test
    fun `changes an item category`() {
        val milk = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(
                put("/shopping/items/{id}/category", milk.id)
                    .param("categoryId", "dairy"),
            ).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        assertEquals("dairy", storedList.items.single().categoryId)
    }

    @Test
    fun `clears an item category`() {
        val milk = createShoppingItem(name = "Milk", categoryId = "dairy")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(
                put("/shopping/items/{id}/category", milk.id)
                    .param("categoryId", ""),
            ).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        assertFalse(storedList.items.single().categoryId != null)
    }

    @Test
    fun `unknown category on set shows a toast`() {
        val milk = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(
                put("/shopping/items/{id}/category", milk.id)
                    .param("categoryId", "nope"),
            ).andExpect(header().string("HX-Trigger", containsString("Unknown category")))
    }

    @Test
    fun `groups pending items by category in config order`() {
        val bread = createShoppingItem(name = "Bread")
        val avocado = createShoppingItem(name = "Avocado", categoryId = "produce")
        val milk = createShoppingItem(name = "Milk", categoryId = "dairy")
        val apple = createShoppingItem(name = "Apple", categoryId = "produce")
        repository.save(createShoppingList(items = listOf(bread, avocado, milk, apple)))

        val content =
            mockMvc
                .perform(get("/shopping/items").param("sort", "category"))
                .andReturn()
                .response.contentAsString

        assertTrue(content.indexOf(">🥬 Produce</h3>") < content.indexOf(">🥛 Dairy</h3>"))
        assertTrue(content.indexOf(">🥛 Dairy</h3>") < content.indexOf(">Uncategorized</h3>"))
        assertTrue(content.indexOf(">Apple<") < content.indexOf(">Avocado<"))
    }

    @Test
    fun `shows a read-only category chip on purchased items`() {
        val milk = createShoppingItem(name = "Milk", purchased = true, categoryId = "dairy")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(get("/shopping/items"))
            .andExpect(content().string(containsString(">🥛 Dairy</span>")))
    }

    @Test
    fun `shows a fallback option for an unconfigured category`() {
        val milk = createShoppingItem(name = "Milk", categoryId = "legacy")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(get("/shopping/items"))
            .andExpect(content().string(containsString("value=\"legacy\"")))
    }

    @Test
    fun `renders the manual sort option`() {
        mockMvc
            .perform(get("/shopping"))
            .andExpect(content().string(containsString("data-sort=\"manual\"")))
            .andExpect(content().string(containsString("Manual</button>")))
    }

    @Test
    fun `renders manual controls only in manual mode`() {
        val milk = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(milk)))

        mockMvc
            .perform(get("/shopping/items").param("sort", "manual"))
            .andExpect(content().string(containsString("data-sort=\"MANUAL\"")))
            .andExpect(content().string(containsString("data-pending-list")))
            .andExpect(content().string(containsString("data-drag-handle")))
            .andExpect(content().string(containsString("move-shopping-item-up")))
            .andExpect(content().string(containsString("move-shopping-item-down")))

        mockMvc
            .perform(get("/shopping/items"))
            .andExpect(content().string(not(containsString("data-drag-handle"))))
    }

    @Test
    fun `reorders items through the web endpoint`() {
        val a = createShoppingItem(name = "A")
        val b = createShoppingItem(name = "B")
        repository.save(createShoppingList(items = listOf(a, b)))

        val content =
            mockMvc
                .perform(
                    put("/shopping/items/order")
                        .param("order", "${b.id},${a.id}")
                        .param("sort", "manual"),
                ).andExpect(status().isOk)
                .andReturn()
                .response.contentAsString

        assertTrue(content.indexOf(">B<") < content.indexOf(">A<"))

        val storedList = repository.findAll().single()
        val stored = storedList.items.associateBy { it.name.value }
        assertEquals(0, stored["B"]!!.position!!)
        assertEquals(1, stored["A"]!!.position!!)
    }

    @Test
    fun `invalid order shows a toast`() {
        val a = createShoppingItem(name = "A")
        repository.save(createShoppingList(items = listOf(a)))

        mockMvc
            .perform(
                put("/shopping/items/order")
                    .param("order", "not-a-uuid")
                    .param("sort", "manual"),
            ).andExpect(header().string("HX-Trigger", containsString("Invalid order")))
    }

    @Test
    fun `reorder with an unknown item shows a toast`() {
        val a = createShoppingItem(name = "A")
        repository.save(createShoppingList(items = listOf(a)))

        mockMvc
            .perform(
                put("/shopping/items/order")
                    .param("order", "00000000-0000-0000-0000-000000000000")
                    .param("sort", "manual"),
            ).andExpect(header().string("HX-Trigger", containsString("not found")))
    }
}
