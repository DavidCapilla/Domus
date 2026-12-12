package com.domus.shopping.adapters.web

import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.application.AddShoppingItemUseCase
import com.domus.shopping.application.ClearPurchasedItemsUseCase
import com.domus.shopping.application.CurrentShoppingList
import com.domus.shopping.application.DeleteShoppingItemUseCase
import com.domus.shopping.application.GetShoppingListUseCase
import com.domus.shopping.application.RenameShoppingItemUseCase
import com.domus.shopping.application.SetShoppingItemPurchasedUseCase
import com.domus.shopping.core.ShoppingListRepository
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class ShoppingControllerTestConfig {
    @Bean
    fun shoppingListRepository(): ShoppingListRepository = FakeShoppingListRepository()

    @Bean
    fun currentShoppingList(repository: ShoppingListRepository): CurrentShoppingList = CurrentShoppingList(repository)

    @Bean
    fun getShoppingListUseCase(currentList: CurrentShoppingList): GetShoppingListUseCase = GetShoppingListUseCase(currentList)

    @Bean
    fun addShoppingItemUseCase(
        repository: ShoppingListRepository,
        currentList: CurrentShoppingList,
    ): AddShoppingItemUseCase = AddShoppingItemUseCase(repository, currentList)

    @Bean
    fun deleteShoppingItemUseCase(
        repository: ShoppingListRepository,
        currentList: CurrentShoppingList,
    ): DeleteShoppingItemUseCase = DeleteShoppingItemUseCase(repository, currentList)

    @Bean
    fun setShoppingItemPurchasedUseCase(
        repository: ShoppingListRepository,
        currentList: CurrentShoppingList,
    ): SetShoppingItemPurchasedUseCase = SetShoppingItemPurchasedUseCase(repository, currentList)

    @Bean
    fun clearPurchasedItemsUseCase(
        repository: ShoppingListRepository,
        currentList: CurrentShoppingList,
    ): ClearPurchasedItemsUseCase = ClearPurchasedItemsUseCase(repository, currentList)

    @Bean
    fun renameShoppingItemUseCase(
        repository: ShoppingListRepository,
        currentList: CurrentShoppingList,
    ): RenameShoppingItemUseCase = RenameShoppingItemUseCase(repository, currentList)
}
