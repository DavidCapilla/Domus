package com.domus.shopping.application

import com.domus.shopping.core.ShoppingCategories
import com.domus.shopping.core.UnknownShoppingCategoryException

fun ShoppingCategories.requireKnownCategoryId(categoryId: String?): String? {
    val id = categoryId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (byId(id) == null) throw UnknownShoppingCategoryException(id)
    return id
}
