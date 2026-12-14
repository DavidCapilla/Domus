package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class RenameShoppingItemUseCase(
    private val repository: ShoppingListRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(RenameShoppingItemUseCase::class.java)
    }

    fun rename(
        listId: UUID,
        itemId: UUID,
        name: String,
    ): ShoppingList {
        val list = repository.findById(listId) ?: throw ShoppingListNotFoundException(listId)
        val updated = list.renameItem(itemId, ShoppingItemName.of(name))
        repository.save(updated)
        log.info("Shopping item renamed [listId={}, itemId={}, name={}]", updated.id, itemId, name)
        return updated
    }
}
