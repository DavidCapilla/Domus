package com.domus.shopping.application

import com.domus.shopping.adapters.web.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class DeleteShoppingItemUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = DeleteShoppingItemUseCase(repository, CurrentShoppingList(repository))

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `deletes an existing item`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        useCase.delete(item.id)

        assertThat(repository.findAll().single().items).isEmpty()
    }

    @Test
    fun `throws when the item is missing`() {
        repository.save(createShoppingList())

        assertThatThrownBy { useCase.delete(UUID.randomUUID()) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `throws when there is no list`() {
        assertThatThrownBy { useCase.delete(UUID.randomUUID()) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }
}
