package com.domus.shopping.adapters.web

import com.domus.shopping.FakeShoppingListRepository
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

@WebMvcTest(ShoppingListsController::class)
@Import(ShoppingControllerTestConfig::class)
class ShoppingListsControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: FakeShoppingListRepository

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `lists lists sorted by name`() {
        repository.save(createShoppingList(name = "Zoo"))
        repository.save(createShoppingList(name = "apple"))

        mockMvc
            .perform(get("/api/shopping/lists"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("apple"))
            .andExpect(jsonPath("$[1].name").value("Zoo"))
    }

    @Test
    fun `creates a list`() {
        mockMvc
            .perform(
                post("/api/shopping/lists")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Groceries"}"""),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("Groceries"))
    }

    @Test
    fun `duplicate list name returns 409`() {
        repository.save(createShoppingList(name = "Groceries"))

        mockMvc
            .perform(
                post("/api/shopping/lists")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"groceries"}"""),
            ).andExpect(status().isConflict)
    }

    @Test
    fun `blank list name returns 400`() {
        mockMvc
            .perform(
                post("/api/shopping/lists")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"  "}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `gets a list by id`() {
        val list = createShoppingList(name = "Groceries")
        repository.save(list)

        mockMvc
            .perform(get("/api/shopping/lists/{id}", list.id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Groceries"))
    }

    @Test
    fun `unknown list returns 404`() {
        mockMvc
            .perform(get("/api/shopping/lists/{id}", "00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun `renames a list`() {
        val list = createShoppingList(name = "Groceries")
        repository.save(list)

        mockMvc
            .perform(
                put("/api/shopping/lists/{id}", list.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Hardware"}"""),
            ).andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Hardware"))
    }

    @Test
    fun `renaming to a duplicate returns 409`() {
        val groceries = createShoppingList(name = "Groceries")
        val hardware = createShoppingList(name = "Hardware")
        repository.save(groceries)
        repository.save(hardware)

        mockMvc
            .perform(
                put("/api/shopping/lists/{id}", hardware.id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"groceries"}"""),
            ).andExpect(status().isConflict)
    }

    @Test
    fun `deletes a list`() {
        val list = createShoppingList(name = "Groceries")
        repository.save(list)

        mockMvc.perform(delete("/api/shopping/lists/{id}", list.id)).andExpect(status().isOk)

        assertThat(repository.findAll()).isEmpty()
    }

    @Test
    fun `deleting an unknown list returns 404`() {
        mockMvc
            .perform(delete("/api/shopping/lists/{id}", "00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }
}
