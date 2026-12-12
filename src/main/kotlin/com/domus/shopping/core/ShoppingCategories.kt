package com.domus.shopping.core

interface ShoppingCategories {
    fun all(): List<ShoppingCategory>

    fun byId(id: String): ShoppingCategory?
}
