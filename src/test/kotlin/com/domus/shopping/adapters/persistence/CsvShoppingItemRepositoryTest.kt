package com.domus.shopping.adapters.persistence

import com.domus.shopping.core.ShoppingItemName
import com.domus.shopping.createShoppingItem
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

class CsvShoppingItemRepositoryTest {
    @TempDir
    lateinit var tempDir: Path

    private fun repository() = CsvShoppingItemRepository(tempDir.resolve("shopping.csv"))

    @Test
    fun `returns empty when the file does not exist`() {
        assertTrue(repository().findAll().isEmpty())
        assertNull(repository().findById(UUID.randomUUID()))
    }

    @Test
    fun `round-trips items preserving insertion order`() {
        val repository = repository()
        val milk = createShoppingItem(name = "Milk")
        val eggs = createShoppingItem(name = "Eggs")

        assertTrue(repository.save(milk))
        assertTrue(repository.save(eggs))

        assertEquals(listOf(milk, eggs), repository.findAll())
        assertEquals(milk, repository.findById(milk.id))
    }

    @Test
    fun `does not save duplicate ids`() {
        val repository = repository()
        val item = createShoppingItem(name = "Milk")

        assertTrue(repository.save(item))
        assertFalse(repository.save(item))
    }

    @Test
    fun `deletes an item`() {
        val repository = repository()
        val item = createShoppingItem(name = "Milk")
        repository.save(item)

        assertTrue(repository.delete(item.id))
        assertFalse(repository.delete(item.id))
        assertTrue(repository.findAll().isEmpty())
    }

    @Test
    fun `reads a row and ignores trailing columns`() {
        val repository = repository()
        val id = UUID.randomUUID()
        Files.writeString(
            tempDir.resolve("shopping.csv"),
            "id,name,purchased\n$id,Milk,true\n",
        )

        val item = repository.findById(id)!!

        assertEquals(ShoppingItemName.of("Milk"), item.name)
    }
}
