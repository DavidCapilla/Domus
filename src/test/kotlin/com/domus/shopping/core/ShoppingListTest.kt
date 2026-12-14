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

    @Test
    fun `re-adding a purchased name reactivates it`() {
        val purchased = createShoppingItem(name = "Milk", purchased = true)

        val updated = list.copy(items = listOf(purchased)).addItem(ShoppingItemName.of("milk"))

        val reactivated = updated.items.single()
        assertThat(reactivated.id).isEqualTo(purchased.id)
        assertThat(reactivated.purchased).isFalse()
    }

    @Test
    fun `reactivating a purchased item moves it to the newest position`() {
        val milk = createShoppingItem(name = "Milk", purchased = true)
        val eggs = createShoppingItem(name = "Eggs")

        val updated = list.copy(items = listOf(milk, eggs)).addItem(ShoppingItemName.of("Milk"))

        assertThat(updated.items.map { it.name.value }).containsExactly("Eggs", "Milk")
    }

    @Test
    fun `marks an item purchased and back`() {
        val item = createShoppingItem(name = "Milk")
        val withItem = list.copy(items = listOf(item))

        val purchased = withItem.purchase(item.id)
        val pending = purchased.unpurchase(item.id)

        assertThat(purchased.items.single().purchased).isTrue()
        assertThat(pending.items.single().purchased).isFalse()
    }

    @Test
    fun `purchasing a missing item fails`() {
        assertThatThrownBy { list.purchase(UUID.randomUUID()) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `clear purchased keeps pending items`() {
        val pending = createShoppingItem(name = "Milk")
        val purchased = createShoppingItem(name = "Eggs", purchased = true)

        val updated = list.copy(items = listOf(pending, purchased)).clearPurchased()

        assertThat(updated.items).containsExactly(pending)
    }

    @Test
    fun `renames an item`() {
        val item = createShoppingItem(name = "Milk")

        val updated = list.copy(items = listOf(item)).renameItem(item.id, ShoppingItemName.of("Oat milk"))

        val updatedItem = updated.items.single()
        assertThat(updatedItem.name.value).isEqualTo("Oat milk")
    }

    @Test
    fun `renaming to the same name keeps the original`() {
        val item = createShoppingItem(name = "Milk")
        val withItem = list.copy(items = listOf(item))

        val updated = withItem.renameItem(item.id, ShoppingItemName.of("MILK"))

        assertThat(updated).isSameAs(withItem)
    }

    @Test
    fun `renaming to another used name fails`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs")
        val withItems = list.copy(items = listOf(milk, eggs))

        assertThatThrownBy { withItems.renameItem(eggs.id, ShoppingItemName.of("milk")) }
            .isInstanceOf(ShoppingItemAlreadyExistsException::class.java)
    }

    @Test
    fun `renaming to a purchased item name fails`() {
        val milk = createShoppingItem(name = "Milk", purchased = true)
        val eggs = createShoppingItem(name = "Eggs")
        val withItems = list.copy(items = listOf(milk, eggs))

        assertThatThrownBy { withItems.renameItem(eggs.id, ShoppingItemName.of("Milk")) }
            .isInstanceOf(ShoppingItemAlreadyExistsException::class.java)
    }

    @Test
    fun `renaming a missing item fails`() {
        assertThatThrownBy { list.renameItem(UUID.randomUUID(), ShoppingItemName.of("Milk")) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `adds an item with a category`() {
        val updated = list.addItem(ShoppingItemName.of("Milk"), categoryId = "dairy")

        assertThat(updated.items.single().categoryId).isEqualTo("dairy")
    }

    @Test
    fun `sets and clears a category`() {
        val item = createShoppingItem(name = "Milk")
        val categorized = list.copy(items = listOf(item)).setCategory(item.id, "dairy")

        assertThat(categorized.items.single().categoryId).isEqualTo("dairy")

        val cleared = categorized.setCategory(item.id, null)
        assertThat(cleared.items.single().categoryId).isNull()
    }

    @Test
    fun `setting a category on a missing item fails`() {
        assertThatThrownBy { list.setCategory(UUID.randomUUID(), "dairy") }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `reactivating a purchased item keeps its category`() {
        val purchased = createShoppingItem(name = "Milk", purchased = true, categoryId = "dairy")

        val updated = list.copy(items = listOf(purchased)).addItem(ShoppingItemName.of("milk"))

        assertThat(updated.items.single().categoryId).isEqualTo("dairy")
    }

    @Test
    fun `reorders pending items`() {
        val a = createShoppingItem(name = "A")
        val b = createShoppingItem(name = "B")
        val c = createShoppingItem(name = "C")

        val updated = list.copy(items = listOf(a, b, c)).reorderPending(listOf(c.id, a.id, b.id))

        assertThat(updated.items.map { it.name.value to it.position })
            .containsExactly("A" to 1, "B" to 2, "C" to 0)
    }

    @Test
    fun `reorder ignores purchased and duplicate ids`() {
        val a = createShoppingItem(name = "A")
        val b = createShoppingItem(name = "B", purchased = true)

        val updated = list.copy(items = listOf(a, b)).reorderPending(listOf(b.id, a.id, a.id))

        assertThat(updated.items.single { it.id == a.id }.position).isEqualTo(0)
        assertThat(updated.items.single { it.id == b.id }.position).isNull()
    }

    @Test
    fun `reorder with an unknown id fails`() {
        val a = createShoppingItem(name = "A")

        assertThatThrownBy { list.copy(items = listOf(a)).reorderPending(listOf(UUID.randomUUID())) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `renames the list`() {
        val renamed = list.rename(ShoppingListName.of("Groceries"))

        assertThat(renamed.name.value).isEqualTo("Groceries")
        assertThat(renamed.id).isEqualTo(list.id)
    }

    @Test
    fun `renaming the list to the same name is a no-op`() {
        val renamed = list.rename(ShoppingListName.of("shopping"))

        assertThat(renamed).isSameAs(list)
    }
}
