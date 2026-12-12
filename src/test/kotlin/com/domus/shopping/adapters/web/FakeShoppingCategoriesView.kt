package com.domus.shopping.adapters.web

class FakeShoppingCategoriesView : ShoppingCategoriesView {
    private val categories =
        listOf(
            ShoppingCategoryView(id = "produce", displayName = "Produce", emoji = "🥬"),
            ShoppingCategoryView(id = "dairy", displayName = "Dairy", emoji = "🥛"),
        )

    override fun all(): List<ShoppingCategoryView> = categories

    override fun byId(id: String): ShoppingCategoryView? = categories.find { it.id == id }
}
