package com.domus.shopping.application

import com.domus.shopping.FakeShoppingCategories
import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.UnknownShoppingCategoryException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class AddShoppingItemUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = AddShoppingItemUseCase(repository, FakeShoppingCategories)
    private lateinit var list: ShoppingList

    @BeforeEach
    fun setUp() {
        repository.clear()
        list = createShoppingList(name = "Shopping")
        repository.save(list)
    }

    @Test
    fun `adds an item to the list`() {
        val updated = useCase.add(list.id, " Milk ")
        val item = updated.items.single()

        assertThat(item.name.value).isEqualTo("Milk")
        assertThat(repository.findAll().single()).isEqualTo(updated)
    }

    @Test
    fun `adds to a list with items`() {
        val existing = createShoppingList(items = listOf(createShoppingItem(name = "Eggs")))
        repository.save(existing)

        val updated = useCase.add(existing.id, "Milk")

        assertThat(updated.id).isEqualTo(existing.id)
        assertThat(updated.items.map { it.name.value }).containsExactly("Eggs", "Milk")
    }

    @Test
    fun `rejects a duplicate pending name case-insensitively`() {
        useCase.add(list.id, "Milk")

        assertThatThrownBy { useCase.add(list.id, "milk") }.isInstanceOf(ShoppingItemAlreadyExistsException::class.java)
    }

    @Test
    fun `re-adding a purchased name reactivates it`() {
        val purchased = createShoppingItem(name = "Milk", purchased = true)
        val withItem = createShoppingList(items = listOf(purchased))
        repository.save(withItem)

        val updated = useCase.add(withItem.id, "milk")
        val item = updated.items.single()

        assertThat(item.id).isEqualTo(purchased.id)
        assertThat(item.purchased).isFalse()
    }

    @Test
    fun `rejects a blank name`() {
        assertThatThrownBy { useCase.add(list.id, "   ") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `rejects a line break in the name`() {
        assertThatThrownBy { useCase.add(list.id, "Milk\nEggs") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `adds an item with a known category`() {
        val updated = useCase.add(list.id, "Milk", FakeShoppingCategories.dairy.id)

        assertThat(updated.items.single().categoryId).isEqualTo("dairy")
    }

    @Test
    fun `rejects an unknown category`() {
        assertThatThrownBy { useCase.add(list.id, "Milk", "nope") }
            .isInstanceOf(UnknownShoppingCategoryException::class.java)
    }

    @Test
    fun `rejects an unknown list`() {
        assertThatThrownBy { useCase.add(UUID.randomUUID(), "Milk") }
            .isInstanceOf(ShoppingListNotFoundException::class.java)
    }
}
