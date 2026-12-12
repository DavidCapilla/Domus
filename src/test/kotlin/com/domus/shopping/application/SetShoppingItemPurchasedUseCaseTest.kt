package com.domus.shopping.application

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class SetShoppingItemPurchasedUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = SetShoppingItemPurchasedUseCase(repository, CurrentShoppingList(repository))

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `marks the item purchased and persists it`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        val list = useCase.setPurchased(item.id, purchased = true)

        assertThat(list.items.single().purchased).isTrue()
        val storedList = repository.findAll().single()
        val stored = storedList.items.single()
        assertThat(stored.purchased).isTrue()
    }

    @Test
    fun `marks the item pending and persists it`() {
        val item = createShoppingItem(name = "Milk", purchased = true)
        repository.save(createShoppingList(items = listOf(item)))

        val list = useCase.setPurchased(item.id, purchased = false)

        assertThat(list.items.single().purchased).isFalse()
        val storedList = repository.findAll().single()
        val stored = storedList.items.single()
        assertThat(stored.purchased).isFalse()
    }

    @Test
    fun `fails when the item is missing`() {
        repository.save(createShoppingList())

        assertThatThrownBy { useCase.setPurchased(UUID.randomUUID(), purchased = true) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `fails when there is no list`() {
        assertThatThrownBy { useCase.setPurchased(UUID.randomUUID(), purchased = true) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }
}
