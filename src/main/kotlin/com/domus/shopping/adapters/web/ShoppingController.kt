package com.domus.shopping.adapters.web

import com.domus.shopping.adapters.web.dto.ShoppingItemRequest
import com.domus.shopping.adapters.web.dto.ShoppingItemResponse
import com.domus.shopping.application.AddShoppingItemUseCase
import com.domus.shopping.application.DeleteShoppingItemUseCase
import com.domus.shopping.application.GetShoppingListUseCase
import com.domus.shopping.application.ShoppingSort
import com.domus.shopping.application.ordered
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingItemNotFoundException
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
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
) {
    @GetMapping
    fun getItems(
        @RequestParam(required = false) sort: String?,
    ): List<ShoppingItemResponse> {
        val ordering = ShoppingSort.from(sort)
        val list = getShoppingListUseCase.get() ?: return emptyList()
        return list.items
            .ordered(ordering)
            .map { ShoppingItemResponse.fromDomain(it, list.id) }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun addItem(
        @Valid @RequestBody request: ShoppingItemRequest,
    ): ShoppingItemResponse {
        val list = addShoppingItemUseCase.add(request.name)
        return ShoppingItemResponse.fromDomain(list.items.last(), list.id)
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

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleInvalidArgument(exception: IllegalArgumentException): ResponseEntity<String> =
        ResponseEntity(exception.message ?: "Invalid shopping item", HttpStatus.BAD_REQUEST)
}
