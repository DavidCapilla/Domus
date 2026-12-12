package com.domus.shopping

import com.domus.shopping.core.ShoppingCategories
import com.domus.shopping.core.ShoppingCategory

object FakeShoppingCategories : ShoppingCategories {
    val produce = ShoppingCategory(id = "produce", name = "Produce")
    val dairy = ShoppingCategory(id = "dairy", name = "Dairy")

    private val categories = listOf(produce, dairy)

    override fun all(): List<ShoppingCategory> = categories

    override fun byId(id: String): ShoppingCategory? = categories.find { it.id == id }
}
