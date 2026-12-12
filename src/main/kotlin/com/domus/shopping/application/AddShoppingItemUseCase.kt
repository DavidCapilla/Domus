package com.domus.shopping.application

import com.domus.shopping.core.ShoppingCategories
import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AddShoppingItemUseCase(
    private val repository: ShoppingListRepository,
    private val shoppingCategories: ShoppingCategories,
) {
    companion object {
        private val log = LoggerFactory.getLogger(AddShoppingItemUseCase::class.java)
    }

    fun add(
        listId: UUID,
        name: String,
        categoryId: String? = null,
    ): ShoppingList {
        val itemName = ShoppingItemName.of(name)
        val resolvedCategoryId = shoppingCategories.requireKnownCategoryId(categoryId)
        val list = repository.findById(listId) ?: throw ShoppingListNotFoundException(listId)
        val updated = list.addItem(itemName, resolvedCategoryId)
        repository.save(updated)
        val item = updated.items.last()
        log.info(
            "Shopping item added [listId={}, itemId={}, name={}, categoryId={}]",
            updated.id,
            item.id,
            item.name.value,
            item.categoryId,
        )
        return updated
    }
}
