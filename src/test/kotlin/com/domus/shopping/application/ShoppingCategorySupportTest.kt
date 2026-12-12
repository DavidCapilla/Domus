package com.domus.shopping.application

import com.domus.shopping.FakeShoppingCategories
import com.domus.shopping.core.UnknownShoppingCategoryException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class ShoppingCategorySupportTest {
    @Test
    fun `blank becomes null`() {
        assertThat(FakeShoppingCategories.requireKnownCategoryId(null)).isNull()
        assertThat(FakeShoppingCategories.requireKnownCategoryId("  ")).isNull()
    }

    @Test
    fun `known ids pass through`() {
        assertThat(FakeShoppingCategories.requireKnownCategoryId("dairy")).isEqualTo("dairy")
    }

    @Test
    fun `unknown ids fail`() {
        assertThatThrownBy { FakeShoppingCategories.requireKnownCategoryId("nope") }
            .isInstanceOf(UnknownShoppingCategoryException::class.java)
    }
}
