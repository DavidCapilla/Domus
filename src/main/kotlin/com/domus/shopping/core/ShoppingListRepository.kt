package com.domus.shopping.core

import java.util.UUID

interface ShoppingListRepository {
    fun findAll(): List<ShoppingList>

    fun findById(id: UUID): ShoppingList?

    fun save(list: ShoppingList)

    fun delete(id: UUID): Boolean
}
