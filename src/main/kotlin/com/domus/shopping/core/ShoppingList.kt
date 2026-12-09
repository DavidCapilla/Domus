package com.domus.shopping.core

import java.util.UUID

data class ShoppingList(
    val id: UUID,
    val name: ShoppingListName,
    val items: List<ShoppingItem> = emptyList(),
) {
    fun addItem(
        itemName: ShoppingItemName,
        itemId: UUID = UUID.randomUUID(),
    ): ShoppingList {
        if (items.any { it.name == itemName }) {
            throw ShoppingItemAlreadyExistsException(itemName.value)
        }
        return copy(items = items + ShoppingItem(id = itemId, name = itemName))
    }

    fun removeItem(itemId: UUID): ShoppingList {
        if (items.none { it.id == itemId }) {
            throw ShoppingItemNotFoundException(itemId)
        }
        return copy(items = items.filterNot { it.id == itemId })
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
