package com.domus.shared.persistence

import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

fun writeAtomically(
    path: Path,
    lines: List<String>,
) {
    val dir = path.toAbsolutePath().parent
    if (dir == null) {
        Files.write(path, lines)
        return
    }
    Files.createDirectories(dir)
    val temp = Files.createTempFile(dir, "${path.fileName}.", ".tmp")
    try {
        Files.write(temp, lines)
        try {
            Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING)
        }
    } finally {
        Files.deleteIfExists(temp)
    }
}
