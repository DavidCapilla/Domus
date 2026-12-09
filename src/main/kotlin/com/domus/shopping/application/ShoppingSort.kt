package com.domus.shopping.application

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
