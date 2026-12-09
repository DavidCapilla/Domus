package com.domus.shopping.core

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class ShoppingItemTest {
    @Test
    fun `trims the name`() {
        assertThat(ShoppingItemName.of("  Milk  ").value).isEqualTo("Milk")
    }

    @Test
    fun `rejects a blank name`() {
        assertThatThrownBy { ShoppingItemName.of("   ") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `rejects names longer than 100 characters`() {
        assertThatThrownBy { ShoppingItemName.of("a".repeat(101)) }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `rejects commas`() {
        assertThatThrownBy { ShoppingItemName.of("Milk, eggs") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `rejects line breaks`() {
        assertThatThrownBy { ShoppingItemName.of("Milk\neggs") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `equals is case-insensitive`() {
        assertThat(ShoppingItemName.of("Milk")).isEqualTo(ShoppingItemName.of("milk"))
        assertThat(ShoppingItemName.of("Milk").hashCode()).isEqualTo(ShoppingItemName.of("milk").hashCode())
    }
}
