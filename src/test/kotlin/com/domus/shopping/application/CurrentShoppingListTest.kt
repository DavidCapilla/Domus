package com.domus.shopping.application

import com.domus.shopping.adapters.web.FakeShoppingListRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CurrentShoppingListTest {
    private val repository = FakeShoppingListRepository()
    private val currentList = CurrentShoppingList(repository)

    @BeforeEach
    fun setUp() {
        repository.clear()
    }

    @Test
    fun `find returns null when there is no list`() {
        assertThat(currentList.find()).isNull()
    }

    @Test
    fun `getOrCreate creates a default list`() {
        val list = currentList.getOrCreate()

        assertThat(list.name.value).isEqualTo("Shopping")
        assertThat(repository.findAll()).containsExactly(list)
    }

    @Test
    fun `getOrCreate reuses the existing list`() {
        val first = currentList.getOrCreate()
        val second = currentList.getOrCreate()

        assertThat(second.id).isEqualTo(first.id)
        assertThat(repository.findAll()).hasSize(1)
    }
}
