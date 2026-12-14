package com.domus.shopping.adapters.persistence

import com.domus.shopping.createShoppingItem
import com.domus.shopping.createShoppingList
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

class JsonShoppingListRepositoryTest {
    @TempDir
    lateinit var tempDir: Path

    private val objectMapper = jacksonObjectMapper()

    private fun repository() = JsonShoppingListRepository(tempDir.resolve("shopping"), objectMapper)

    @Test
    fun `returns empty when the directory does not exist`() {
        assertThat(repository().findAll()).isEmpty()
        assertThat(repository().findById(UUID.randomUUID())).isNull()
    }

    @Test
    fun `round-trips a list with items`() {
        val repository = repository()
        val list =
            createShoppingList(
                name = "Groceries",
                items =
                    listOf(
                        createShoppingItem(name = "Milk", purchased = true, categoryId = "dairy", position = 0),
                        createShoppingItem(name = "Eggs"),
                    ),
            )

        repository.save(list)

        assertThat(repository.findById(list.id)).isEqualTo(list)
    }

    @Test
    fun `writes one file per list`() {
        val repository = repository()

        repository.save(createShoppingList(name = "Groceries"))
        repository.save(createShoppingList(name = "Hardware"))

        assertThat(repository.findAll()).hasSize(2)
    }

    @Test
    fun `reads a document with missing optional fields`() {
        val directory = tempDir.resolve("shopping")
        Files.createDirectories(directory)
        val id = UUID.randomUUID()
        Files.writeString(directory.resolve("$id.json"), """{"id":"$id","name":"Shopping"}""")

        val list = repository().findById(id)!!

        assertThat(list.name.value).isEqualTo("Shopping")
        assertThat(list.items).isEmpty()
    }

    @Test
    fun `reads items without purchased as pending`() {
        val directory = tempDir.resolve("shopping")
        Files.createDirectories(directory)
        val listId = UUID.randomUUID()
        val itemId = UUID.randomUUID()
        Files.writeString(
            directory.resolve("$listId.json"),
            """{"id":"$listId","name":"Shopping","items":[{"id":"$itemId","name":"Milk"}]}""",
        )

        val item = repository().findById(listId)!!.items.single()

        assertThat(item.purchased).isFalse()
        assertThat(item.categoryId).isNull()
        assertThat(item.position).isNull()
    }

    @Test
    fun `ignores unknown fields for expand-then-contract`() {
        val directory = tempDir.resolve("shopping")
        Files.createDirectories(directory)
        val id = UUID.randomUUID()
        Files.writeString(directory.resolve("$id.json"), """{"id":"$id","name":"Shopping","future":"value"}""")

        assertThat(repository().findById(id)!!.name.value).isEqualTo("Shopping")
    }

    @Test
    fun `rejects a document whose id does not match the file name`() {
        val directory = tempDir.resolve("shopping")
        Files.createDirectories(directory)
        val fileId = UUID.randomUUID()
        Files.writeString(directory.resolve("$fileId.json"), """{"id":"${UUID.randomUUID()}","name":"Shopping"}""")

        assertThatThrownBy { repository().findById(fileId) }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `deletes a list document`() {
        val repository = repository()
        val list = createShoppingList(name = "Groceries")
        repository.save(list)

        assertThat(repository.delete(list.id)).isTrue()
        assertThat(repository.findById(list.id)).isNull()
        assertThat(repository.delete(list.id)).isFalse()
    }
}
