package com.domus.shopping.core

class ShoppingListAlreadyExistsException(
    val name: String,
) : RuntimeException("Shopping list '$name' already exists")
