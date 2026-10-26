package com.domus.stool.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate

class DailyContextTest {

    private val date = LocalDate.of(2026, 6, 8)
    private val now: Instant = Instant.parse("2026-06-08T10:00:00Z")

    @Test
    fun `first rejects an all-null context`() {
        val ex = assertThrows(InvalidDailyContext::class.java) {
            DailyContext.first(date, now)
        }
        assertEquals("context", ex.field)
    }

    @Test
    fun `first accepts a false boolean as a recorded field`() {
        val context = DailyContext.first(date, now, unusualExercise = false)
        assertEquals(false, context.unusualExercise)
    }

    @Test
    fun `first rejects stress levels outside 1 to 5`() {
        assertEquals("stressLevel", assertThrows(InvalidDailyContext::class.java) {
            DailyContext.first(date, now, stressLevel = 0)
        }.field)
        assertEquals("stressLevel", assertThrows(InvalidDailyContext::class.java) {
            DailyContext.first(date, now, stressLevel = 6)
        }.field)
    }

    @Test
    fun `first normalizes notes and accepts notes as the only field`() {
        val context = DailyContext.first(date, now, notes = "  bloated  ")
        assertEquals("bloated", context.notes)
        assertEquals(now, context.createdAt)
        assertEquals(now, context.updatedAt)
    }

    @Test
    fun `first rejects notes longer than 2000 characters`() {
        assertThrows(InvalidDailyContext::class.java) {
            DailyContext.first(date, now, notes = "a".repeat(2001))
        }
    }

    @Test
    fun `withStressLevel updates the field and timestamp but preserves the rest`() {
        val original = DailyContext.first(
            date,
            now,
            sleepQuality = SleepQuality.GOOD,
            notes = "ok",
        )
        val later = now.plusSeconds(60)

        val updated = original.withStressLevel(4, later)

        assertEquals(4, updated.stressLevel)
        assertEquals(SleepQuality.GOOD, updated.sleepQuality)
        assertEquals("ok", updated.notes)
        assertEquals(original.createdAt, updated.createdAt)
        assertEquals(later, updated.updatedAt)
    }

    @Test
    fun `withStressLevel validates the range`() {
        val original = DailyContext.first(date, now, notes = "ok")
        assertThrows(InvalidDailyContext::class.java) {
            original.withStressLevel(9, now)
        }
    }

    @Test
    fun `withSleepQuality updates the field`() {
        val original = DailyContext.first(date, now, stressLevel = 2)
        val updated = original.withSleepQuality(SleepQuality.POOR, now.plusSeconds(1))

        assertEquals(SleepQuality.POOR, updated.sleepQuality)
        assertEquals(2, updated.stressLevel)
    }

    @Test
    fun `withUnusualExercise preserves an explicit false`() {
        val original = DailyContext.first(date, now, stressLevel = 2)
        val updated = original.withUnusualExercise(false, now.plusSeconds(1))

        assertEquals(false, updated.unusualExercise)
        assertEquals(2, updated.stressLevel)
    }

    @Test
    fun `withNotes clears notes when another field remains`() {
        val original = DailyContext.first(date, now, stressLevel = 2, notes = "ok")
        val updated = original.withNotes(null, now.plusSeconds(1))

        assertNull(updated.notes)
        assertEquals(2, updated.stressLevel)
    }

    @Test
    fun `withNotes rejects an update that would leave the context empty`() {
        val original = DailyContext.first(date, now, notes = "only")
        assertThrows(InvalidDailyContext::class.java) {
            original.withNotes("   ", now.plusSeconds(1))
        }
    }

    @Test
    fun `withNotes trims text`() {
        val original = DailyContext.first(date, now, stressLevel = 2)
        val updated = original.withNotes("  much better  ", now.plusSeconds(1))

        assertEquals("much better", updated.notes)
    }
}
