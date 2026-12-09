package com.domus.shopping.adapters.persistence

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class JsonFilesTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `creates parent directories and writes content`() {
        val path = tempDir.resolve("nested/list.json")

        writeAtomically(path, """{"id":"1"}""")

        assertThat(Files.readString(path)).isEqualTo("""{"id":"1"}""")
    }

    @Test
    fun `replaces existing content`() {
        val path = tempDir.resolve("list.json")

        writeAtomically(path, "old")
        writeAtomically(path, "new")

        assertThat(Files.readString(path)).isEqualTo("new")
    }
}
