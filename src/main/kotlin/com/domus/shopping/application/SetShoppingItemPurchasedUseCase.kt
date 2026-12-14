package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class SetShoppingItemPurchasedUseCase(
    private val repository: ShoppingListRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(SetShoppingItemPurchasedUseCase::class.java)
    }

    fun setPurchased(
        listId: UUID,
        itemId: UUID,
        purchased: Boolean,
    ): ShoppingList {
        val list = repository.findById(listId) ?: throw ShoppingListNotFoundException(listId)
        val updated = if (purchased) list.purchase(itemId) else list.unpurchase(itemId)
        repository.save(updated)
        log.info(
            "Shopping item purchased state changed [listId={}, itemId={}, purchased={}]",
            updated.id,
            itemId,
            purchased,
        )
        return updated
    }
}
