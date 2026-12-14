package com.domus.shopping.application

import com.domus.shopping.core.ShoppingCategories
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class SetShoppingItemCategoryUseCase(
    private val repository: ShoppingListRepository,
    private val shoppingCategories: ShoppingCategories,
) {
    companion object {
        private val log = LoggerFactory.getLogger(SetShoppingItemCategoryUseCase::class.java)
    }

    fun setCategory(
        listId: UUID,
        itemId: UUID,
        categoryId: String?,
    ): ShoppingList {
        val resolvedCategoryId = shoppingCategories.requireKnownCategoryId(categoryId)
        val list = repository.findById(listId) ?: throw ShoppingListNotFoundException(listId)
        val updated = list.setCategory(itemId, resolvedCategoryId)
        repository.save(updated)
        log.info(
            "Shopping item category changed [listId={}, itemId={}, categoryId={}]",
            updated.id,
            itemId,
            resolvedCategoryId,
        )
        return updated
    }
}
