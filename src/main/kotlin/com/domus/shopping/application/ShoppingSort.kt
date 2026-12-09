package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItem

enum class ShoppingSort {
    RECENT,
    NAME,
    ;

    companion object {
        fun from(raw: String?): ShoppingSort =
            when (raw?.trim()?.lowercase()) {
                null, "", "recent" -> RECENT
                "name" -> NAME
                else -> throw IllegalArgumentException("Unknown sort: $raw")
            }
    }
}

fun List<ShoppingItem>.ordered(sort: ShoppingSort): List<ShoppingItem> =
    when (sort) {
        ShoppingSort.RECENT -> reversed()
        ShoppingSort.NAME -> sortedWith(ShoppingItem.byName)
    }
