package com.domus.stool.adapters.persistence

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CsvCodecTest {

    @Test
    fun `parses quoted commas quotes and newlines`() {
        val text = "id,notes\n1,\"hello, \"\"world\"\"\"\n2,\"line one\nline two\"\n"

        val rows = CsvCodec.parse(text)

        assertEquals(
            listOf(
                listOf("id", "notes"),
                listOf("1", "hello, \"world\""),
                listOf("2", "line one\nline two"),
            ),
            rows,
        )
        assertEquals(text, CsvCodec.format(rows))
    }

    @Test
    fun `parses crlf line endings outside quoted fields`() {
        val rows = CsvCodec.parse("a,b\r\n1,\"x\r\ny\"\r\n")

        assertEquals(
            listOf(
                listOf("a", "b"),
                listOf("1", "x\r\ny"),
            ),
            rows,
        )
    }
}
