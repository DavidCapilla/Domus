package com.domus.shopping.adapters.web

import com.domus.shopping.adapters.web.dto.ShoppingItemView
import com.domus.shopping.application.AddShoppingItemUseCase
import com.domus.shopping.application.DeleteShoppingItemUseCase
import com.domus.shopping.application.GetShoppingListUseCase
import com.domus.shopping.application.ShoppingSort
import com.domus.shopping.application.ordered
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingItemNotFoundException
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import java.util.UUID

@Controller
class ShoppingWebController(
    private val getShoppingListUseCase: GetShoppingListUseCase,
    private val addShoppingItemUseCase: AddShoppingItemUseCase,
    private val deleteShoppingItemUseCase: DeleteShoppingItemUseCase,
) {
    @GetMapping("/shopping")
    fun index(model: Model): String {
        render(model, ShoppingSort.RECENT)
        return "shopping/page"
    }

    @GetMapping("/shopping/items")
    fun items(
        @RequestParam(required = false) sort: String?,
        model: Model,
    ): String {
        render(model, ShoppingSort.from(sort))
        return "shopping/list :: shopping-list"
    }

    @PostMapping("/shopping/items")
    fun add(
        @RequestParam(defaultValue = "") name: String,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        val ordering = ShoppingSort.from(sort)
        if (name.isBlank()) {
            toast(response, "Name is required")
        } else {
            try {
                addShoppingItemUseCase.add(name)
            } catch (_: ShoppingItemAlreadyExistsException) {
                toast(response, "A shopping item with this name already exists")
            }
        }
        render(model, ordering)
        return "shopping/list :: shopping-list"
    }

    @DeleteMapping("/shopping/items/{id}")
    fun delete(
        @PathVariable id: UUID,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        val ordering = ShoppingSort.from(sort)
        try {
            deleteShoppingItemUseCase.delete(id)
        } catch (_: ShoppingItemNotFoundException) {
            toast(response, "Shopping item not found")
        }
        render(model, ordering)
        return "shopping/list :: shopping-list"
    }

    private fun render(
        model: Model,
        sort: ShoppingSort,
    ) {
        model.addAttribute("sort", sort)
        model.addAttribute("items", pendingItems(sort))
    }

    private fun pendingItems(sort: ShoppingSort): List<ShoppingItemView> {
        val items = getShoppingListUseCase.get()?.items ?: return emptyList()
        return items
            .filterNot { it.purchased }
            .ordered(sort)
            .map { ShoppingItemView.fromDomain(it) }
    }

    private fun toast(
        response: HttpServletResponse,
        message: String,
    ) {
        response.addHeader("HX-Trigger", """{"showToast":"$message"}""")
    }
}
