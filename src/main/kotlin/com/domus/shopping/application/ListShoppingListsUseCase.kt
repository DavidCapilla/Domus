package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListRepository
import org.springframework.stereotype.Service

@Service
class ListShoppingListsUseCase(
    private val repository: ShoppingListRepository,
) {
    fun all(): List<ShoppingList> = repository.findAll().sortedWith(compareBy { it.name.value.lowercase() })
}
