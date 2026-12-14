package com.domus.shopping.core

import java.util.UUID

class ShoppingListNotFoundException(
    val id: UUID,
) : RuntimeException("Shopping list '$id' not found")
