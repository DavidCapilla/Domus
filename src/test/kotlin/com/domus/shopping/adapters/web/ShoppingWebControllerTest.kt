package com.domus.shopping.adapters.web

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import jakarta.servlet.http.Cookie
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
import java.util.UUID

@WebMvcTest(ShoppingWebController::class)
@Import(ShoppingControllerTestConfig::class)
class ShoppingWebControllerTest {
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
    fun `renders the page with nav and add form`() {
        mockMvc
            .perform(get("/shopping/lists/{listId}", listId))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("Shopping")))
            .andExpect(content().string(containsString("aria-current=\"page\"")))
            .andExpect(content().string(containsString("New shopping item")))
            .andExpect(content().string(containsString("hx-post=")))
    }

    @Test
    fun `returns 404 for an unknown list page`() {
        mockMvc
            .perform(get("/shopping/lists/{listId}", UUID.randomUUID()))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `serves local assets only`() {
        mockMvc
            .perform(get("/shopping/lists/{listId}", listId))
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
            .perform(get("/shopping/lists/{listId}/items", listId))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("shopping-list")))
            .andExpect(content().string(not(containsString("<html"))))
    }

    @Test
    fun `separates pending and purchased items`() {
        seed(createShoppingItem(name = "Milk"), createShoppingItem(name = "Eggs", purchased = true))

        val content =
            mockMvc
                .perform(get("/shopping/lists/{listId}/items", listId))
                .andReturn()
                .response.contentAsString

        assertTrue(content.contains(">Milk<"))
        assertTrue(content.contains(">Eggs<"))
        assertTrue(content.indexOf("Milk") < content.indexOf("Purchased"))
        assertTrue(content.indexOf("Purchased") < content.indexOf("Eggs"))
    }

    @Test
    fun `renders purchase and rename controls for pending items`() {
        seed(createShoppingItem(name = "Milk"))

        mockMvc
            .perform(get("/shopping/lists/{listId}/items", listId))
            .andExpect(content().string(containsString("hx-trigger=\"change\"")))
            .andExpect(content().string(containsString("data-action=\"rename-shopping-item\"")))
    }

    @Test
    fun `renders item names as plain text`() {
        seed(createShoppingItem(name = "Merluza"))

        mockMvc
            .perform(get("/shopping/lists/{listId}/items", listId))
            .andExpect(content().string(containsString(">Merluza<")))
            .andExpect(content().string(not(containsString("ShoppingItemName("))))
    }

    @Test
    fun `defaults to recent order`() {
        seed(createShoppingItem(name = "Older"), createShoppingItem(name = "Newer"))

        val content =
            mockMvc
                .perform(get("/shopping/lists/{listId}/items", listId))
                .andReturn()
                .response.contentAsString

        assertTrue(content.indexOf("Newer") < content.indexOf("Older"))
    }

    @Test
    fun `sorts by name`() {
        seed(createShoppingItem(name = "banana"), createShoppingItem(name = "Apple"))

        val content =
            mockMvc
                .perform(get("/shopping/lists/{listId}/items", listId).param("sort", "name"))
                .andReturn()
                .response.contentAsString

        assertTrue(content.indexOf("Apple") < content.indexOf("banana"))
    }

    @Test
    fun `shows the empty state`() {
        mockMvc
            .perform(get("/shopping/lists/{listId}/items", listId))
            .andExpect(content().string(containsString("Nothing to buy")))
    }

    @Test
    fun `adds an item`() {
        mockMvc
            .perform(
                post("/shopping/lists/{listId}/items", listId)
                    .param("name", " Milk "),
            ).andExpect(status().isOk)
            .andExpect(content().string(containsString(">Milk<")))

        assertThatStoredItem("Milk")
    }

    @Test
    fun `blank name shows a toast`() {
        mockMvc
            .perform(post("/shopping/lists/{listId}/items", listId).param("name", "   "))
            .andExpect(header().string("HX-Trigger", containsString("Name is required")))
    }

    @Test
    fun `duplicate name shows a toast`() {
        seed(createShoppingItem(name = "Milk"))

        mockMvc
            .perform(post("/shopping/lists/{listId}/items", listId).param("name", "milk"))
            .andExpect(header().string("HX-Trigger", containsString("already exists")))
    }

    @Test
    fun `deletes an item`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(delete("/shopping/lists/{listId}/items/{itemId}", listId, item.id))
            .andExpect(status().isOk)
            .andExpect(content().string(not(containsString("Milk"))))
    }

    @Test
    fun `missing delete shows a toast`() {
        mockMvc
            .perform(delete("/shopping/lists/{listId}/items/{itemId}", listId, UUID.randomUUID()))
            .andExpect(header().string("HX-Trigger", containsString("not found")))
    }

    @Test
    fun `purchases and unpurchases an item`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(post("/shopping/lists/{listId}/items/{itemId}/purchase", listId, item.id))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("Purchased")))

        val purchasedList = repository.findAll().single()
        assertTrue(purchasedList.items.single().purchased)

        mockMvc
            .perform(post("/shopping/lists/{listId}/items/{itemId}/unpurchase", listId, item.id))
            .andExpect(status().isOk)

        val pendingList = repository.findAll().single()
        assertFalse(pendingList.items.single().purchased)
    }

    @Test
    fun `clears purchased items and keeps pending`() {
        seed(createShoppingItem(name = "Milk"), createShoppingItem(name = "Eggs", purchased = true))

        mockMvc.perform(delete("/shopping/lists/{listId}/purchased", listId)).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        val items = storedList.items
        assertTrue(items.any { it.name.value == "Milk" })
        assertFalse(items.any { it.name.value == "Eggs" })
    }

    @Test
    fun `renames an item`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/{itemId}", listId, item.id)
                    .param("name", "Oat milk"),
            ).andExpect(status().isOk)
            .andExpect(content().string(containsString(">Oat milk<")))

        val storedList = repository.findAll().single()
        val renamed = storedList.items.single()
        assertEquals("Oat milk", renamed.name.value)
    }

    @Test
    fun `rename blank shows a toast`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/{itemId}", listId, item.id)
                    .param("name", "   "),
            ).andExpect(header().string("HX-Trigger", containsString("Name is required")))
    }

    @Test
    fun `rename duplicate shows a toast`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs")
        seed(milk, eggs)

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/{itemId}", listId, eggs.id)
                    .param("name", "milk"),
            ).andExpect(header().string("HX-Trigger", containsString("already exists")))
    }

    @Test
    fun `renders category options in the add form`() {
        mockMvc
            .perform(get("/shopping/lists/{listId}", listId))
            .andExpect(content().string(containsString("name=\"categoryId\"")))
            .andExpect(content().string(containsString("value=\"produce\"")))
            .andExpect(content().string(containsString("🥬 Produce")))
    }

    @Test
    fun `adds an item with a category`() {
        mockMvc
            .perform(
                post("/shopping/lists/{listId}/items", listId)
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
                post("/shopping/lists/{listId}/items", listId)
                    .param("name", "Milk")
                    .param("categoryId", "nope"),
            ).andExpect(header().string("HX-Trigger", containsString("Unknown category")))
    }

    @Test
    fun `changes and clears an item category`() {
        val item = createShoppingItem(name = "Milk")
        seed(item)

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/{itemId}/category", listId, item.id)
                    .param("categoryId", "dairy"),
            ).andExpect(status().isOk)

        val categorizedList = repository.findAll().single()
        assertEquals("dairy", categorizedList.items.single().categoryId)

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/{itemId}/category", listId, item.id)
                    .param("categoryId", ""),
            ).andExpect(status().isOk)

        val clearedList = repository.findAll().single()
        assertFalse(clearedList.items.single().categoryId != null)
    }

    @Test
    fun `groups pending items by category in config order`() {
        seed(
            createShoppingItem(name = "Bread"),
            createShoppingItem(name = "Avocado", categoryId = "produce"),
            createShoppingItem(name = "Milk", categoryId = "dairy"),
            createShoppingItem(name = "Apple", categoryId = "produce"),
        )

        val content =
            mockMvc
                .perform(get("/shopping/lists/{listId}/items", listId).param("sort", "category"))
                .andReturn()
                .response.contentAsString

        assertTrue(content.indexOf(">🥬 Produce</h3>") < content.indexOf(">🥛 Dairy</h3>"))
        assertTrue(content.indexOf(">🥛 Dairy</h3>") < content.indexOf(">Uncategorized</h3>"))
        assertTrue(content.indexOf(">Apple<") < content.indexOf(">Avocado<"))
    }

    @Test
    fun `renders manual controls only in manual mode`() {
        seed(createShoppingItem(name = "Milk"))

        mockMvc
            .perform(get("/shopping/lists/{listId}/items", listId).param("sort", "manual"))
            .andExpect(content().string(containsString("data-sort=\"MANUAL\"")))
            .andExpect(content().string(containsString("data-pending-list")))
            .andExpect(content().string(containsString("data-drag-handle")))

        mockMvc
            .perform(get("/shopping/lists/{listId}/items", listId))
            .andExpect(content().string(not(containsString("data-drag-handle"))))
    }

    @Test
    fun `reorders items through the web endpoint`() {
        val a = createShoppingItem(name = "A")
        val b = createShoppingItem(name = "B")
        seed(a, b)

        val content =
            mockMvc
                .perform(
                    put("/shopping/lists/{listId}/items/order", listId)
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
        seed(createShoppingItem(name = "A"))

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/order", listId)
                    .param("order", "not-a-uuid")
                    .param("sort", "manual"),
            ).andExpect(header().string("HX-Trigger", containsString("Invalid order")))
    }

    private fun assertThatStoredItem(name: String) {
        val storedList = repository.findAll().single()
        assertTrue(storedList.items.any { it.name.value == name })
    }

    @Test
    fun `renders the list index`() {
        mockMvc
            .perform(get("/shopping"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("Shopping Lists")))
            .andExpect(content().string(containsString("New list")))
            .andExpect(content().string(containsString("Shopping")))
    }

    @Test
    fun `shows a preview of pending items on the list index`() {
        repository.clear()
        repository.save(
            createShoppingList(
                name = "Groceries",
                items =
                    listOf(
                        createShoppingItem(name = "Milk"),
                        createShoppingItem(name = "Eggs", purchased = true),
                        createShoppingItem(name = "Bread"),
                        createShoppingItem(name = "Apples"),
                        createShoppingItem(name = "Cheese"),
                    ),
            ),
        )

        val content =
            mockMvc
                .perform(get("/shopping"))
                .andReturn()
                .response.contentAsString

        assertTrue(content.contains("Milk, Bread, Apples"))
        assertTrue(content.contains("+1 more"))
        assertFalse(content.contains("Eggs"))
        assertFalse(content.contains("Cheese"))
    }

    @Test
    fun `shows the empty preview state when a list has no pending items`() {
        seed(createShoppingItem(name = "Milk", purchased = true))

        val content =
            mockMvc
                .perform(get("/shopping"))
                .andReturn()
                .response.contentAsString

        assertTrue(content.contains("No items to buy"))
        assertFalse(content.contains("Milk"))
    }

    @Test
    fun `renders a back arrow to the lists index`() {
        mockMvc
            .perform(get("/shopping/lists/{listId}", listId))
            .andExpect(content().string(containsString("aria-label=\"Back to shopping lists\"")))
            .andExpect(content().string(containsString("href=\"/shopping\"")))
    }

    @Test
    fun `renders the list page header with selector and actions`() {
        mockMvc
            .perform(get("/shopping/lists/{listId}", listId))
            .andExpect(content().string(containsString("data-list-selector")))
            .andExpect(content().string(containsString("data-action=\"create-list\"")))
            .andExpect(content().string(containsString("data-action=\"rename-list\"")))
            .andExpect(content().string(containsString("data-action=\"delete-list\"")))
    }

    @Test
    fun `creates a list and redirects to it`() {
        mockMvc
            .perform(post("/shopping/lists").param("name", "Hardware"))
            .andExpect(status().isOk)
            .andExpect(header().string("HX-Redirect", containsString("/shopping/lists/")))

        assertEquals(2, repository.findAll().size)
    }

    @Test
    fun `duplicate list name shows a toast`() {
        mockMvc
            .perform(post("/shopping/lists").param("name", "Shopping"))
            .andExpect(header().string("HX-Trigger", containsString("already exists")))
    }

    @Test
    fun `renames a list and redirects`() {
        mockMvc
            .perform(put("/shopping/lists/{listId}", listId).param("name", "Hardware"))
            .andExpect(status().isOk)
            .andExpect(header().string("HX-Redirect", containsString("/shopping/lists/$listId")))

        val storedList = repository.findAll().single()
        assertEquals("Hardware", storedList.name.value)
    }

    @Test
    fun `deletes a list and redirects to the index`() {
        mockMvc
            .perform(delete("/shopping/lists/{listId}", listId))
            .andExpect(status().isOk)
            .andExpect(header().string("HX-Redirect", "/shopping"))

        assertTrue(repository.findAll().isEmpty())
    }

    @Test
    fun `shared nav shows the member switcher and first visit prompt on shopping lists`() {
        mockMvc
            .perform(get("/shopping"))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("id=\"member-switcher\"")))
            .andExpect(content().string(containsString("Who are you?")))
            .andExpect(content().string(containsString("name=\"returnTo\" value=\"/shopping\"")))
    }

    @Test
    fun `shared nav shows the selected member on a shopping list`() {
        mockMvc
            .perform(get("/shopping/lists/{listId}", listId).cookie(Cookie("domus.selected-user", "partner")))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("id=\"member-switcher\"")))
            .andExpect(content().string(containsString("selected=\"selected\">🌷 Partner</option>")))
            .andExpect(content().string(not(containsString("Who are you?"))))
    }
}
