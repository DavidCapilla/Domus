package com.domus.chores.adapters.persistence

import com.domus.chores.core.Area
import com.domus.chores.core.ChoreName
import com.domus.chores.core.Schedule
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import java.util.UUID

class CsvChoreRepositoryTest {
    @TempDir
    lateinit var tempDir: Path

    private fun repository() = CsvChoreRepository(tempDir.resolve("chores.csv"))

    @Test
    fun `returns empty results when the file does not exist`() {
        assertTrue(repository().findAll().isEmpty())
        assertNull(repository().findById(UUID.randomUUID()))
    }

    @Test
    fun `round-trips the full chore model`() {
        val repository = repository()
        val chore =
            createChore(
                name = "Water plants",
                dueDate = LocalDate.parse("2026-06-12"),
                schedule = Schedule.EveryNDays(3),
                area = Area.EXTERIOR,
                assigneeId = "partner",
                autoRotate = true,
            )

        assertTrue(repository.save(chore))

        assertEquals(chore, repository.findById(chore.id))
    }

    @Test
    fun `reads a legacy row without assignee and autoRotate columns`() {
        val repository = repository()
        val id = UUID.randomUUID()
        Files.writeString(
            tempDir.resolve("chores.csv"),
            "id,name,dueDate,scheduleType,area\n" +
                "$id,Clean kitchen,2026-06-20,one_time,KITCHEN\n",
        )

        val chore = repository.findById(id)!!

        assertEquals(ChoreName.of("Clean kitchen"), chore.name)
        assertEquals(LocalDate.parse("2026-06-20"), chore.dueDate)
        assertEquals(Schedule.OneTime, chore.schedule)
        assertEquals(Area.KITCHEN, chore.area)
        assertNull(chore.assigneeId)
        assertFalse(chore.autoRotate)
    }
}
