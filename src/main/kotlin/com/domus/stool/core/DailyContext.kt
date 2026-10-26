package com.domus.stool.core

import java.time.Instant
import java.time.LocalDate

class DailyContext private constructor(
    val date: LocalDate,
    val stressLevel: Int?,
    val sleepQuality: SleepQuality?,
    val unusualExercise: Boolean?,
    val notes: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {

    fun withStressLevel(level: Int, now: Instant): DailyContext {
        validateStressLevel(level)
        return DailyContext(
            date = date,
            stressLevel = level,
            sleepQuality = sleepQuality,
            unusualExercise = unusualExercise,
            notes = notes,
            createdAt = createdAt,
            updatedAt = now,
        )
    }

    fun withSleepQuality(quality: SleepQuality, now: Instant): DailyContext =
        DailyContext(
            date = date,
            stressLevel = stressLevel,
            sleepQuality = quality,
            unusualExercise = unusualExercise,
            notes = notes,
            createdAt = createdAt,
            updatedAt = now,
        )

    fun withUnusualExercise(flag: Boolean, now: Instant): DailyContext =
        DailyContext(
            date = date,
            stressLevel = stressLevel,
            sleepQuality = sleepQuality,
            unusualExercise = flag,
            notes = notes,
            createdAt = createdAt,
            updatedAt = now,
        )

    fun withNotes(text: String?, now: Instant): DailyContext {
        val normalizedNotes = normalizeNotes(text)
        ensureNotEmpty(stressLevel, sleepQuality, unusualExercise, normalizedNotes)
        return DailyContext(
            date = date,
            stressLevel = stressLevel,
            sleepQuality = sleepQuality,
            unusualExercise = unusualExercise,
            notes = normalizedNotes,
            createdAt = createdAt,
            updatedAt = now,
        )
    }

    companion object {
        fun restore(
            date: LocalDate,
            stressLevel: Int?,
            sleepQuality: SleepQuality?,
            unusualExercise: Boolean?,
            notes: String?,
            createdAt: Instant,
            updatedAt: Instant,
        ): DailyContext {
            validateStressLevel(stressLevel)
            val normalizedNotes = normalizeNotes(notes)
            ensureNotEmpty(stressLevel, sleepQuality, unusualExercise, normalizedNotes)
            return DailyContext(
                date = date,
                stressLevel = stressLevel,
                sleepQuality = sleepQuality,
                unusualExercise = unusualExercise,
                notes = normalizedNotes,
                createdAt = createdAt,
                updatedAt = updatedAt,
            )
        }

        fun first(
            date: LocalDate,
            now: Instant,
            stressLevel: Int? = null,
            sleepQuality: SleepQuality? = null,
            unusualExercise: Boolean? = null,
            notes: String? = null,
        ): DailyContext {
            validateStressLevel(stressLevel)
            val normalizedNotes = normalizeNotes(notes)
            ensureNotEmpty(stressLevel, sleepQuality, unusualExercise, normalizedNotes)
            return DailyContext(
                date = date,
                stressLevel = stressLevel,
                sleepQuality = sleepQuality,
                unusualExercise = unusualExercise,
                notes = normalizedNotes,
                createdAt = now,
                updatedAt = now,
            )
        }

        private fun validateStressLevel(level: Int?) {
            if (level != null && level !in 1..5) {
                throw InvalidDailyContext("stressLevel", "must be between 1 and 5")
            }
        }

        private fun ensureNotEmpty(
            stressLevel: Int?,
            sleepQuality: SleepQuality?,
            unusualExercise: Boolean?,
            notes: String?,
        ) {
            if (stressLevel == null && sleepQuality == null && unusualExercise == null && notes == null) {
                throw InvalidDailyContext("context", "at least one field must be set")
            }
        }

        private fun normalizeNotes(notes: String?): String? {
            val trimmed = notes?.trim()
            if (trimmed.isNullOrEmpty()) return null
            if (trimmed.length > 2000) {
                throw InvalidDailyContext("notes", "must be at most 2000 characters")
            }
            return trimmed
        }
    }
}
