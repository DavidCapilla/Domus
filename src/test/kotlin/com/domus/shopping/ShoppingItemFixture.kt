package com.domus.shopping

import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListName
import java.util.UUID

fun createShoppingItem(
    id: UUID = UUID.randomUUID(),
    name: String,
    purchased: Boolean = false,
): ShoppingItem = ShoppingItem(id = id, name = ShoppingItemName.of(name), purchased = purchased)

fun createShoppingList(
    id: UUID = UUID.randomUUID(),
    name: String = "Shopping",
    items: List<ShoppingItem> = emptyList(),
): ShoppingList = ShoppingList(id = id, name = ShoppingListName.of(name), items = items)
