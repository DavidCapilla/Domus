package com.domus.shopping.adapters.web

import com.domus.shopping.adapters.config.ShoppingProperties
import org.springframework.stereotype.Component

data class ShoppingCategoryView(
    val id: String,
    val displayName: String,
    val emoji: String?,
)

interface ShoppingCategoriesView {
    fun all(): List<ShoppingCategoryView>

    fun byId(id: String): ShoppingCategoryView?
}

@Component
class ConfiguredShoppingCategoriesView(
    properties: ShoppingProperties,
) : ShoppingCategoriesView {
    private val categories: List<ShoppingCategoryView> =
        properties.categories.map {
            ShoppingCategoryView(id = it.id, displayName = it.displayName, emoji = it.emoji)
        }

    init {
        require(categories.map { it.id }.distinct().size == categories.size) {
            "Shopping category ids must be unique"
        }
    }

    override fun all(): List<ShoppingCategoryView> = categories

    override fun byId(id: String): ShoppingCategoryView? = categories.find { it.id == id }
}
