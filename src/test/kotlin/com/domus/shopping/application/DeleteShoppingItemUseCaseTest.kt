package com.domus.shopping.application

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class DeleteShoppingItemUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = DeleteShoppingItemUseCase(repository)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `deletes an existing item`() {
        val item = createShoppingItem(name = "Milk")
        val list = createShoppingList(items = listOf(item))
        repository.save(list)

        useCase.delete(list.id, item.id)

        assertThat(repository.findAll().single().items).isEmpty()
    }

    @Test
    fun `throws when the item is missing`() {
        val list = createShoppingList()
        repository.save(list)

        assertThatThrownBy { useCase.delete(list.id, UUID.randomUUID()) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `throws when the list is missing`() {
        assertThatThrownBy { useCase.delete(UUID.randomUUID(), UUID.randomUUID()) }
            .isInstanceOf(ShoppingListNotFoundException::class.java)
    }
}
