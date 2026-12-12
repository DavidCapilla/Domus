package com.domus.shopping.adapters.web.dto

import com.domus.shopping.core.ShoppingItem
import jakarta.validation.constraints.NotBlank
import java.util.UUID

data class ShoppingItemRequest(
    @field:NotBlank
    val name: String,
)

data class ShoppingItemResponse(
    val id: String,
    val name: String,
    val listId: String,
    val purchased: Boolean,
) {
    companion object {
        fun fromDomain(
            item: ShoppingItem,
            listId: UUID,
        ) = ShoppingItemResponse(
            id = item.id.toString(),
            name = item.name.value,
            listId = listId.toString(),
            purchased = item.purchased,
        )
    }
}
