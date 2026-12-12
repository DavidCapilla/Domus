package com.domus.shopping.core

import java.util.UUID

class ShoppingItemNotFoundException(
    val id: UUID,
) : RuntimeException("Shopping item '$id' not found")
