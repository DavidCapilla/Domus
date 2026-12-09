package com.domus.shopping.application

import com.domus.shopping.adapters.web.FakeShoppingItemRepository
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.createShoppingItem
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.UUID

class DeleteShoppingItemUseCaseTest {
    private val repository = FakeShoppingItemRepository()
    private val useCase = DeleteShoppingItemUseCase(repository)

    @Test
    fun `deletes an existing item`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(item)

        useCase.delete(item.id)

        assertThat(repository.findAll()).isEmpty()
    }

    @Test
    fun `throws when the item is missing`() {
        assertThatThrownBy { useCase.delete(UUID.randomUUID()) }.isInstanceOf(ShoppingItemNotFoundException::class.java)
    }
}
