package com.domus.shopping.core

import java.util.UUID

data class ShoppingItem(
    val id: UUID,
    val name: ShoppingItemName,
    val purchased: Boolean = false,
    val categoryId: String? = null,
    val position: Int? = null,
) {
    companion object {
        val byName: Comparator<ShoppingItem> = compareBy { it.name.value.lowercase() }
    }
}

data class ShoppingItemName private constructor(
    val value: String,
) {
    init {
        require(value.isNotBlank()) { "Name cannot be blank" }
        require(value.length <= MAX_LENGTH) { "Name cannot exceed $MAX_LENGTH characters" }
        require(value.none { it == '\n' || it == '\r' }) { "Name cannot contain line breaks" }
    }

    companion object {
        const val MAX_LENGTH = 100

        fun of(raw: String): ShoppingItemName = ShoppingItemName(raw.trim())
    }

    override fun equals(other: Any?): Boolean = other is ShoppingItemName && value.equals(other.value, ignoreCase = true)

    override fun hashCode(): Int = value.lowercase().hashCode()
}
