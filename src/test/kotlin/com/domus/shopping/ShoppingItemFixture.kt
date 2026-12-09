package com.domus.shopping

import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.core.ShoppingItemName
import java.util.UUID

fun createShoppingItem(
    id: UUID = UUID.randomUUID(),
    name: String,
): ShoppingItem = ShoppingItem(id = id, name = ShoppingItemName.of(name))
