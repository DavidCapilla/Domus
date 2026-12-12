package com.domus.shopping.application

import com.domus.shopping.FakeShoppingCategories
import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.UnknownShoppingCategoryException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class SetShoppingItemCategoryUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = SetShoppingItemCategoryUseCase(repository, FakeShoppingCategories)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `sets and clears the category and persists it`() {
        val item = createShoppingItem(name = "Milk")
        val list = createShoppingList(items = listOf(item))
        repository.save(list)

        val categorized = useCase.setCategory(list.id, item.id, FakeShoppingCategories.dairy.id)
        val stored = categorized.items.single()
        assertThat(stored.categoryId).isEqualTo("dairy")

        val cleared = useCase.setCategory(list.id, item.id, null)
        assertThat(cleared.items.single().categoryId).isNull()
    }

    @Test
    fun `rejects an unknown category`() {
        val item = createShoppingItem(name = "Milk")
        val list = createShoppingList(items = listOf(item))
        repository.save(list)

        assertThatThrownBy { useCase.setCategory(list.id, item.id, "nope") }
            .isInstanceOf(UnknownShoppingCategoryException::class.java)
    }

    @Test
    fun `fails when the item is missing`() {
        val list = createShoppingList()
        repository.save(list)

        assertThatThrownBy { useCase.setCategory(list.id, UUID.randomUUID(), null) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `fails when the list is missing`() {
        assertThatThrownBy { useCase.setCategory(UUID.randomUUID(), UUID.randomUUID(), null) }
            .isInstanceOf(ShoppingListNotFoundException::class.java)
    }
}
