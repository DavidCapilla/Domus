package com.domus.shopping.adapters.web

import com.domus.chores.adapters.web.HouseholdMembersView
import com.domus.chores.adapters.web.SelectedMemberModelAttributes
import com.domus.chores.adapters.web.dto.HouseholdMemberDto
import com.domus.shopping.adapters.web.dto.ShoppingGroupView
import com.domus.shopping.adapters.web.dto.ShoppingItemView
import com.domus.shopping.adapters.web.dto.ShoppingListResponse
import com.domus.shopping.adapters.web.dto.ShoppingListSummaryView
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
import com.domus.shopping.application.ShoppingSort
import com.domus.shopping.application.ordered
import com.domus.shopping.core.ShoppingItemAlreadyExistsException
import com.domus.shopping.core.ShoppingItemNotFoundException
import com.domus.shopping.core.ShoppingListAlreadyExistsException
import com.domus.shopping.core.ShoppingListNotFoundException
import com.domus.shopping.core.UnknownShoppingCategoryException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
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
    private val createShoppingListUseCase: CreateShoppingListUseCase,
    private val renameShoppingListUseCase: RenameShoppingListUseCase,
    private val deleteShoppingListUseCase: DeleteShoppingListUseCase,
    private val listShoppingListsUseCase: ListShoppingListsUseCase,
    private val shoppingCategories: ShoppingCategoriesView,
    private val householdMembers: HouseholdMembersView,
    private val selectedMemberModelAttributes: SelectedMemberModelAttributes,
) {
    @ModelAttribute("members")
    fun members(): List<HouseholdMemberDto> = householdMembers.all()

    @ModelAttribute
    fun selectedMemberAttributes(
        model: Model,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ) = selectedMemberModelAttributes.populate(model, request, response)

    @GetMapping("/shopping")
    fun index(model: Model): String {
        model.addAttribute("lists", listSummaries())
        return "shopping/index"
    }

    @GetMapping("/shopping/lists/{listId}")
    fun page(
        @PathVariable listId: UUID,
        model: Model,
    ): String {
        render(model, listId, ShoppingSort.RECENT)
        return "shopping/page"
    }

    @PostMapping("/shopping/lists")
    fun createList(
        @RequestParam(defaultValue = "") name: String,
    ): ResponseEntity<Void> =
        try {
            val list = createShoppingListUseCase.create(name)
            redirect("/shopping/lists/${list.id}")
        } catch (_: ShoppingListAlreadyExistsException) {
            toastResponse("A shopping list with this name already exists")
        } catch (exception: IllegalArgumentException) {
            toastResponse(exception.message ?: "Invalid list name")
        }

    @PutMapping("/shopping/lists/{listId}")
    fun renameList(
        @PathVariable listId: UUID,
        @RequestParam(defaultValue = "") name: String,
    ): ResponseEntity<Void> =
        try {
            renameShoppingListUseCase.rename(listId, name)
            redirect("/shopping/lists/$listId")
        } catch (_: ShoppingListAlreadyExistsException) {
            toastResponse("A shopping list with this name already exists")
        } catch (_: ShoppingListNotFoundException) {
            toastResponse("Shopping list not found")
        } catch (exception: IllegalArgumentException) {
            toastResponse(exception.message ?: "Invalid list name")
        }

    @DeleteMapping("/shopping/lists/{listId}")
    fun deleteList(
        @PathVariable listId: UUID,
    ): ResponseEntity<Void> =
        try {
            deleteShoppingListUseCase.delete(listId)
            redirect("/shopping")
        } catch (_: ShoppingListNotFoundException) {
            toastResponse("Shopping list not found")
        }

    @GetMapping("/shopping/lists/{listId}/items")
    fun items(
        @PathVariable listId: UUID,
        @RequestParam(required = false) sort: String?,
        model: Model,
    ): String {
        render(model, listId, ShoppingSort.from(sort))
        return "shopping/list :: shopping-list"
    }

    @PostMapping("/shopping/lists/{listId}/items")
    fun add(
        @PathVariable listId: UUID,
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
                addShoppingItemUseCase.add(listId, name, categoryId)
            } catch (_: ShoppingItemAlreadyExistsException) {
                toast(response, "A shopping item with this name already exists")
            } catch (_: UnknownShoppingCategoryException) {
                toast(response, "Unknown category")
            }
        }
        render(model, listId, ordering)
        return "shopping/list :: shopping-list"
    }

    @PostMapping("/shopping/lists/{listId}/items/{itemId}/purchase")
    fun purchase(
        @PathVariable listId: UUID,
        @PathVariable itemId: UUID,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        setPurchased(listId, itemId, purchased = true, response)
        return renderFragment(model, listId, sort)
    }

    @PostMapping("/shopping/lists/{listId}/items/{itemId}/unpurchase")
    fun unpurchase(
        @PathVariable listId: UUID,
        @PathVariable itemId: UUID,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        setPurchased(listId, itemId, purchased = false, response)
        return renderFragment(model, listId, sort)
    }

    @PutMapping("/shopping/lists/{listId}/items/{itemId}")
    fun rename(
        @PathVariable listId: UUID,
        @PathVariable itemId: UUID,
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
                renameShoppingItemUseCase.rename(listId, itemId, name)
            } catch (_: ShoppingItemAlreadyExistsException) {
                toast(response, "A shopping item with this name already exists")
            } catch (_: ShoppingItemNotFoundException) {
                toast(response, "Shopping item not found")
            } catch (exception: IllegalArgumentException) {
                toast(response, exception.message ?: "Invalid name")
            }
        }
        render(model, listId, ordering)
        return "shopping/list :: shopping-list"
    }

    @PutMapping("/shopping/lists/{listId}/items/{itemId}/category")
    fun setCategory(
        @PathVariable listId: UUID,
        @PathVariable itemId: UUID,
        @RequestParam(defaultValue = "") categoryId: String,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        val ordering = ShoppingSort.from(sort)
        try {
            setShoppingItemCategoryUseCase.setCategory(listId, itemId, categoryId)
        } catch (_: UnknownShoppingCategoryException) {
            toast(response, "Unknown category")
        } catch (_: ShoppingItemNotFoundException) {
            toast(response, "Shopping item not found")
        }
        render(model, listId, ordering)
        return "shopping/list :: shopping-list"
    }

    @PutMapping("/shopping/lists/{listId}/items/order")
    fun reorder(
        @PathVariable listId: UUID,
        @RequestParam(defaultValue = "") order: String,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        val ordering = ShoppingSort.from(sort)
        val itemIds = parseOrder(order, response)
        if (itemIds != null && itemIds.isNotEmpty()) {
            try {
                reorderShoppingItemsUseCase.reorder(listId, itemIds)
            } catch (_: ShoppingItemNotFoundException) {
                toast(response, "Shopping item not found")
            }
        }
        render(model, listId, ordering)
        return "shopping/list :: shopping-list"
    }

    @DeleteMapping("/shopping/lists/{listId}/purchased")
    fun clearPurchased(
        @PathVariable listId: UUID,
        @RequestParam(required = false) sort: String?,
        model: Model,
    ): String {
        clearPurchasedItemsUseCase.clear(listId)
        return renderFragment(model, listId, sort)
    }

    @DeleteMapping("/shopping/lists/{listId}/items/{itemId}")
    fun delete(
        @PathVariable listId: UUID,
        @PathVariable itemId: UUID,
        @RequestParam(required = false) sort: String?,
        model: Model,
        response: HttpServletResponse,
    ): String {
        val ordering = ShoppingSort.from(sort)
        try {
            deleteShoppingItemUseCase.delete(listId, itemId)
        } catch (_: ShoppingItemNotFoundException) {
            toast(response, "Shopping item not found")
        }
        render(model, listId, ordering)
        return "shopping/list :: shopping-list"
    }

    private fun setPurchased(
        listId: UUID,
        itemId: UUID,
        purchased: Boolean,
        response: HttpServletResponse,
    ) {
        try {
            setShoppingItemPurchasedUseCase.setPurchased(listId, itemId, purchased)
        } catch (_: ShoppingItemNotFoundException) {
            toast(response, "Shopping item not found")
        }
    }

    private fun renderFragment(
        model: Model,
        listId: UUID,
        sort: String?,
    ): String {
        render(model, listId, ShoppingSort.from(sort))
        return "shopping/list :: shopping-list"
    }

    private fun render(
        model: Model,
        listId: UUID,
        sort: ShoppingSort,
    ) {
        val list = getShoppingListUseCase.get(listId) ?: throw ShoppingListNotFoundException(listId)
        val categories = shoppingCategories.all()
        val views =
            if (sort == ShoppingSort.CATEGORY) {
                list.items.map { ShoppingItemView.fromDomain(it, shoppingCategories) }
            } else {
                list.items
                    .ordered(sort)
                    .map { ShoppingItemView.fromDomain(it, shoppingCategories) }
            }
        model.addAttribute("sort", sort)
        model.addAttribute("listId", list.id.toString())
        model.addAttribute("list", ShoppingListResponse.fromDomain(list))
        model.addAttribute("lists", allLists())
        model.addAttribute("categories", categories)
        model.addAttribute("pendingGroups", groups(views.filterNot { it.purchased }, sort, categories))
        model.addAttribute("purchasedGroups", groups(views.filter { it.purchased }, sort, categories))
    }

    private fun allLists(): List<ShoppingListResponse> = listShoppingListsUseCase.all().map(ShoppingListResponse::fromDomain)

    private fun listSummaries() = listShoppingListsUseCase.all().map(ShoppingListSummaryView::fromDomain)

    private fun redirect(path: String): ResponseEntity<Void> = ResponseEntity.ok().header("HX-Redirect", path).build()

    private fun toastResponse(message: String): ResponseEntity<Void> =
        ResponseEntity.ok().header("HX-Trigger", """{"showToast":"$message"}""").build()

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

    @ExceptionHandler(ShoppingListNotFoundException::class)
    fun handleListNotFound(): ResponseEntity<String> = ResponseEntity("Shopping list not found", HttpStatus.NOT_FOUND)
}
