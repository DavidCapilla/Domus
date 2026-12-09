package com.domus.shopping.adapters.web

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListRepository
import java.util.UUID

class FakeShoppingListRepository : ShoppingListRepository {
    private val lists = mutableListOf<ShoppingList>()

    fun clear() {
        lists.clear()
    }

    val allLists: List<ShoppingList> get() = lists.toList()

    override fun findAll(): List<ShoppingList> = lists.toList()

    override fun findById(id: UUID): ShoppingList? = lists.find { it.id == id }

    override fun save(list: ShoppingList) {
        lists.removeAll { it.id == list.id }
        lists.add(list)
    }
}
