package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListAlreadyExistsException
import com.domus.shopping.core.ShoppingListName
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class RenameShoppingListUseCase(
    private val repository: ShoppingListRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(RenameShoppingListUseCase::class.java)
    }

    fun rename(
        listId: UUID,
        name: String,
    ): ShoppingList {
        val listName = ShoppingListName.of(name)
        val list = repository.findById(listId) ?: throw ShoppingListNotFoundException(listId)
        if (list.name == listName) return list
        if (repository.findAll().any { it.id != listId && it.name == listName }) {
            throw ShoppingListAlreadyExistsException(listName.value)
        }
        val updated = list.rename(listName)
        repository.save(updated)
        log.info("Shopping list renamed [id={}, name={}]", updated.id, updated.name.value)
        return updated
    }
}
