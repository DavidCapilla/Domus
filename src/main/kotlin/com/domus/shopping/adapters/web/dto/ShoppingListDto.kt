package com.domus.shopping.adapters.web.dto

import com.domus.shopping.core.ShoppingList
import jakarta.validation.constraints.NotBlank

data class ShoppingListRequest(
    @field:NotBlank
    val name: String,
)

data class ShoppingListResponse(
    val id: String,
    val name: String,
) {
    companion object {
        fun fromDomain(list: ShoppingList) =
            ShoppingListResponse(
                id = list.id.toString(),
                name = list.name.value,
            )
    }
}
