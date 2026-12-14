package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class GetShoppingListUseCase(
    private val currentList: CurrentShoppingList,
    private val repository: ShoppingListRepository,
) {
    fun get(): ShoppingList? = currentList.find()

    fun get(listId: UUID): ShoppingList? = repository.findById(listId)
}
