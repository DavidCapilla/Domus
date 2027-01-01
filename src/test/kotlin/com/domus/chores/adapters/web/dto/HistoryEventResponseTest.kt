package com.domus.chores.adapters.web.dto

import com.domus.chores.adapters.web.FakeHouseholdMembersView
import com.domus.chores.core.Area
import com.domus.chores.core.Chore
import com.domus.chores.core.ChoreName
import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.domus.chores.core.Schedule
import com.domus.chores.createChore
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class HistoryEventResponseTest {
    private val members = FakeHouseholdMembersView()
    private val base =
        createChore(
            name = "Clean kitchen",
            dueDate = LocalDate.parse("2026-06-09"),
            schedule = Schedule.EveryNDays(7),
            area = Area.KITCHEN,
            assigneeId = "david",
        )

    @Test
    fun `describes the initial state for the oldest event`() {
        val responses =
            HistoryEventResponse.fromDomain(
                listOf(event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base)),
                members,
            )

        assertEquals("Initial: due 09/06/2026 · David", responses.single().description)
    }

    @Test
    fun `describes field changes against the older event`() {
        val events =
            listOf(
                event(HistoryEventType.UPDATED, "2026-06-09T11:00:00Z", base.copy(assigneeId = "partner")),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base),
            )

        val responses = HistoryEventResponse.fromDomain(events, members)

        assertEquals("Assignee: David → Partner", responses[0].description)
    }

    @Test
    fun `describes an unassigned to assigned change`() {
        val events =
            listOf(
                event(HistoryEventType.UPDATED, "2026-06-09T11:00:00Z", base),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base.copy(assigneeId = null)),
            )

        assertEquals("Assignee: Unassigned → David", HistoryEventResponse.fromDomain(events, members)[0].description)
    }

    @Test
    fun `describes a state when the event has no previous event`() {
        val events =
            listOf(
                event(HistoryEventType.UPDATED, "2026-06-09T11:00:00Z", base),
            )

        assertEquals(
            "State: due 09/06/2026 · David · recurrent chore: every 7 days · Kitchen",
            HistoryEventResponse.fromDomain(events, members).single().description,
        )
    }

    @Test
    fun `describes a continued completion without changes using the state`() {
        val events =
            listOf(
                event(HistoryEventType.COMPLETED, "2026-06-09T11:00:00Z", base, HistoryOutcome.CONTINUED),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base),
            )

        assertEquals(
            "Continued · due 09/06/2026 · David · recurrent chore: every 7 days · Kitchen",
            HistoryEventResponse.fromDomain(events, members)[0].description,
        )
    }

    @Test
    fun `describes all changed fields`() {
        val updated =
            base.copy(
                name = ChoreName.of("Clean bathroom"),
                dueDate = LocalDate.parse("2026-06-20"),
                schedule = Schedule.EveryNDays(3),
                area = Area.BATHROOM,
                assigneeId = "partner",
                autoRotate = true,
            )
        val events =
            listOf(
                event(HistoryEventType.UPDATED, "2026-06-09T11:00:00Z", updated),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base),
            )

        val description = HistoryEventResponse.fromDomain(events, members)[0].description

        assertTrue(description.contains("Name: Clean kitchen → Clean bathroom"))
        assertTrue(description.contains("Due: 09/06/2026 → 20/06/2026"))
        assertTrue(description.contains("Schedule: recurrent chore: every 7 days → recurrent chore: every 3 days"))
        assertTrue(description.contains("Area: Kitchen → Bathroom"))
        assertTrue(description.contains("Assignee: David → Partner"))
        assertTrue(description.contains("Auto-rotate: off → on"))
    }

    @Test
    fun `describes a continued completion with the reschedule`() {
        val previous = base.copy(assigneeId = "partner")
        val next = previous.copy(dueDate = LocalDate.parse("2026-06-16"))
        val events =
            listOf(
                event(HistoryEventType.COMPLETED, "2026-06-09T11:00:00Z", next, HistoryOutcome.CONTINUED),
                event(HistoryEventType.UPDATED, "2026-06-09T10:30:00Z", previous),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base),
            )

        val responses = HistoryEventResponse.fromDomain(events, members)

        assertEquals("Continued · Due: 09/06/2026 → 16/06/2026", responses[0].description)
    }

    @Test
    fun `describes removals`() {
        val events =
            listOf(
                event(HistoryEventType.DELETED, "2026-06-09T11:00:00Z", base),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base),
            )

        assertEquals("Removed", HistoryEventResponse.fromDomain(events, members)[0].description)
    }

    @Test
    fun `describes the actor after the event description`() {
        val events =
            listOf(
                event(HistoryEventType.COMPLETED, "2026-06-09T11:00:00Z", base, HistoryOutcome.FINISHED, actorId = "david"),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base),
            )

        val response = HistoryEventResponse.fromDomain(events, members)[0]

        assertEquals("Finished · by David", response.description)
        assertEquals("david", response.actorId)
        assertEquals("David", response.actor?.displayName)
    }

    @Test
    fun `falls back to the actor id when the actor is not configured`() {
        val events =
            listOf(
                event(HistoryEventType.DELETED, "2026-06-09T11:00:00Z", base, actorId = "ghost"),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base),
            )

        val response = HistoryEventResponse.fromDomain(events, members)[0]

        assertEquals("Removed · by ghost", response.description)
        assertEquals("ghost", response.actorId)
        assertEquals(null, response.actor)
    }

    @Test
    fun `omits the actor when the event has none`() {
        val events =
            listOf(
                event(HistoryEventType.DELETED, "2026-06-09T11:00:00Z", base),
                event(HistoryEventType.CREATED, "2026-06-09T10:00:00Z", base),
            )

        val response = HistoryEventResponse.fromDomain(events, members)[0]

        assertEquals("Removed", response.description)
        assertEquals(null, response.actorId)
        assertEquals(null, response.actor)
    }

    private fun event(
        type: HistoryEventType,
        occurredAt: String,
        snapshot: Chore,
        outcome: HistoryOutcome? = null,
        actorId: String? = null,
    ) = HistoryEvent(
        eventId = UUID.randomUUID(),
        type = type,
        occurredAt = Instant.parse(occurredAt),
        snapshot = snapshot,
        outcome = outcome,
        actorId = actorId,
    )
}
