package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class RenameShoppingItemUseCase(
    private val repository: ShoppingListRepository,
    private val currentList: CurrentShoppingList,
) {
    companion object {
        private val log = LoggerFactory.getLogger(RenameShoppingItemUseCase::class.java)
    }

    fun rename(
        itemId: UUID,
        name: String,
    ): ShoppingList {
        val list = currentList.find() ?: throw ShoppingItemNotFoundException(itemId)
        val updated = list.renameItem(itemId, ShoppingItemName.of(name))
        repository.save(updated)
        log.info("Shopping item renamed [listId={}, itemId={}, name={}]", updated.id, itemId, name)
        return updated
    }
}
