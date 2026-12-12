package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItem

enum class ShoppingSort {
    RECENT,
    NAME,
    CATEGORY,
    MANUAL,
    ;

    companion object {
        fun from(raw: String?): ShoppingSort =
            when (raw?.trim()?.lowercase()) {
                null, "", "recent" -> RECENT
                "name" -> NAME
                "category" -> CATEGORY
                "manual" -> MANUAL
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

private val byPositionThenName: Comparator<ShoppingItem> =
    compareBy(
        { it.position == null },
        { it.position ?: Int.MAX_VALUE },
        { it.name.value.lowercase() },
    )

fun List<ShoppingItem>.ordered(sort: ShoppingSort): List<ShoppingItem> =
    when (sort) {
        ShoppingSort.RECENT -> reversed()
        ShoppingSort.NAME -> sortedWith(ShoppingItem.byName)
        ShoppingSort.CATEGORY -> sortedWith(byCategoryThenName)
        ShoppingSort.MANUAL -> sortedWith(byPositionThenName)
    }
