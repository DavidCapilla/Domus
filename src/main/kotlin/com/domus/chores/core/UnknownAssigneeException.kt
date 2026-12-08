package com.domus.chores.core

class UnknownAssigneeException(
    val assigneeId: String,
) : RuntimeException("Unknown assignee: $assigneeId")
