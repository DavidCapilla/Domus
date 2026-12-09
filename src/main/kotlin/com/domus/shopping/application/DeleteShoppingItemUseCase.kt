package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class DeleteShoppingItemUseCase(
    private val repository: ShoppingListRepository,
    private val currentList: CurrentShoppingList,
) {
    companion object {
        private val log = LoggerFactory.getLogger(DeleteShoppingItemUseCase::class.java)
    }

    fun delete(itemId: UUID) {
        val list = currentList.find() ?: throw ShoppingItemNotFoundException(itemId)
        val updated = list.removeItem(itemId)
        repository.save(updated)
        log.info("Shopping item deleted [listId={}, itemId={}]", updated.id, itemId)
    }
}
