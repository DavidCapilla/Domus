package com.domus.shopping.core

import com.domus.shopping.createShoppingItem
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.UUID

class ShoppingListTest {
    private val list = ShoppingList(id = UUID.randomUUID(), name = ShoppingListName.of("Shopping"))

    @Test
    fun `adds an item with a generated id`() {
        val updated = list.addItem(ShoppingItemName.of("Milk"))
        val item = updated.items.single()

        assertThat(updated.items).hasSize(1)
        assertThat(item.name.value).isEqualTo("Milk")
        assertThat(item.id).isNotNull()
    }

    @Test
    fun `rejects a duplicate pending name case-insensitively`() {
        val updated = list.addItem(ShoppingItemName.of("Milk"))

        assertThatThrownBy { updated.addItem(ShoppingItemName.of("milk")) }
            .isInstanceOf(ShoppingItemAlreadyExistsException::class.java)
    }

    @Test
    fun `removes an item`() {
        val item = createShoppingItem(name = "Milk")
        val updated = list.copy(items = listOf(item)).removeItem(item.id)

        assertThat(updated.items).isEmpty()
    }

    @Test
    fun `rejects removing a missing item`() {
        assertThatThrownBy { list.removeItem(UUID.randomUUID()) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `trims the list name`() {
        assertThat(ShoppingListName.of("  Shopping  ").value).isEqualTo("Shopping")
    }

    @Test
    fun `validates the list name`() {
        assertThatThrownBy { ShoppingListName.of("   ") }.isInstanceOf(IllegalArgumentException::class.java)
        assertThatThrownBy { ShoppingListName.of("a".repeat(101)) }.isInstanceOf(IllegalArgumentException::class.java)
        assertThatThrownBy { ShoppingListName.of("A\nB") }.isInstanceOf(IllegalArgumentException::class.java)
    }
}
