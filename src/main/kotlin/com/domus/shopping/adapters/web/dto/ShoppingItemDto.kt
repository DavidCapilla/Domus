package com.domus.shopping.adapters.web.dto

import com.domus.shopping.adapters.web.ShoppingCategoriesView
import com.domus.shopping.core.ShoppingItem
import jakarta.validation.constraints.NotBlank
import java.util.UUID

data class ShoppingItemRequest(
    @field:NotBlank
    val name: String,
    val categoryId: String? = null,
)

data class ShoppingCategoryRequest(
    val categoryId: String? = null,
)

data class ReorderShoppingItemsRequest(
    val itemIds: List<UUID> = emptyList(),
)

data class ShoppingCategoryResponse(
    val id: String,
    val name: String,
    val emoji: String?,
)

data class ShoppingItemResponse(
    val id: String,
    val name: String,
    val listId: String,
    val purchased: Boolean,
    val category: ShoppingCategoryResponse?,
    val position: Int?,
) {
    companion object {
        fun fromDomain(
            item: ShoppingItem,
            listId: UUID,
            categories: ShoppingCategoriesView,
        ): ShoppingItemResponse {
            val category = categoryOf(item.categoryId, categories)
            return ShoppingItemResponse(
                id = item.id.toString(),
                name = item.name.value,
                listId = listId.toString(),
                purchased = item.purchased,
                category = category,
                position = item.position,
            )
        }

        private fun categoryOf(
            categoryId: String?,
            categories: ShoppingCategoriesView,
        ): ShoppingCategoryResponse? {
            if (categoryId == null) return null
            val view = categories.byId(categoryId)
            if (view == null) return ShoppingCategoryResponse(categoryId, categoryId, null)
            return ShoppingCategoryResponse(view.id, view.displayName, view.emoji)
        }
    }
}
