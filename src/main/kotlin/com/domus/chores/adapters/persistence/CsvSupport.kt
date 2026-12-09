package com.domus.chores.adapters.persistence

import com.domus.chores.core.Schedule
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

internal fun parseSchedule(value: String): Schedule =
    when {
        value == "one_time" -> {
            Schedule.OneTime
        }

        value.startsWith("every_n_days") -> {
            val days = value.removeSurrounding("every_n_days(", ")").toInt()
            Schedule.EveryNDays(days)
        }

        else -> {
            error("Unknown schedule type: $value")
        }
    }

internal fun formatSchedule(schedule: Schedule): String =
    when (schedule) {
        is Schedule.OneTime -> "one_time"
        is Schedule.EveryNDays -> "every_n_days(${schedule.days})"
    }

internal fun writeAtomically(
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
