package com.domus.shopping.adapters.web

import com.domus.shopping.adapters.web.dto.ShoppingItemRequest
import com.domus.shopping.adapters.web.dto.ShoppingItemResponse
import com.domus.shopping.application.AddShoppingItemUseCase
import com.domus.shopping.application.DeleteShoppingItemUseCase
import com.domus.shopping.application.ListShoppingItemsUseCase
import com.domus.shopping.application.ShoppingSort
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
    private val listShoppingItemsUseCase: ListShoppingItemsUseCase,
    private val addShoppingItemUseCase: AddShoppingItemUseCase,
    private val deleteShoppingItemUseCase: DeleteShoppingItemUseCase,
) {
    @GetMapping
    fun getItems(
        @RequestParam(required = false) sort: String?,
    ): List<ShoppingItemResponse> =
        listShoppingItemsUseCase
            .getItems(ShoppingSort.from(sort))
            .map(ShoppingItemResponse::fromDomain)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun addItem(
        @Valid @RequestBody request: ShoppingItemRequest,
    ): ShoppingItemResponse = ShoppingItemResponse.fromDomain(addShoppingItemUseCase.add(request.name))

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
