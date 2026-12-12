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
}
