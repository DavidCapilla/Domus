package com.domus.shopping.core

import java.util.UUID

interface ShoppingItemRepository {
    fun findAll(): List<ShoppingItem>

    fun findById(id: UUID): ShoppingItem?

    fun save(item: ShoppingItem): Boolean

    fun delete(id: UUID): Boolean
}
