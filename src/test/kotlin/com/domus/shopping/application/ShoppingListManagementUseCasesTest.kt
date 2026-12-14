package com.domus.shopping.application

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.core.ShoppingListAlreadyExistsException
import com.domus.shopping.core.ShoppingListNotFoundException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class ShoppingListManagementUseCasesTest {
    private val repository = FakeShoppingListRepository()
    private val create = CreateShoppingListUseCase(repository)
    private val rename = RenameShoppingListUseCase(repository)
    private val delete = DeleteShoppingListUseCase(repository)
    private val list = ListShoppingListsUseCase(repository)
    private val get = GetShoppingListUseCase(CurrentShoppingList(repository), repository)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `creates a list and trims the name`() {
        val created = create.create(" Groceries ")

        assertThat(created.name.value).isEqualTo("Groceries")
        assertThat(repository.findAll()).containsExactly(created)
    }

    @Test
    fun `rejects a duplicate list name case-insensitively`() {
        create.create("Groceries")

        assertThatThrownBy { create.create("groceries") }
            .isInstanceOf(ShoppingListAlreadyExistsException::class.java)
    }

    @Test
    fun `rejects a blank list name`() {
        assertThatThrownBy { create.create("   ") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `renames a list`() {
        val created = create.create("Groceries")

        val renamed = rename.rename(created.id, "Hardware")

        assertThat(renamed.name.value).isEqualTo("Hardware")
    }

    @Test
    fun `rejects renaming to an existing name`() {
        val groceries = create.create("Groceries")
        create.create("Hardware")

        assertThatThrownBy { rename.rename(groceries.id, "hardware") }
            .isInstanceOf(ShoppingListAlreadyExistsException::class.java)
    }

    @Test
    fun `renaming a missing list fails`() {
        assertThatThrownBy { rename.rename(UUID.randomUUID(), "Groceries") }
            .isInstanceOf(ShoppingListNotFoundException::class.java)
    }

    @Test
    fun `deletes a list`() {
        val created = create.create("Groceries")

        delete.delete(created.id)

        assertThat(repository.findAll()).isEmpty()
    }

    @Test
    fun `deleting a missing list fails`() {
        assertThatThrownBy { delete.delete(UUID.randomUUID()) }
            .isInstanceOf(ShoppingListNotFoundException::class.java)
    }

    @Test
    fun `lists are sorted by name`() {
        create.create("Zoo")
        create.create("apple")

        assertThat(list.all().map { it.name.value }).containsExactly("apple", "Zoo")
    }

    @Test
    fun `gets a list by id`() {
        val created = create.create("Groceries")

        assertThat(get.get(created.id)).isEqualTo(created)
        assertThat(get.get(UUID.randomUUID())).isNull()
    }
}
