package com.domus.shopping.core

data class ShoppingCategory(
    val id: String,
    val name: String,
) {
    init {
        require(id.isNotBlank()) { "Category id cannot be blank" }
        require(name.isNotBlank()) { "Category name cannot be blank" }
    }
}
