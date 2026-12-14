package com.domus.shopping.adapters.web

import com.domus.shopping.core.ShoppingListRepository
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
class ShoppingWebIntegrationTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: ShoppingListRepository

    @Value("\${domus.persistence.shopping.dir}")
    private lateinit var shoppingDir: String

    private lateinit var listId: UUID

    @BeforeEach
    fun setUp() {
        val directory = Path.of(shoppingDir)
        if (Files.exists(directory)) {
            val files = Files.list(directory).use { it.toList() }
            files.forEach { Files.deleteIfExists(it) }
        }
        val list = createShoppingList(name = "Groceries")
        repository.save(list)
        listId = list.id
    }

    @Test
    fun `purchases unpurchases renames and clears through the web endpoints`() {
        mockMvc
            .perform(
                post("/shopping/lists/{listId}/items", listId)
                    .param("name", "Milk")
                    .param("categoryId", "dairy"),
            ).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        val item = storedList.items.single()
        assertThat(item.categoryId).isEqualTo("dairy")

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/{itemId}", listId, item.id)
                    .param("name", "Oat milk"),
            ).andExpect(status().isOk)
            .andExpect(content().string(containsString(">Oat milk<")))

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/{itemId}/category", listId, item.id)
                    .param("categoryId", "produce"),
            ).andExpect(status().isOk)
        val categorizedList = repository.findAll().single()
        val categorizedItem = categorizedList.items.single()
        assertThat(categorizedItem.categoryId).isEqualTo("produce")

        mockMvc
            .perform(post("/shopping/lists/{listId}/items/{itemId}/purchase", listId, item.id))
            .andExpect(status().isOk)
        val purchasedList = repository.findAll().single()
        val purchasedItem = purchasedList.items.single()
        assertThat(purchasedItem.purchased).isTrue()

        mockMvc
            .perform(get("/shopping/lists/{listId}", listId))
            .andExpect(status().isOk)
            .andExpect(content().string(containsString("Purchased")))
            .andExpect(content().string(containsString("Oat milk")))
            .andExpect(content().string(containsString("Produce")))

        mockMvc
            .perform(post("/shopping/lists/{listId}/items/{itemId}/unpurchase", listId, item.id))
            .andExpect(status().isOk)
        val unpurchasedList = repository.findAll().single()
        val unpurchasedItem = unpurchasedList.items.single()
        assertThat(unpurchasedItem.purchased).isFalse()

        mockMvc
            .perform(post("/shopping/lists/{listId}/items/{itemId}/purchase", listId, item.id))
            .andExpect(status().isOk)
        mockMvc.perform(delete("/shopping/lists/{listId}/purchased", listId)).andExpect(status().isOk)

        val clearedList = repository.findAll().single()
        assertThat(clearedList.items).isEmpty()
    }

    @Test
    fun `reorders items through the web endpoint`() {
        mockMvc.perform(post("/shopping/lists/{listId}/items", listId).param("name", "Milk")).andExpect(status().isOk)
        mockMvc.perform(post("/shopping/lists/{listId}/items", listId).param("name", "Eggs")).andExpect(status().isOk)

        val storedList = repository.findAll().single()
        val milk = storedList.items.first { it.name.value == "Milk" }
        val eggs = storedList.items.first { it.name.value == "Eggs" }

        mockMvc
            .perform(
                put("/shopping/lists/{listId}/items/order", listId)
                    .param("order", "${eggs.id},${milk.id}")
                    .param("sort", "manual"),
            ).andExpect(status().isOk)

        val reorderedList = repository.findAll().single()
        val positions = reorderedList.items.associate { it.name.value to it.position }
        assertThat(positions["Eggs"]).isEqualTo(0)
        assertThat(positions["Milk"]).isEqualTo(1)
    }
}
