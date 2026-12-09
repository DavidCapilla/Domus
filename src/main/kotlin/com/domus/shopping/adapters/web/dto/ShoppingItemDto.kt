package com.domus.shopping.adapters.web.dto

import com.domus.shopping.core.ShoppingItem
import jakarta.validation.constraints.NotBlank

data class ShoppingItemRequest(
    @field:NotBlank
    val name: String,
)

data class ShoppingItemResponse(
    val id: String,
    val name: String,
) {
    companion object {
        fun fromDomain(item: ShoppingItem) =
            ShoppingItemResponse(
                id = item.id.toString(),
                name = item.name.value,
            )
    }
}
