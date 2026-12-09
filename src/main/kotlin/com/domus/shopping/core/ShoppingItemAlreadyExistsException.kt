package com.domus.shopping.core

class ShoppingItemAlreadyExistsException(
    val name: String,
) : RuntimeException("Shopping item '$name' already exists")
