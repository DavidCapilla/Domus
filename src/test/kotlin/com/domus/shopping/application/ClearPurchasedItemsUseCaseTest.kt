package com.domus.shopping.application

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class ClearPurchasedItemsUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = ClearPurchasedItemsUseCase(repository)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `removes purchased items and keeps pending`() {
        val pending = createShoppingItem(name = "Milk")
        val purchased = createShoppingItem(name = "Eggs", purchased = true)
        val list = createShoppingList(items = listOf(pending, purchased))
        repository.save(list)

        val updated = useCase.clear(list.id)

        assertThat(updated.items).containsExactly(pending)
        val storedList = repository.findAll().single()
        val storedItems = storedList.items
        assertThat(storedItems).containsExactly(pending)
    }

    @Test
    fun `fails when the list is missing`() {
        assertThatThrownBy { useCase.clear(UUID.randomUUID()) }
            .isInstanceOf(ShoppingListNotFoundException::class.java)
    }
}
