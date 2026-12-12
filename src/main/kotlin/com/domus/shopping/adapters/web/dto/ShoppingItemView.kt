package com.domus.shopping.adapters.web.dto

import com.domus.shopping.core.ShoppingItem

data class ShoppingItemView(
    val id: String,
    val name: String,
    val purchased: Boolean,
) {
    companion object {
        fun fromDomain(item: ShoppingItem) =
            ShoppingItemView(
                id = item.id.toString(),
                name = item.name.value,
                purchased = item.purchased,
            )
    }
}
