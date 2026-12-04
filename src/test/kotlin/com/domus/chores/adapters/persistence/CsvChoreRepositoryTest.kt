package com.domus.chores.adapters.persistence

import com.domus.chores.core.ChoreRepository
import com.domus.chores.core.ChoreRepositoryContract
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

class CsvChoreRepositoryTest : ChoreRepositoryContract() {

    @TempDir
    lateinit var tempDir: Path

    private lateinit var repositoryUnderTest: CsvChoreRepository

    override val repository: ChoreRepository
        get() = repositoryUnderTest

    @BeforeEach
    fun setUpRepository() {
        repositoryUnderTest = CsvChoreRepository(tempDir.resolve("chores.csv"))
    }

    @Test
    fun `reads legacy rows without an assignee column`() {
        val id = UUID.randomUUID()
        Files.writeString(
            tempDir.resolve("chores.csv"),
            "id,name,dueDate,scheduleType,area\n" +
                "$id,Clean kitchen,2026-06-20,one_time,KITCHEN\n",
        )

        val chore = repository.findById(id)!!

        assertNull(chore.assigneeId)
        assertEquals(false, chore.autoRotate)
    }
}
