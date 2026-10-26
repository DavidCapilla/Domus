package com.domus.stool.application

import com.domus.stool.core.ExposureState
import com.domus.stool.core.Irritant
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

class IrritantExposureUseCasesTest {

    private val repository = InMemoryIrritantExposureRepository()
    private val clock = MutableClock()
    private val record = RecordIrritantExposureUseCase(repository, clock)
    private val remove = RemoveIrritantExposureUseCase(repository)
    private val listForDate = ListIrritantExposuresForDateUseCase(repository)
    private val list = ListIrritantExposuresUseCase(repository)

    private val date = LocalDate.of(2026, 6, 8)

    @Test
    fun `recording creates a stored exposure with the current timestamp`() {
        val view = record.recordIrritantExposure(date, Irritant.DAIRY, ExposureState.PRESENT)

        val stored = repository.findByDateAndIrritant(date, Irritant.DAIRY)!!
        assertEquals("2026-06-08", view.date)
        assertEquals("DAIRY", view.irritant.name)
        assertEquals("Dairy", view.irritant.label)
        assertEquals("PRESENT", view.state)
        assertEquals("Present", view.stateLabel)
        assertEquals(clock.current, stored.recordedAt)
    }

    @Test
    fun `re-recording upserts the same day and irritant`() {
        val first = record.recordIrritantExposure(date, Irritant.DAIRY, ExposureState.PRESENT)
        clock.current = clock.current.plusSeconds(120)
        val second = record.recordIrritantExposure(date, Irritant.DAIRY, ExposureState.ABSENT)

        val stored = repository.findByDateAndIrritant(date, Irritant.DAIRY)!!
        assertEquals(1, repository.all().size)
        assertEquals(ExposureState.ABSENT, stored.state)
        assertEquals(clock.current, stored.recordedAt)
        assertEquals(first.date, second.date)
    }

    @Test
    fun `removing an exposure makes it unknown again and is idempotent`() {
        record.recordIrritantExposure(date, Irritant.DAIRY, ExposureState.ABSENT)

        remove.removeIrritantExposure(date, Irritant.DAIRY)
        remove.removeIrritantExposure(date, Irritant.DAIRY)

        assertNull(repository.findByDateAndIrritant(date, Irritant.DAIRY))
        val dairy = listForDate.listIrritantExposuresForDate(date).single { it.irritant.name == "DAIRY" }
        assertEquals("UNKNOWN", dairy.state)
        assertEquals("Unknown (not recorded)", dairy.stateLabel)
    }

    @Test
    fun `list for a date includes every irritant and synthesizes unknown rows`() {
        record.recordIrritantExposure(date, Irritant.CAFFEINE, ExposureState.PRESENT)
        record.recordIrritantExposure(date, Irritant.DAIRY, ExposureState.ABSENT)

        val views = listForDate.listIrritantExposuresForDate(date)

        assertEquals(Irritant.entries.size, views.size)
        assertEquals(Irritant.entries.map { it.name }, views.map { it.irritant.name })
        assertEquals("PRESENT", views.single { it.irritant.name == "CAFFEINE" }.state)
        assertEquals("ABSENT", views.single { it.irritant.name == "DAIRY" }.state)
        assertEquals("UNKNOWN", views.single { it.irritant.name == "ALCOHOL" }.state)
        assertEquals(
            "Unknown (not recorded)",
            views.single { it.irritant.name == "ALCOHOL" }.stateLabel,
        )
    }

    @Test
    fun `range list returns only stored rows ordered by date and irritant`() {
        record.recordIrritantExposure(date.plusDays(1), Irritant.ALCOHOL, ExposureState.PRESENT)
        record.recordIrritantExposure(date, Irritant.DAIRY, ExposureState.ABSENT)
        record.recordIrritantExposure(date, Irritant.CAFFEINE, ExposureState.PRESENT)
        record.recordIrritantExposure(date.minusDays(1), Irritant.DAIRY, ExposureState.PRESENT)

        val views = list.listIrritantExposures(date, date.plusDays(1))

        assertEquals(3, views.size)
        assertEquals(
            listOf("CAFFEINE", "DAIRY", "ALCOHOL"),
            views.map { it.irritant.name },
        )
        assertTrue(views.all { it.state != "UNKNOWN" })
    }
}
