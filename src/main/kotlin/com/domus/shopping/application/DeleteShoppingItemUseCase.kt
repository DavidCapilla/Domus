package com.domus.shopping.application

import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class DeleteShoppingItemUseCase(
    private val repository: ShoppingListRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(DeleteShoppingItemUseCase::class.java)
    }

    fun delete(
        listId: UUID,
        itemId: UUID,
    ) {
        val list = repository.findById(listId) ?: throw ShoppingListNotFoundException(listId)
        val updated = list.removeItem(itemId)
        repository.save(updated)
        log.info("Shopping item deleted [listId={}, itemId={}]", updated.id, itemId)
    }
}
