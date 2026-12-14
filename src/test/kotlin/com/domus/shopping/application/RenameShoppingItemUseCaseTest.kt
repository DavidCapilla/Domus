package com.domus.shopping.application

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class RenameShoppingItemUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = RenameShoppingItemUseCase(repository)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `renames the item and persists it`() {
        val item = createShoppingItem(name = "Milk")
        val list = createShoppingList(items = listOf(item))
        repository.save(list)

        val updated = useCase.rename(list.id, item.id, "Oat milk")

        val renamed = updated.items.single()
        assertThat(renamed.name.value).isEqualTo("Oat milk")
        val storedList = repository.findAll().single()
        val stored = storedList.items.single()
        assertThat(stored.name.value).isEqualTo("Oat milk")
    }

    @Test
    fun `rejects a duplicate name`() {
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs")
        val list = createShoppingList(items = listOf(milk, eggs))
        repository.save(list)

        assertThatThrownBy { useCase.rename(list.id, eggs.id, "milk") }
            .isInstanceOf(ShoppingItemAlreadyExistsException::class.java)
    }

    @Test
    fun `fails when the item is missing`() {
        val list = createShoppingList()
        repository.save(list)

        assertThatThrownBy { useCase.rename(list.id, UUID.randomUUID(), "Milk") }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }

    @Test
    fun `fails when the list is missing`() {
        assertThatThrownBy { useCase.rename(UUID.randomUUID(), UUID.randomUUID(), "Milk") }
            .isInstanceOf(ShoppingListNotFoundException::class.java)
    }
}
