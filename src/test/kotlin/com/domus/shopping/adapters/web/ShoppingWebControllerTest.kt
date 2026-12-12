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
}
