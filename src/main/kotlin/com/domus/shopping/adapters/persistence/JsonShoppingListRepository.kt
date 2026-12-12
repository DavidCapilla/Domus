package com.domus.shopping.adapters.persistence

import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.core.ShoppingList
import com.domus.shopping.core.ShoppingListName
import com.domus.shopping.core.ShoppingListRepository
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

@Repository
class JsonShoppingListRepository(
    @param:Value("\${domus.persistence.shopping.dir}") private val directory: Path,
    private val objectMapper: ObjectMapper,
) : ShoppingListRepository {
    @Synchronized
    override fun findAll(): List<ShoppingList> {
        if (!Files.exists(directory)) return emptyList()
        Files.list(directory).use { paths ->
            return paths
                .filter { Files.isRegularFile(it) && it.fileName.toString().endsWith(JSON_SUFFIX) }
                .sorted()
                .map { read(it) }
                .toList()
        }
    }

    @Synchronized
    override fun findById(id: UUID): ShoppingList? {
        val file = fileFor(id)
        if (!Files.exists(file)) return null
        return read(file)
    }

    @Synchronized
    override fun save(list: ShoppingList) {
        val document = ShoppingListDocument.fromDomain(list)
        val json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(document)
        writeAtomically(fileFor(list.id), json)
    }

    @Synchronized
    override fun delete(id: UUID): Boolean = Files.deleteIfExists(fileFor(id))

    private fun fileFor(id: UUID): Path = directory.resolve("$id$JSON_SUFFIX")

    private fun read(file: Path): ShoppingList {
        val document = objectMapper.readValue(file.toFile(), ShoppingListDocument::class.java)
        val fileId = file.fileName.toString().removeSuffix(JSON_SUFFIX)
        require(document.id.toString() == fileId) { "Shopping list id does not match file name: $file" }
        return document.toDomain()
    }

    companion object {
        private const val JSON_SUFFIX = ".json"
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
internal data class ShoppingListDocument(
    val id: UUID,
    val name: String,
    val items: List<ShoppingItemDocument> = emptyList(),
) {
    fun toDomain(): ShoppingList =
        ShoppingList(
            id = id,
            name = ShoppingListName.of(name),
            items = items.map { it.toDomain() },
        )

    companion object {
        fun fromDomain(list: ShoppingList): ShoppingListDocument =
            ShoppingListDocument(
                id = list.id,
                name = list.name.value,
                items = list.items.map { ShoppingItemDocument.fromDomain(it) },
            )
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
internal data class ShoppingItemDocument(
    val id: UUID,
    val name: String,
    val purchased: Boolean = false,
    val categoryId: String? = null,
    val position: Int? = null,
) {
    fun toDomain(): ShoppingItem =
        ShoppingItem(
            id = id,
            name = ShoppingItemName.of(name),
            purchased = purchased,
            categoryId = categoryId,
            position = position,
        )

    companion object {
        fun fromDomain(item: ShoppingItem): ShoppingItemDocument =
            ShoppingItemDocument(
                id = item.id,
                name = item.name.value,
                purchased = item.purchased,
                categoryId = item.categoryId,
                position = item.position,
            )
    }
}
