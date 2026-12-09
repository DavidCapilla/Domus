package com.domus.chores.adapters.persistence

import com.domus.chores.core.Schedule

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
