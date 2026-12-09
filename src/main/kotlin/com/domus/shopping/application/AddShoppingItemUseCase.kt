package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.core.ShoppingItemRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AddShoppingItemUseCase(
    private val repository: ShoppingItemRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(AddShoppingItemUseCase::class.java)
    }

    fun add(name: String): ShoppingItem {
        val itemName = ShoppingItemName.of(name)
        val existing = repository.findAll().find { it.name == itemName }
        if (existing != null) {
            log.warn("Shopping item not added: name already exists [name={}]", itemName.value)
            throw ShoppingItemAlreadyExistsException(itemName.value)
        }
        val item = ShoppingItem(id = UUID.randomUUID(), name = itemName)
        repository.save(item)
        log.info("Shopping item added [id={}, name={}]", item.id, item.name.value)
        return item
    }
}
