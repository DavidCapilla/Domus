package com.domus.shopping.adapters.web

import com.domus.chores.adapters.web.SessionTestConfig
import com.domus.shopping.FakeShoppingCategories
import com.domus.shopping.FakeShoppingListRepository
import com.domus.shopping.application.AddShoppingItemUseCase
import com.domus.shopping.application.ClearPurchasedItemsUseCase
import com.domus.shopping.application.CreateShoppingListUseCase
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
import org.springframework.context.annotation.Import

@TestConfiguration
@Import(SessionTestConfig::class)
class ShoppingControllerTestConfig {
    @Bean
    fun shoppingListRepository(): ShoppingListRepository = FakeShoppingListRepository()

    @Bean
    fun shoppingCategories(): ShoppingCategories = FakeShoppingCategories

    @Bean
    fun shoppingCategoriesView(): ShoppingCategoriesView = FakeShoppingCategoriesView()

    @Bean
    fun getShoppingListUseCase(repository: ShoppingListRepository): GetShoppingListUseCase = GetShoppingListUseCase(repository)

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
        shoppingCategories: ShoppingCategories,
    ): AddShoppingItemUseCase = AddShoppingItemUseCase(repository, shoppingCategories)

    @Bean
    fun deleteShoppingItemUseCase(repository: ShoppingListRepository): DeleteShoppingItemUseCase = DeleteShoppingItemUseCase(repository)

    @Bean
    fun setShoppingItemPurchasedUseCase(repository: ShoppingListRepository): SetShoppingItemPurchasedUseCase =
        SetShoppingItemPurchasedUseCase(repository)

    @Bean
    fun setShoppingItemCategoryUseCase(
        repository: ShoppingListRepository,
        shoppingCategories: ShoppingCategories,
    ): SetShoppingItemCategoryUseCase = SetShoppingItemCategoryUseCase(repository, shoppingCategories)

    @Bean
    fun clearPurchasedItemsUseCase(repository: ShoppingListRepository): ClearPurchasedItemsUseCase = ClearPurchasedItemsUseCase(repository)

    @Bean
    fun renameShoppingItemUseCase(repository: ShoppingListRepository): RenameShoppingItemUseCase = RenameShoppingItemUseCase(repository)

    @Bean
    fun reorderShoppingItemsUseCase(repository: ShoppingListRepository): ReorderShoppingItemsUseCase =
        ReorderShoppingItemsUseCase(repository)
}
