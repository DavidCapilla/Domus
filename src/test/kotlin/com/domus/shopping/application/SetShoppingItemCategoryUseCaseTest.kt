package com.domus.shopping.application

import com.domus.shopping.FakeShoppingCategories
import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemNotFoundException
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
    private val useCase = SetShoppingItemCategoryUseCase(repository, CurrentShoppingList(repository), FakeShoppingCategories)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `sets and clears the category and persists it`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        val categorized = useCase.setCategory(item.id, FakeShoppingCategories.dairy.id)
        val stored = categorized.items.single()
        assertThat(stored.categoryId).isEqualTo("dairy")

        val cleared = useCase.setCategory(item.id, null)
        assertThat(cleared.items.single().categoryId).isNull()
    }

    @Test
    fun `rejects an unknown category`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        assertThatThrownBy { useCase.setCategory(item.id, "nope") }
            .isInstanceOf(UnknownShoppingCategoryException::class.java)
    }

    @Test
    fun `fails when the item is missing`() {
        repository.save(createShoppingList())

        assertThatThrownBy { useCase.setCategory(UUID.randomUUID(), null) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }
}
