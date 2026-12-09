package com.domus.shopping.adapters.persistence

import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

internal fun writeAtomically(
    path: Path,
    content: String,
) {
    val dir = path.toAbsolutePath().parent
    if (dir == null) {
        Files.writeString(path, content)
        return
    }
    Files.createDirectories(dir)
    val temp = Files.createTempFile(dir, "${path.fileName}.", ".tmp")
    try {
        Files.writeString(temp, content)
        try {
            Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING)
        }
    } finally {
        Files.deleteIfExists(temp)
    }
}
