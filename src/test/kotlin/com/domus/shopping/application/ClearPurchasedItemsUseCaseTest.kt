package com.domus.shopping.application

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ClearPurchasedItemsUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = ClearPurchasedItemsUseCase(repository, CurrentShoppingList(repository))

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `removes purchased items and keeps pending`() {
        val pending = createShoppingItem(name = "Milk")
        val purchased = createShoppingItem(name = "Eggs", purchased = true)
        repository.save(createShoppingList(items = listOf(pending, purchased)))

        val list = useCase.clear()!!

        assertThat(list.items).containsExactly(pending)
        val storedItems = repository.findAll().single().items
        assertThat(storedItems).containsExactly(pending)
    }

    @Test
    fun `returns null when there is no list`() {
        assertThat(useCase.clear()).isNull()
    }
}
