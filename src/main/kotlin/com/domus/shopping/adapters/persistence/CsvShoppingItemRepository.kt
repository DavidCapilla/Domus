package com.domus.shopping.adapters.persistence

import com.domus.shared.persistence.writeAtomically
import com.domus.shopping.core.ShoppingItem
import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.core.ShoppingItemRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Repository
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

@Repository
class CsvShoppingItemRepository(
    @param:Value("\${domus.persistence.shopping.path}") private val csvPath: Path,
) : ShoppingItemRepository {
    private fun readAll(): List<ShoppingItem> {
        if (!Files.exists(csvPath)) return emptyList()
        return Files
            .readAllLines(csvPath)
            .drop(1)
            .filter { it.isNotBlank() }
            .map { line ->
                val parts = line.split(",")
                ShoppingItem(
                    id = UUID.fromString(parts[0]),
                    name = ShoppingItemName.of(parts[1]),
                )
            }
    }

    private fun writeAll(items: List<ShoppingItem>) {
        val lines = mutableListOf("id,name")
        lines.addAll(items.map { it.toCsvLine() })
        writeAtomically(csvPath, lines)
    }

    private fun ShoppingItem.toCsvLine(): String =
        listOf(
            id.toString(),
            name.value,
        ).joinToString(",")

    @Synchronized
    override fun findAll(): List<ShoppingItem> = readAll()

    @Synchronized
    override fun findById(id: UUID): ShoppingItem? = readAll().find { it.id == id }

    @Synchronized
    override fun save(item: ShoppingItem): Boolean {
        val items = readAll().toMutableList()
        if (items.any { it.id == item.id }) return false
        items.add(item)
        writeAll(items)
        return true
    }

    @Synchronized
    override fun delete(id: UUID): Boolean {
        val items = readAll().toMutableList()
        val removed = items.removeAll { it.id == id }
        if (removed) writeAll(items)
        return removed
    }
}
