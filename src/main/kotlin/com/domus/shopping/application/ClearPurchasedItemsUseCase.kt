package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ClearPurchasedItemsUseCase(
    private val repository: ShoppingListRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(ClearPurchasedItemsUseCase::class.java)
    }

    fun clear(listId: UUID): ShoppingList {
        val list = repository.findById(listId) ?: throw ShoppingListNotFoundException(listId)
        val updated = list.clearPurchased()
        repository.save(updated)
        log.info("Purchased shopping items cleared [listId={}]", updated.id)
        return updated
    }
}
