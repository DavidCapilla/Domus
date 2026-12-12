package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ReorderShoppingItemsUseCase(
    private val repository: ShoppingListRepository,
    private val currentList: CurrentShoppingList,
) {
    companion object {
        private val log = LoggerFactory.getLogger(ReorderShoppingItemsUseCase::class.java)
    }

    fun reorder(itemIds: List<UUID>): ShoppingList {
        val list = currentList.find()
        if (list == null) {
            throw ShoppingItemNotFoundException(itemIds.firstOrNull() ?: UUID.randomUUID())
        }
        val updated = list.reorderPending(itemIds)
        repository.save(updated)
        log.info("Shopping items reordered [listId={}, count={}]", updated.id, itemIds.size)
        return updated
    }
}
