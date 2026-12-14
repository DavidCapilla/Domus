package com.domus.shopping.adapters.web

import com.domus.shopping.adapters.web.dto.ShoppingListRequest
import com.domus.shopping.adapters.web.dto.ShoppingListResponse
import com.domus.shopping.application.CreateShoppingListUseCase
import com.domus.shopping.application.DeleteShoppingListUseCase
import com.domus.shopping.application.GetShoppingListUseCase
import com.domus.shopping.application.ListShoppingListsUseCase
import com.domus.shopping.application.RenameShoppingListUseCase
import com.domus.shopping.core.ShoppingListAlreadyExistsException
import com.domus.shopping.core.ShoppingListNotFoundException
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
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/shopping/lists")
class ShoppingListsController(
    private val listShoppingListsUseCase: ListShoppingListsUseCase,
    private val getShoppingListUseCase: GetShoppingListUseCase,
    private val createShoppingListUseCase: CreateShoppingListUseCase,
    private val renameShoppingListUseCase: RenameShoppingListUseCase,
    private val deleteShoppingListUseCase: DeleteShoppingListUseCase,
) {
    @GetMapping
    fun getLists(): List<ShoppingListResponse> = listShoppingListsUseCase.all().map(ShoppingListResponse::fromDomain)

    @GetMapping("/{listId}")
    fun getList(
        @PathVariable listId: UUID,
    ): ShoppingListResponse {
        val list = getShoppingListUseCase.get(listId) ?: throw ShoppingListNotFoundException(listId)
        return ShoppingListResponse.fromDomain(list)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createList(
        @Valid @RequestBody request: ShoppingListRequest,
    ): ShoppingListResponse = ShoppingListResponse.fromDomain(createShoppingListUseCase.create(request.name))

    @PutMapping("/{listId}")
    fun renameList(
        @PathVariable listId: UUID,
        @Valid @RequestBody request: ShoppingListRequest,
    ): ShoppingListResponse = ShoppingListResponse.fromDomain(renameShoppingListUseCase.rename(listId, request.name))

    @DeleteMapping("/{listId}")
    fun deleteList(
        @PathVariable listId: UUID,
    ) {
        deleteShoppingListUseCase.delete(listId)
    }

    @ExceptionHandler(ShoppingListAlreadyExistsException::class)
    fun handleAlreadyExists(): ResponseEntity<String> = ResponseEntity("Shopping list already exists", HttpStatus.CONFLICT)

    @ExceptionHandler(ShoppingListNotFoundException::class)
    fun handleNotFound(): ResponseEntity<String> = ResponseEntity("Shopping list not found", HttpStatus.NOT_FOUND)

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleInvalidArgument(exception: IllegalArgumentException): ResponseEntity<String> =
        ResponseEntity(exception.message ?: "Invalid shopping list", HttpStatus.BAD_REQUEST)
}
