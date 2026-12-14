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

class ReorderShoppingItemsUseCaseTest {
    private val repository = FakeShoppingListRepository()
    private val useCase = ReorderShoppingItemsUseCase(repository)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `reorders and persists positions`() {
        val a = createShoppingItem(name = "A")
        val b = createShoppingItem(name = "B")
        val list = createShoppingList(items = listOf(a, b))
        repository.save(list)

        val updated = useCase.reorder(list.id, listOf(b.id, a.id))

        val byName = updated.items.associateBy { it.name.value }
        assertThat(byName["A"]!!.position).isEqualTo(1)
        assertThat(byName["B"]!!.position).isEqualTo(0)

        val storedList = repository.findAll().single()
        val stored = storedList.items.associateBy { it.name.value }
        assertThat(stored["B"]!!.position).isEqualTo(0)
    }

    @Test
    fun `fails when the list is missing`() {
        assertThatThrownBy { useCase.reorder(UUID.randomUUID(), listOf(UUID.randomUUID())) }
            .isInstanceOf(ShoppingListNotFoundException::class.java)
    }

    @Test
    fun `fails for an unknown item`() {
        val a = createShoppingItem(name = "A")
        val list = createShoppingList(items = listOf(a))
        repository.save(list)

        assertThatThrownBy { useCase.reorder(list.id, listOf(a.id, UUID.randomUUID())) }
            .isInstanceOf(ShoppingItemNotFoundException::class.java)
    }
}
