package com.domus.shopping.adapters.config

import com.domus.shopping.core.ShoppingCategories
import com.domus.shopping.core.ShoppingCategory
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component

@Configuration
@EnableConfigurationProperties(ShoppingProperties::class)
class ShoppingCategoriesConfig

@ConfigurationProperties(prefix = "domus.shopping")
data class ShoppingProperties(
    val categories: List<ShoppingCategoryProperties> = emptyList(),
)

data class ShoppingCategoryProperties(
    val id: String = "",
    val displayName: String = "",
    val emoji: String? = null,
)

@Component
class ConfiguredShoppingCategories(
    properties: ShoppingProperties,
) : ShoppingCategories {
    private val categories: List<ShoppingCategory> =
        properties.categories.map { ShoppingCategory(id = it.id, name = it.displayName) }

    init {
        require(categories.map { it.id }.distinct().size == categories.size) {
            "Shopping category ids must be unique"
        }
    }

    override fun all(): List<ShoppingCategory> = categories

    override fun byId(id: String): ShoppingCategory? = categories.find { it.id == id }
}
