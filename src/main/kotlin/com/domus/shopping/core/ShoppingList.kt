package com.domus.shopping.core

import java.util.UUID

data class ShoppingList(
    val id: UUID,
    val name: ShoppingListName,
    val items: List<ShoppingItem> = emptyList(),
) {
    fun addItem(
        itemName: ShoppingItemName,
        categoryId: String? = null,
    ): ShoppingList {
        val existing = items.find { it.name == itemName }
        if (existing != null) {
            if (!existing.purchased) {
                throw ShoppingItemAlreadyExistsException(itemName.value)
            }
            val reactivated = existing.copy(purchased = false, categoryId = categoryId ?: existing.categoryId)
            return copy(items = items.filterNot { it.id == existing.id } + reactivated)
        }
        return copy(items = items + ShoppingItem(id = UUID.randomUUID(), name = itemName, categoryId = categoryId))
    }

    fun setCategory(
        itemId: UUID,
        categoryId: String?,
    ): ShoppingList {
        if (items.none { it.id == itemId }) {
            throw ShoppingItemNotFoundException(itemId)
        }
        return copy(items = items.map { if (it.id == itemId) it.copy(categoryId = categoryId) else it })
    }

    fun removeItem(itemId: UUID): ShoppingList {
        if (items.none { it.id == itemId }) {
            throw ShoppingItemNotFoundException(itemId)
        }
        return copy(items = items.filterNot { it.id == itemId })
    }

    fun purchase(itemId: UUID): ShoppingList = setPurchased(itemId, purchased = true)

    fun unpurchase(itemId: UUID): ShoppingList = setPurchased(itemId, purchased = false)

    fun clearPurchased(): ShoppingList = copy(items = items.filterNot { it.purchased })

    fun renameItem(
        itemId: UUID,
        newName: ShoppingItemName,
    ): ShoppingList {
        val item = items.find { it.id == itemId } ?: throw ShoppingItemNotFoundException(itemId)
        if (item.name == newName) return this
        if (items.any { it.id != itemId && it.name == newName }) {
            throw ShoppingItemAlreadyExistsException(newName.value)
        }
        return copy(items = items.map { if (it.id == itemId) it.copy(name = newName) else it })
    }

    private fun setPurchased(
        itemId: UUID,
        purchased: Boolean,
    ): ShoppingList {
        if (items.none { it.id == itemId }) {
            throw ShoppingItemNotFoundException(itemId)
        }
        return copy(items = items.map { if (it.id == itemId) it.copy(purchased = purchased) else it })
    }

    companion object {
        fun create(name: ShoppingListName): ShoppingList = ShoppingList(id = UUID.randomUUID(), name = name)
    }
}

data class ShoppingListName private constructor(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "List name cannot be blank" }
        require(value.length <= MAX_LENGTH) { "List name cannot exceed $MAX_LENGTH characters" }
        require(value.none { it == '\n' || it == '\r' }) { "List name cannot contain line breaks" }
    }

    companion object {
        const val MAX_LENGTH = 100

        fun of(raw: String): ShoppingListName = ShoppingListName(raw.trim())
    }

    override fun equals(other: Any?): Boolean = other is ShoppingListName && value.equals(other.value, ignoreCase = true)

    override fun hashCode(): Int = value.lowercase().hashCode()
}
