package com.domus.shopping.application

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class RenameShoppingItemUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = RenameShoppingItemUseCase(repository, CurrentShoppingList(repository))

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `renames the item and persists it`() {
        val item = createShoppingItem(name = "Milk")
        repository.save(createShoppingList(items = listOf(item)))

        val list = useCase.rename(item.id, "Oat milk")

        val renamed = list.items.single()
        assertThat(renamed.name.value).isEqualTo("Oat milk")
        val storedList = repository.findAll().single()
        val stored = storedList.items.single()
        assertThat(stored.name.value).isEqualTo("Oat milk")
    }

    @Test
    fun `rejects a duplicate name`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs")
        repository.save(createShoppingList(items = listOf(milk, eggs)))

        assertThatThrownBy { useCase.rename(eggs.id, "milk") }
            .isInstanceOf(ShoppingItemAlreadyExistsException::class.java)
    }

    @Test
    fun `fails when the item is missing`() {
        repository.save(createShoppingList())

        assertThatThrownBy { useCase.rename(UUID.randomUUID(), "Milk") }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }
}
