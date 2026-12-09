package com.domus.shopping.application

import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.ShoppingItemRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class DeleteShoppingItemUseCase(
    private val repository: ShoppingItemRepository,
) {
    companion object {
        private val log = LoggerFactory.getLogger(DeleteShoppingItemUseCase::class.java)
    }

    fun delete(id: UUID) {
        if (!repository.delete(id)) {
            log.warn("Shopping item not found for deletion [id={}]", id)
            throw ShoppingItemNotFoundException(id)
        }
        log.info("Shopping item deleted [id={}]", id)
    }
}
