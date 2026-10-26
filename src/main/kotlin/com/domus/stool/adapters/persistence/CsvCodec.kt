package com.domus.stool.adapters.persistence

object CsvCodec {

    fun parse(text: String): List<List<String>> {
        if (text.isEmpty()) return emptyList()

        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var index = 0

        fun finishField() {
            row.add(field.toString())
            field.clear()
        }

        fun finishRow() {
            finishField()
            rows.add(row.toList())
            row.clear()
        }

        while (index < text.length) {
            val char = text[index]
            if (inQuotes) {
                when {
                    char == '"' && index + 1 < text.length && text[index + 1] == '"' -> {
                        field.append('"')
                        index++
                    }

                    char == '"' -> inQuotes = false
                    else -> field.append(char)
                }
            } else {
                when (char) {
                    '"' -> inQuotes = true
                    ',' -> finishField()
                    '\n' -> finishRow()
                    '\r' -> {
                        if (index + 1 < text.length && text[index + 1] == '\n') index++
                        finishRow()
                    }

                    else -> field.append(char)
                }
            }
            index++
        }

        if (field.isNotEmpty() || row.isNotEmpty()) finishRow()
        return rows
    }

    fun format(rows: List<List<String?>>): String = buildString {
        rows.forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) append('\n')
            row.forEachIndexed { fieldIndex, value ->
                if (fieldIndex > 0) append(',')
                append(escape(value.orEmpty()))
            }
        }
        if (rows.isNotEmpty()) append('\n')
    }

    private fun escape(value: String): String {
        val requiresQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        if (!requiresQuotes) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}
