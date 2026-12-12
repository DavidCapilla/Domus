package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import org.springframework.stereotype.Service

@Service
class GetShoppingListUseCase(
    private val currentList: CurrentShoppingList,
) {
    fun get(): ShoppingList? = currentList.find()
}
