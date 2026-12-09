package com.domus.shopping.application

import com.domus.shopping.adapters.web.FakeShoppingItemRepository
import com.domus.shopping.createShoppingItem
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class ListShoppingItemsUseCaseTest {
    private val repository = FakeShoppingItemRepository()
    private val useCase = ListShoppingItemsUseCase(repository)

    @Test
    fun `recent is newest first`() {
        repository.save(createShoppingItem(name = "First"))
        repository.save(createShoppingItem(name = "Second"))

        assertThat(useCase.getItems(ShoppingSort.RECENT).map { it.name.value }).containsExactly("Second", "First")
    }

    @Test
    fun `name sorts case-insensitively`() {
        repository.save(createShoppingItem(name = "banana"))
        repository.save(createShoppingItem(name = "Apple"))

        assertThat(useCase.getItems(ShoppingSort.NAME).map { it.name.value }).containsExactly("Apple", "banana")
    }

    @Test
    fun `from maps query values`() {
        assertThat(ShoppingSort.from(null)).isEqualTo(ShoppingSort.RECENT)
        assertThat(ShoppingSort.from("name")).isEqualTo(ShoppingSort.NAME)
        assertThatThrownBy { ShoppingSort.from("bogus") }.isInstanceOf(IllegalArgumentException::class.java)
    }
}
