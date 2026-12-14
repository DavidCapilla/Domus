package com.domus.shopping.application

import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.ShoppingListRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class DeleteShoppingListUseCase(
    private val repository: ShoppingListRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(DeleteShoppingListUseCase::class.java)
    }

    fun delete(listId: UUID) {
        if (!repository.delete(listId)) {
            throw ShoppingListNotFoundException(listId)
        }
        log.info("Shopping list deleted [id={}]", listId)
    }
}
