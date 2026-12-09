package com.domus.chores.adapters.persistence

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class CsvSupportTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `creates parent directories and writes lines`() {
        val path = tempDir.resolve("nested/out.csv")

        writeAtomically(path, listOf("a,b", "c,d"))

        assertThat(Files.readAllLines(path)).containsExactly("a,b", "c,d")
    }

    @Test
    fun `replaces existing content`() {
        val path = tempDir.resolve("out.csv")

        writeAtomically(path, listOf("old"))
        writeAtomically(path, listOf("new"))

        assertThat(Files.readAllLines(path)).containsExactly("new")
    }
}
