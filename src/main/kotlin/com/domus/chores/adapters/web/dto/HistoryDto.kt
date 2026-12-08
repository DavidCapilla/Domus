package com.domus.chores.adapters.web.dto

import com.domus.chores.adapters.web.HouseholdMembersView
import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryEventType
import com.domus.chores.core.HistoryOutcome
import com.fasterxml.jackson.annotation.JsonIgnore
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class HistorySnapshotResponse(
    val name: String,
    val dueDate: LocalDate,
    val schedule: ScheduleDto,
    val area: AreaDto,
    val assigneeId: String?,
    val assignee: HouseholdMemberDto?,
    val autoRotate: Boolean,
)

data class HistoryEventResponse(
    val eventId: String,
    val choreId: String,
    val type: HistoryEventType,
    val occurredAt: Instant,
    val snapshot: HistorySnapshotResponse,
    val outcome: HistoryOutcome?,
) {
    @get:JsonIgnore
    val occurredAtDisplay: String = DISPLAY_FORMAT.format(occurredAt)

    companion object {
        private val DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneOffset.UTC)

        fun fromDomain(event: HistoryEvent, householdMembers: HouseholdMembersView) = HistoryEventResponse(
            eventId = event.eventId.toString(),
            choreId = event.choreId.toString(),
            type = event.type,
            occurredAt = event.occurredAt,
            snapshot = HistorySnapshotResponse(
                name = event.snapshot.name.value,
                dueDate = event.snapshot.dueDate,
                schedule = event.snapshot.schedule.toDto(),
                area = event.snapshot.area.toDto(),
                assigneeId = event.snapshot.assigneeId,
                assignee = event.snapshot.assigneeId?.let(householdMembers::byId),
                autoRotate = event.snapshot.autoRotate,
            ),
            outcome = event.outcome,
        )
    }
}
