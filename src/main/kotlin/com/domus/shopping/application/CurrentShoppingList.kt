package com.domus.shopping.application

import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListName
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class CurrentShoppingList(
    private val repository: ShoppingListRepository,
) {
    companion object {
        const val DEFAULT_LIST_NAME = "Shopping"
        private val log = LoggerFactory.getLogger(CurrentShoppingList::class.java)
    }

    fun find(): ShoppingList? = repository.findAll().firstOrNull()

    @Synchronized
    fun getOrCreate(): ShoppingList {
        find()?.let { return it }
        val list = ShoppingList.create(ShoppingListName.of(DEFAULT_LIST_NAME))
        repository.save(list)
        log.info("Default shopping list created [id={}, name={}]", list.id, list.name.value)
        return list
    }
}
