package com.domus.shopping.adapters.config

import com.domus.shopping.adapters.web.ConfiguredShoppingCategoriesView
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class ShoppingCategoriesConfigTest {
    private val properties =
        ShoppingProperties(
            categories =
                listOf(
                    ShoppingCategoryProperties(id = "produce", displayName = "Produce", emoji = "🥬"),
                    ShoppingCategoryProperties(id = "dairy", displayName = "Dairy", emoji = "🥛"),
                ),
        )

    @Test
    fun `loads categories in order`() {
        val categories = ConfiguredShoppingCategories(properties)

        assertThat(categories.all().map { it.id }).containsExactly("produce", "dairy")
        assertThat(categories.byId("dairy")?.name).isEqualTo("Dairy")
    }

    @Test
    fun `exposes display metadata`() {
        val view = ConfiguredShoppingCategoriesView(properties)

        assertThat(view.byId("produce")?.emoji).isEqualTo("🥬")
    }

    @Test
    fun `rejects duplicate ids`() {
        val duplicate =
            ShoppingProperties(
                categories =
                    listOf(
                        ShoppingCategoryProperties(id = "dairy", displayName = "Dairy", emoji = null),
                        ShoppingCategoryProperties(id = "dairy", displayName = "Dairy again", emoji = null),
                    ),
            )

        assertThatThrownBy { ConfiguredShoppingCategories(duplicate) }
            .isInstanceOf(IllegalArgumentException::class.java)
    }
}
