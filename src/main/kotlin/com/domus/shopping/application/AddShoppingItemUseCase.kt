package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class AddShoppingItemUseCase(
    private val repository: ShoppingListRepository,
    private val currentList: CurrentShoppingList,
) {
    companion object {
        private val log = LoggerFactory.getLogger(AddShoppingItemUseCase::class.java)
    }

    fun add(name: String): ShoppingList {
        val itemName = ShoppingItemName.of(name)
        val list = currentList.getOrCreate()
        val updated = list.addItem(itemName)
        repository.save(updated)
        val item = updated.items.last()
        log.info(
            "Shopping item added [listId={}, itemId={}, name={}]",
            updated.id,
            item.id,
            item.name.value,
        )
        return updated
    }
}
