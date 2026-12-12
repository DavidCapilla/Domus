package com.domus.shopping.adapters.web

import com.domus.shopping.FakeShoppingCategories
import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.application.AddShoppingItemUseCase
import com.domus.shopping.application.ClearPurchasedItemsUseCase
import com.domus.shopping.application.CreateShoppingListUseCase
import com.domus.shopping.application.CurrentShoppingList
import com.domus.shopping.application.DeleteShoppingItemUseCase
import com.domus.shopping.application.DeleteShoppingListUseCase
import com.domus.shopping.application.GetShoppingListUseCase
import com.domus.shopping.application.ListShoppingListsUseCase
import com.domus.shopping.application.RenameShoppingItemUseCase
import com.domus.shopping.application.RenameShoppingListUseCase
import com.domus.shopping.application.ReorderShoppingItemsUseCase
import com.domus.shopping.application.SetShoppingItemCategoryUseCase
import com.domus.shopping.application.SetShoppingItemPurchasedUseCase
import com.domus.shopping.core.ShoppingCategories
import com.domus.shopping.core.ShoppingListRepository
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean

@TestConfiguration
class ShoppingControllerTestConfig {
    @Bean
    fun shoppingListRepository(): ShoppingListRepository = FakeShoppingListRepository()

    @Bean
    fun shoppingCategories(): ShoppingCategories = FakeShoppingCategories

    @Bean
    fun shoppingCategoriesView(): ShoppingCategoriesView = FakeShoppingCategoriesView()

    @Bean
    fun currentShoppingList(repository: ShoppingListRepository): CurrentShoppingList = CurrentShoppingList(repository)

    @Bean
    fun getShoppingListUseCase(
        currentList: CurrentShoppingList,
        repository: ShoppingListRepository,
    ): GetShoppingListUseCase = GetShoppingListUseCase(currentList, repository)

    @Bean
    fun createShoppingListUseCase(repository: ShoppingListRepository): CreateShoppingListUseCase = CreateShoppingListUseCase(repository)

    @Bean
    fun renameShoppingListUseCase(repository: ShoppingListRepository): RenameShoppingListUseCase = RenameShoppingListUseCase(repository)

    @Bean
    fun deleteShoppingListUseCase(repository: ShoppingListRepository): DeleteShoppingListUseCase = DeleteShoppingListUseCase(repository)

    @Bean
    fun listShoppingListsUseCase(repository: ShoppingListRepository): ListShoppingListsUseCase = ListShoppingListsUseCase(repository)

    @Bean
    fun addShoppingItemUseCase(
        repository: ShoppingListRepository,
        currentList: CurrentShoppingList,
        shoppingCategories: ShoppingCategories,
    ): AddShoppingItemUseCase = AddShoppingItemUseCase(repository, currentList, shoppingCategories)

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
    fun setShoppingItemCategoryUseCase(
        repository: ShoppingListRepository,
        currentList: CurrentShoppingList,
        shoppingCategories: ShoppingCategories,
    ): SetShoppingItemCategoryUseCase = SetShoppingItemCategoryUseCase(repository, currentList, shoppingCategories)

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

    @Bean
    fun reorderShoppingItemsUseCase(
        repository: ShoppingListRepository,
        currentList: CurrentShoppingList,
    ): ReorderShoppingItemsUseCase = ReorderShoppingItemsUseCase(repository, currentList)
}
