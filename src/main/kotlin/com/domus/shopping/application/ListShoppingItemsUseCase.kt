package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.core.ShoppingItemRepository
import org.springframework.stereotype.Service

@Service
class ListShoppingItemsUseCase(
    private val repository: ShoppingItemRepository,
) {
    fun getItems(sort: ShoppingSort = ShoppingSort.RECENT): List<ShoppingItem> {
        val items = repository.findAll()
        return when (sort) {
            ShoppingSort.RECENT -> items.asReversed()
            ShoppingSort.NAME -> items.sortedWith(ShoppingItem.byName)
        }
    }
}
