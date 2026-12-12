package com.domus.shopping.application

import com.domus.shopping.FakeShoppingCategories
import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.UnknownShoppingCategoryException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AddShoppingItemUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = AddShoppingItemUseCase(repository, CurrentShoppingList(repository), FakeShoppingCategories)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `creates the default list and adds the item`() {
        val list = useCase.add(" Milk ")
        val item = list.items.single()

        assertThat(list.name.value).isEqualTo("Shopping")
        assertThat(item.name.value).isEqualTo("Milk")
        assertThat(repository.findAll().single()).isEqualTo(list)
    }

    @Test
    fun `adds to an existing list`() {
        val existing = createShoppingList(items = listOf(createShoppingItem(name = "Eggs")))
        repository.save(existing)

        val list = useCase.add("Milk")

        assertThat(list.id).isEqualTo(existing.id)
        assertThat(list.items.map { it.name.value }).containsExactly("Eggs", "Milk")
    }

    @Test
    fun `rejects a duplicate pending name case-insensitively`() {
        useCase.add("Milk")

        assertThatThrownBy { useCase.add("milk") }.isInstanceOf(ShoppingItemAlreadyExistsException::class.java)
    }

    @Test
    fun `re-adding a purchased name reactivates it`() {
        val purchased = createShoppingItem(name = "Milk", purchased = true)
        repository.save(createShoppingList(items = listOf(purchased)))

        val list = useCase.add("milk")

        val item = list.items.single()
        assertThat(item.id).isEqualTo(purchased.id)
        assertThat(item.purchased).isFalse()
    }

    @Test
    fun `rejects a blank name`() {
        assertThatThrownBy { useCase.add("   ") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `rejects a line break in the name`() {
        assertThatThrownBy { useCase.add("Milk\nEggs") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `adds an item with a known category`() {
        val list = useCase.add("Milk", FakeShoppingCategories.dairy.id)

        assertThat(list.items.single().categoryId).isEqualTo("dairy")
    }

    @Test
    fun `rejects an unknown category`() {
        assertThatThrownBy { useCase.add("Milk", "nope") }
            .isInstanceOf(UnknownShoppingCategoryException::class.java)
    }
}
