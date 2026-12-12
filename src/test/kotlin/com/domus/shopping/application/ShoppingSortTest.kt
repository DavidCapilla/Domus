package com.domus.shopping.application

import com.domus.shopping.createShoppingItem
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class ShoppingSortTest {
    @Test
    fun `from maps query values`() {
        assertThat(ShoppingSort.from(null)).isEqualTo(ShoppingSort.RECENT)
        assertThat(ShoppingSort.from("name")).isEqualTo(ShoppingSort.NAME)
        assertThat(ShoppingSort.from("category")).isEqualTo(ShoppingSort.CATEGORY)
        assertThat(ShoppingSort.from("manual")).isEqualTo(ShoppingSort.MANUAL)
        assertThatThrownBy { ShoppingSort.from("bogus") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `recent orders newest first`() {
        val items = listOf(createShoppingItem(name = "First"), createShoppingItem(name = "Second"))

        assertThat(items.ordered(ShoppingSort.RECENT).map { it.name.value }).containsExactly("Second", "First")
    }

    @Test
    fun `name orders case-insensitively`() {
        val items = listOf(createShoppingItem(name = "banana"), createShoppingItem(name = "Apple"))

        assertThat(items.ordered(ShoppingSort.NAME).map { it.name.value }).containsExactly("Apple", "banana")
    }

    @Test
    fun `category orders by category then name with ungrouped last`() {
        val items =
            listOf(
                createShoppingItem(name = "Bread"),
                createShoppingItem(name = "Avocado", categoryId = "produce"),
                createShoppingItem(name = "Milk", categoryId = "dairy"),
                createShoppingItem(name = "Apple", categoryId = "produce"),
            )

        assertThat(items.ordered(ShoppingSort.CATEGORY).map { it.name.value })
            .containsExactly("Milk", "Apple", "Avocado", "Bread")
    }

    @Test
    fun `manual orders by position with unpositioned last`() {
        val items =
            listOf(
                createShoppingItem(name = "No position"),
                createShoppingItem(name = "Third", position = 2),
                createShoppingItem(name = "First", position = 0),
                createShoppingItem(name = "Second", position = 1),
            )

        assertThat(items.ordered(ShoppingSort.MANUAL).map { it.name.value })
            .containsExactly("First", "Second", "Third", "No position")
    }
}
