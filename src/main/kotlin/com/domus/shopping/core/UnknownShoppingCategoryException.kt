package com.domus.shopping.core

class UnknownShoppingCategoryException(
    val categoryId: String,
) : RuntimeException("Unknown shopping category '$categoryId'")
