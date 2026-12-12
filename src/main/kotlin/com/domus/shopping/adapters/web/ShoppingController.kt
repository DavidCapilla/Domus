package com.domus.shopping.adapters.web

import com.domus.shopping.adapters.web.dto.ReorderShoppingItemsRequest
import com.domus.shopping.adapters.web.dto.ShoppingCategoryRequest
import com.domus.shopping.adapters.web.dto.ShoppingItemRequest
import com.domus.shopping.adapters.web.dto.ShoppingItemResponse
import com.domus.shopping.application.AddShoppingItemUseCase
import com.domus.shopping.application.ClearPurchasedItemsUseCase
import com.domus.shopping.application.DeleteShoppingItemUseCase
import com.domus.shopping.application.GetShoppingListUseCase
import com.domus.shopping.application.RenameShoppingItemUseCase
import com.domus.shopping.application.ReorderShoppingItemsUseCase
import com.domus.shopping.application.SetShoppingItemCategoryUseCase
import com.domus.shopping.application.SetShoppingItemPurchasedUseCase
import com.domus.shopping.application.ShoppingSort
import com.domus.shopping.application.ordered
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.UnknownShoppingCategoryException
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/shopping")
class ShoppingController(
    private val getShoppingListUseCase: GetShoppingListUseCase,
    private val addShoppingItemUseCase: AddShoppingItemUseCase,
    private val deleteShoppingItemUseCase: DeleteShoppingItemUseCase,
    private val setShoppingItemPurchasedUseCase: SetShoppingItemPurchasedUseCase,
    private val clearPurchasedItemsUseCase: ClearPurchasedItemsUseCase,
    private val renameShoppingItemUseCase: RenameShoppingItemUseCase,
    private val setShoppingItemCategoryUseCase: SetShoppingItemCategoryUseCase,
    private val reorderShoppingItemsUseCase: ReorderShoppingItemsUseCase,
    private val shoppingCategories: ShoppingCategoriesView,
) {
    @GetMapping
    fun getItems(
        @RequestParam(required = false) sort: String?,
    ): List<ShoppingItemResponse> {
        val ordering = ShoppingSort.from(sort)
        val list = getShoppingListUseCase.get() ?: return emptyList()
        return list.items
            .ordered(ordering)
            .map { ShoppingItemResponse.fromDomain(it, list.id, shoppingCategories) }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun addItem(
        @Valid @RequestBody request: ShoppingItemRequest,
    ): ShoppingItemResponse {
        val list = addShoppingItemUseCase.add(request.name, request.categoryId)
        return ShoppingItemResponse.fromDomain(list.items.last(), list.id, shoppingCategories)
    }

    @PostMapping("/{id}/purchase")
    fun purchaseItem(
        @PathVariable id: UUID,
    ): ShoppingItemResponse {
        val list = setShoppingItemPurchasedUseCase.setPurchased(id, purchased = true)
        return ShoppingItemResponse.fromDomain(list.items.first { it.id == id }, list.id, shoppingCategories)
    }

    @PostMapping("/{id}/unpurchase")
    fun unpurchaseItem(
        @PathVariable id: UUID,
    ): ShoppingItemResponse {
        val list = setShoppingItemPurchasedUseCase.setPurchased(id, purchased = false)
        return ShoppingItemResponse.fromDomain(list.items.first { it.id == id }, list.id, shoppingCategories)
    }

    @PutMapping("/{id}")
    fun renameItem(
        @PathVariable id: UUID,
        @Valid @RequestBody request: ShoppingItemRequest,
    ): ShoppingItemResponse {
        val list = renameShoppingItemUseCase.rename(id, request.name)
        return ShoppingItemResponse.fromDomain(list.items.first { it.id == id }, list.id, shoppingCategories)
    }

    @PutMapping("/{id}/category")
    fun setCategory(
        @PathVariable id: UUID,
        @RequestBody request: ShoppingCategoryRequest,
    ): ShoppingItemResponse {
        val list = setShoppingItemCategoryUseCase.setCategory(id, request.categoryId)
        return ShoppingItemResponse.fromDomain(list.items.first { it.id == id }, list.id, shoppingCategories)
    }

    @PutMapping("/order")
    fun reorder(
        @RequestBody request: ReorderShoppingItemsRequest,
    ): List<ShoppingItemResponse> {
        val list = reorderShoppingItemsUseCase.reorder(request.itemIds)
        return list.items
            .ordered(ShoppingSort.MANUAL)
            .map { ShoppingItemResponse.fromDomain(it, list.id, shoppingCategories) }
    }

    @DeleteMapping("/purchased")
    fun clearPurchased() {
        clearPurchasedItemsUseCase.clear()
    }

    @DeleteMapping("/{id}")
    fun deleteItem(
        @PathVariable id: UUID,
    ) {
        deleteShoppingItemUseCase.delete(id)
    }

    @ExceptionHandler(ShoppingItemAlreadyExistsException::class)
    fun handleAlreadyExists(): ResponseEntity<String> = ResponseEntity("Shopping item already exists", HttpStatus.CONFLICT)

    @ExceptionHandler(ShoppingItemNotFoundException::class)
    fun handleNotFound(): ResponseEntity<String> = ResponseEntity("Shopping item not found", HttpStatus.NOT_FOUND)

    @ExceptionHandler(UnknownShoppingCategoryException::class)
    fun handleUnknownCategory(exception: UnknownShoppingCategoryException): ResponseEntity<String> =
        ResponseEntity("Unknown category: ${exception.categoryId}", HttpStatus.BAD_REQUEST)

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleInvalidArgument(exception: IllegalArgumentException): ResponseEntity<String> =
        ResponseEntity(exception.message ?: "Invalid shopping item", HttpStatus.BAD_REQUEST)
}
