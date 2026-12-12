package com.domus.shopping.adapters.web

import com.domus.shopping.adapters.web.dto.ShoppingGroupView
import com.domus.shopping.adapters.web.dto.ShoppingItemView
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
import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.UnknownShoppingCategoryException
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestParam
import java.util.UUID

@Controller
class ShoppingWebController(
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
        @RequestParam(defaultValue = "") categoryId: String,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        val ordering = ShoppingSort.from(sort)
        if (name.isBlank()) {
            toast(response, "Name is required")
        } else {
            try {
                addShoppingItemUseCase.add(name, categoryId)
            } catch (_: ShoppingItemAlreadyExistsException) {
                toast(response, "A shopping item with this name already exists")
            } catch (_: UnknownShoppingCategoryException) {
                toast(response, "Unknown category")
            }
        }
        render(model, ordering)
        return "shopping/list :: shopping-list"
    }

    @PostMapping("/shopping/items/{id}/purchase")
    fun purchase(
        @PathVariable id: UUID,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        setPurchased(id, purchased = true, response)
        return renderFragment(model, sort)
    }

    @PostMapping("/shopping/items/{id}/unpurchase")
    fun unpurchase(
        @PathVariable id: UUID,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        setPurchased(id, purchased = false, response)
        return renderFragment(model, sort)
    }

    @PutMapping("/shopping/items/{id}")
    fun rename(
        @PathVariable id: UUID,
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
                renameShoppingItemUseCase.rename(id, name)
            } catch (_: ShoppingItemAlreadyExistsException) {
                toast(response, "A shopping item with this name already exists")
            } catch (_: ShoppingItemNotFoundException) {
                toast(response, "Shopping item not found")
            } catch (exception: IllegalArgumentException) {
                toast(response, exception.message ?: "Invalid name")
            }
        }
        render(model, ordering)
        return "shopping/list :: shopping-list"
    }

    @PutMapping("/shopping/items/{id}/category")
    fun setCategory(
        @PathVariable id: UUID,
        @RequestParam(defaultValue = "") categoryId: String,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        val ordering = ShoppingSort.from(sort)
        try {
            setShoppingItemCategoryUseCase.setCategory(id, categoryId)
        } catch (_: UnknownShoppingCategoryException) {
            toast(response, "Unknown category")
        } catch (_: ShoppingItemNotFoundException) {
            toast(response, "Shopping item not found")
        }
        render(model, ordering)
        return "shopping/list :: shopping-list"
    }

    @DeleteMapping("/shopping/purchased")
    fun clearPurchased(
        @RequestParam(required = false) sort: String?,
        model: Model,
    ): String {
        clearPurchasedItemsUseCase.clear()
        return renderFragment(model, sort)
    }

    @PutMapping("/shopping/items/order")
    fun reorder(
        @RequestParam(defaultValue = "") order: String,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        val ordering = ShoppingSort.from(sort)
        val itemIds = parseOrder(order, response)
        if (itemIds != null && itemIds.isNotEmpty()) {
            try {
                reorderShoppingItemsUseCase.reorder(itemIds)
            } catch (_: ShoppingItemNotFoundException) {
                toast(response, "Shopping item not found")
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

    private fun setPurchased(
        id: UUID,
        purchased: Boolean,
        response: HttpServletResponse,
    ) {
        try {
            setShoppingItemPurchasedUseCase.setPurchased(id, purchased)
        } catch (_: ShoppingItemNotFoundException) {
            toast(response, "Shopping item not found")
        }
    }

    private fun renderFragment(
        model: Model,
        sort: String?,
    ): String {
        render(model, ShoppingSort.from(sort))
        return "shopping/list :: shopping-list"
    }

    private fun render(
        model: Model,
        sort: ShoppingSort,
    ) {
        val categories = shoppingCategories.all()
        val views =
            if (sort == ShoppingSort.CATEGORY) {
                items().map { ShoppingItemView.fromDomain(it, shoppingCategories) }
            } else {
                items()
                    .ordered(sort)
                    .map { ShoppingItemView.fromDomain(it, shoppingCategories) }
            }
        model.addAttribute("sort", sort)
        model.addAttribute("categories", categories)
        model.addAttribute("pendingGroups", groups(views.filterNot { it.purchased }, sort, categories))
        model.addAttribute("purchasedGroups", groups(views.filter { it.purchased }, sort, categories))
    }

    private fun groups(
        views: List<ShoppingItemView>,
        sort: ShoppingSort,
        categories: List<ShoppingCategoryView>,
    ): List<ShoppingGroupView> {
        if (sort != ShoppingSort.CATEGORY) {
            if (views.isEmpty()) return emptyList()
            return listOf(ShoppingGroupView(label = null, emoji = null, items = views))
        }
        val knownIds = categories.map { it.id }.toSet()
        val result = mutableListOf<ShoppingGroupView>()
        for (category in categories) {
            val items = views.filter { it.categoryId == category.id }.sortedBy { it.name.lowercase() }
            if (items.isNotEmpty()) {
                result.add(ShoppingGroupView(label = category.displayName, emoji = category.emoji, items = items))
            }
        }
        val referencedIds = views.mapNotNull { it.categoryId }.distinct()
        val unknownIds = referencedIds.filterNot { it in knownIds }.sorted()
        for (id in unknownIds) {
            val items = views.filter { it.categoryId == id }.sortedBy { it.name.lowercase() }
            result.add(ShoppingGroupView(label = id, emoji = null, items = items))
        }
        val ungrouped = views.filter { it.categoryId == null }.sortedBy { it.name.lowercase() }
        if (ungrouped.isNotEmpty()) {
            result.add(ShoppingGroupView(label = "Uncategorized", emoji = null, items = ungrouped))
        }
        return result
    }

    private fun items(): List<ShoppingItem> = getShoppingListUseCase.get()?.items ?: emptyList()

    private fun parseOrder(
        order: String,
        response: HttpServletResponse,
    ): List<UUID>? {
        val parts = order.split(",").map { it.trim() }
        val nonEmpty = parts.filter { it.isNotEmpty() }
        return try {
            nonEmpty.map(UUID::fromString)
        } catch (_: IllegalArgumentException) {
            toast(response, "Invalid order")
            null
        }
    }

    private fun toast(
        response: HttpServletResponse,
        message: String,
    ) {
        response.addHeader("HX-Trigger", """{"showToast":"$message"}""")
    }
}
