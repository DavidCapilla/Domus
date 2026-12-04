package com.domus.chores.core

import com.domus.chores.david
import com.domus.chores.partner
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class AssigneeRotationTest {

    private val members = listOf(david, partner)

    @Test
    fun `unassigned rotates to the first member`() {
        assertEquals(david, nextAssignee(null, members))
    }

    @Test
    fun `assigned rotates to the next member`() {
        assertEquals(partner, nextAssignee("david", members))
    }

    @Test
    fun `last member wraps around to the first`() {
        assertEquals(david, nextAssignee("partner", members))
    }

    @Test
    fun `unknown assignee rotates to the first member`() {
        assertEquals(david, nextAssignee("unknown", members))
    }

    @Test
    fun `empty household returns null`() {
        assertNull(nextAssignee("david", emptyList()))
    }
}
