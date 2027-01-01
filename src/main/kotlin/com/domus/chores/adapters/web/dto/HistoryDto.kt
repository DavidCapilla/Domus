package com.domus.chores.adapters.web.dto

import com.domus.chores.adapters.web.HouseholdMembersView
import com.domus.chores.core.Chore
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
    val actorId: String?,
    val actor: HouseholdMemberDto?,
    val description: String,
) {
    @get:JsonIgnore
    val occurredAtDisplay: String = DISPLAY_FORMAT.format(occurredAt)

    companion object {
        private val DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneOffset.UTC)
        private val DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy")

        /** Expects events newest first; each description compares against the next, older event. */
        fun fromDomain(
            events: List<HistoryEvent>,
            householdMembers: HouseholdMembersView,
        ): List<HistoryEventResponse> =
            events.mapIndexed { index, event ->
                fromDomain(event, events.getOrNull(index + 1)?.snapshot, householdMembers)
            }

        private fun fromDomain(
            event: HistoryEvent,
            previous: Chore?,
            householdMembers: HouseholdMembersView,
        ) = HistoryEventResponse(
            eventId = event.eventId.toString(),
            choreId = event.choreId.toString(),
            type = event.type,
            occurredAt = event.occurredAt,
            snapshot =
                HistorySnapshotResponse(
                    name = event.snapshot.name.value,
                    dueDate = event.snapshot.dueDate,
                    schedule = event.snapshot.schedule.toDto(),
                    area = event.snapshot.area.toDto(),
                    assigneeId = event.snapshot.assigneeId,
                    assignee = event.snapshot.assigneeId?.let(householdMembers::byId),
                    autoRotate = event.snapshot.autoRotate,
                ),
            outcome = event.outcome,
            actorId = event.actorId,
            actor = event.actorId?.let(householdMembers::byId),
            description = withActor(describe(event, previous, householdMembers), event.actorId, householdMembers),
        )

        private fun withActor(
            description: String,
            actorId: String?,
            householdMembers: HouseholdMembersView,
        ): String {
            if (actorId == null) return description
            val label = householdMembers.byId(actorId)?.displayName ?: actorId
            return "$description · by $label"
        }

        private fun describe(
            event: HistoryEvent,
            previous: Chore?,
            householdMembers: HouseholdMembersView,
        ): String {
            val changes = if (previous == null) emptyList() else changesBetween(previous, event.snapshot, householdMembers)
            return when (event.type) {
                HistoryEventType.CREATED -> {
                    "Initial: due ${date(event.snapshot.dueDate)} · ${assigneeName(event.snapshot, householdMembers)}"
                }

                HistoryEventType.DELETED -> {
                    "Removed"
                }

                HistoryEventType.COMPLETED -> {
                    when (event.outcome) {
                        HistoryOutcome.FINISHED -> {
                            "Finished"
                        }

                        HistoryOutcome.CONTINUED -> {
                            (
                                listOf("Continued") +
                                    changes.ifEmpty {
                                        listOf(snapshotSummary(event.snapshot, householdMembers))
                                    }
                            ).joinToString(" · ")
                        }

                        null -> {
                            "Completed"
                        }
                    }
                }

                HistoryEventType.UPDATED -> {
                    changes
                        .ifEmpty {
                            listOf("State: ${snapshotSummary(event.snapshot, householdMembers)}")
                        }.joinToString(" · ")
                }
            }
        }

        private fun changesBetween(
            previous: Chore,
            current: Chore,
            householdMembers: HouseholdMembersView,
        ): List<String> =
            buildList {
                if (previous.name != current.name) add("Name: ${previous.name.value} → ${current.name.value}")
                if (previous.dueDate != current.dueDate) {
                    add("Due: ${date(previous.dueDate)} → ${date(current.dueDate)}")
                }
                if (previous.schedule != current.schedule) {
                    add("Schedule: ${previous.schedule.toDto().displayName} → ${current.schedule.toDto().displayName}")
                }
                if (previous.area != current.area) {
                    add("Area: ${previous.area.toDto().displayName} → ${current.area.toDto().displayName}")
                }
                if (previous.assigneeId != current.assigneeId) {
                    add("Assignee: ${assigneeName(previous, householdMembers)} → ${assigneeName(current, householdMembers)}")
                }
                if (previous.autoRotate != current.autoRotate) {
                    add("Auto-rotate: ${onOff(previous.autoRotate)} → ${onOff(current.autoRotate)}")
                }
            }

        private fun date(value: LocalDate): String = DATE_FORMAT.format(value)

        private fun snapshotSummary(
            chore: Chore,
            householdMembers: HouseholdMembersView,
        ): String =
            "due ${date(chore.dueDate)} · ${assigneeName(chore, householdMembers)} · " +
                "${chore.schedule.toDto().displayName} · ${chore.area.toDto().displayName}"

        private fun assigneeName(
            chore: Chore,
            householdMembers: HouseholdMembersView,
        ): String = chore.assigneeId?.let { householdMembers.byId(it)?.displayName ?: it } ?: "Unassigned"

        private fun onOff(value: Boolean): String = if (value) "on" else "off"
    }
}
