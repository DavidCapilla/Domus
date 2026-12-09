package com.domus.shopping.adapters.web

import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.core.ShoppingItemRepository
import com.domus.shopping.createShoppingItem
import java.util.UUID

class FakeShoppingItemRepository : ShoppingItemRepository {
    private val items = mutableListOf<ShoppingItem>()

    fun reset() {
        items.clear()
        items.add(createShoppingItem(name = "Placeholder item"))
    }

    val allItems: List<ShoppingItem> get() = items.toList()

    override fun findAll(): List<ShoppingItem> = items.toList()

    override fun findById(id: UUID): ShoppingItem? = items.find { it.id == id }

    override fun save(item: ShoppingItem): Boolean {
        if (items.any { it.id == item.id }) return false
        items.add(item)
        return true
    }

    override fun delete(id: UUID): Boolean = items.removeAll { it.id == id }
}
