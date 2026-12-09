package com.domus.shopping.application

import com.domus.shopping.adapters.web.FakeShoppingItemRepository
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class AddShoppingItemUseCaseTest {
    private val repository = FakeShoppingItemRepository()
    private val useCase = AddShoppingItemUseCase(repository)

    @Test
    fun `adds an item`() {
        val item = useCase.add(" Milk ")

        assertThat(item.name.value).isEqualTo("Milk")
        assertThat(repository.findAll()).containsExactly(item)
    }

    @Test
    fun `rejects a duplicate pending name case-insensitively`() {
        useCase.add("Milk")

        assertThatThrownBy { useCase.add("milk") }.isInstanceOf(ShoppingItemAlreadyExistsException::class.java)
    }

    @Test
    fun `rejects a blank name`() {
        assertThatThrownBy { useCase.add("   ") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `rejects a comma in the name`() {
        assertThatThrownBy { useCase.add("Milk, eggs") }.isInstanceOf(IllegalArgumentException::class.java)
    }
}
