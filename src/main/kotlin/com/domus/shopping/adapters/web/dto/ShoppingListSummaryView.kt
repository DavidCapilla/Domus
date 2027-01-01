package com.domus.shopping.adapters.web.dto

import com.domus.shopping.core.ShoppingList

data class ShoppingListSummaryView(
    val id: String,
    val name: String,
    val previewNames: List<String>,
    val remainingCount: Int,
) {
    companion object {
        private const val PREVIEW_LIMIT = 3

        fun fromDomain(list: ShoppingList): ShoppingListSummaryView {
            val pending = list.items.filterNot { it.purchased }
            return ShoppingListSummaryView(
                id = list.id.toString(),
                name = list.name.value,
                previewNames = pending.take(PREVIEW_LIMIT).map { it.name.value },
                remainingCount = (pending.size - PREVIEW_LIMIT).coerceAtLeast(0),
            )
        }
    }
}
