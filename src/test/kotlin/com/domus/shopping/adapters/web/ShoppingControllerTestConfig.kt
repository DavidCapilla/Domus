package com.domus.shopping.adapters.web

import com.domus.shopping.application.AddShoppingItemUseCase
import com.domus.shopping.application.DeleteShoppingItemUseCase
import com.domus.shopping.application.ListShoppingItemsUseCase
import com.domus.shopping.core.ShoppingItemRepository
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class ShoppingControllerTestConfig {
    @Bean
    fun shoppingItemRepository(): ShoppingItemRepository = FakeShoppingItemRepository()

    @Bean
    fun listShoppingItemsUseCase(repository: ShoppingItemRepository): ListShoppingItemsUseCase = ListShoppingItemsUseCase(repository)

    @Bean
    fun addShoppingItemUseCase(repository: ShoppingItemRepository): AddShoppingItemUseCase = AddShoppingItemUseCase(repository)

    @Bean
    fun deleteShoppingItemUseCase(repository: ShoppingItemRepository): DeleteShoppingItemUseCase = DeleteShoppingItemUseCase(repository)
}
