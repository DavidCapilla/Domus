package com.domus.shopping.adapters.web.dto

import com.domus.shopping.adapters.web.ShoppingCategoriesView
import com.domus.shopping.core.ShoppingItem

data class ShoppingItemView(
    val id: String,
    val name: String,
    val purchased: Boolean,
    val categoryId: String?,
    val categoryLabel: String?,
    val categoryEmoji: String?,
    val categoryKnown: Boolean,
) {
    companion object {
        fun fromDomain(
            item: ShoppingItem,
            categories: ShoppingCategoriesView,
        ): ShoppingItemView {
            val category = item.categoryId?.let(categories::byId)
            return ShoppingItemView(
                id = item.id.toString(),
                name = item.name.value,
                purchased = item.purchased,
                categoryId = item.categoryId,
                categoryLabel = category?.displayName ?: item.categoryId,
                categoryEmoji = category?.emoji,
                categoryKnown = item.categoryId == null || category != null,
            )
        }
    }
}

data class ShoppingGroupView(
    val label: String?,
    val emoji: String?,
    val items: List<ShoppingItemView>,
)
