package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListAlreadyExistsException
import com.domus.shopping.core.ShoppingListName
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class CreateShoppingListUseCase(
    private val repository: ShoppingListRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(CreateShoppingListUseCase::class.java)
    }

    fun create(name: String): ShoppingList {
        val listName = ShoppingListName.of(name)
        if (repository.findAll().any { it.name == listName }) {
            throw ShoppingListAlreadyExistsException(listName.value)
        }
        val list = ShoppingList.create(listName)
        repository.save(list)
        log.info("Shopping list created [id={}, name={}]", list.id, list.name.value)
        return list
    }
}
