package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ClearPurchasedItemsUseCase(
    private val repository: ShoppingListRepository,
    private val currentList: CurrentShoppingList,
) {
    companion object {
        private val log = LoggerFactory.getLogger(ClearPurchasedItemsUseCase::class.java)
    }

    fun clear(): ShoppingList? {
        val list = currentList.find() ?: return null
        val updated = list.clearPurchased()
        repository.save(updated)
        log.info("Purchased shopping items cleared [listId={}]", updated.id)
        return updated
    }
}
