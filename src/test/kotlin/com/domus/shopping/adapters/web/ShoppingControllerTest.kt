package com.domus.shopping.adapters.web

import com.domus.shopping.createShoppingItem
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
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(ShoppingController::class)
@Import(ShoppingControllerTestConfig::class)
class ShoppingControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: FakeShoppingItemRepository

    @BeforeEach
    fun setUp() {
        repository.reset()
    }

    @Test
    fun `getItems returns the list`() {
        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("Placeholder item"))
    }

    @Test
    fun `getItems defaults to recent order`() {
        repository.save(createShoppingItem(name = "Older"))
        repository.save(createShoppingItem(name = "Newer"))

        mockMvc
            .perform(get("/api/shopping"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("Newer"))
            .andExpect(jsonPath("$[1].name").value("Older"))
    }

    @Test
    fun `getItems sorts by name when requested`() {
        repository.save(createShoppingItem(name = "banana"))
        repository.save(createShoppingItem(name = "Apple"))

        mockMvc
            .perform(get("/api/shopping").param("sort", "name"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("Apple"))
            .andExpect(jsonPath("$[1].name").value("banana"))
    }

    @Test
    fun `getItems returns 400 for an unknown sort`() {
        mockMvc
            .perform(get("/api/shopping").param("sort", "bogus"))
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `addItem creates an item`() {
        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk"}"""),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.name").value("Milk"))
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
    fun `addItem returns 400 for a comma in the name`() {
        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"Milk, eggs"}"""),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `addItem returns 409 for a duplicate pending name`() {
        mockMvc
            .perform(
                post("/api/shopping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""{"name":"placeholder ITEM"}"""),
            ).andExpect(status().isConflict)
    }

    @Test
    fun `deleteItem removes the item`() {
        val id = repository.allItems.first().id

        mockMvc
            .perform(delete("/api/shopping/{id}", id))
            .andExpect(status().isOk)
    }

    @Test
    fun `deleteItem returns 404 when missing`() {
        mockMvc
            .perform(delete("/api/shopping/{id}", "00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound)
    }
}
