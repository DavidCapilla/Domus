package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItem

enum class ShoppingSort {
    RECENT,
    NAME,
    CATEGORY,
    ;

    companion object {
        fun from(raw: String?): ShoppingSort =
            when (raw?.trim()?.lowercase()) {
                null, "", "recent" -> RECENT
                "name" -> NAME
                "category" -> CATEGORY
                else -> throw IllegalArgumentException("Unknown sort: $raw")
            }
    }
}

private val byCategoryThenName: Comparator<ShoppingItem> =
    compareBy(
        { it.categoryId == null },
        { it.categoryId ?: "" },
        { it.name.value.lowercase() },
    )

fun List<ShoppingItem>.ordered(sort: ShoppingSort): List<ShoppingItem> =
    when (sort) {
        ShoppingSort.RECENT -> reversed()
        ShoppingSort.NAME -> sortedWith(ShoppingItem.byName)
        ShoppingSort.CATEGORY -> sortedWith(byCategoryThenName)
    }
