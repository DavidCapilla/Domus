package com.domus.stool.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class StoolFormTest {

    @Test
    fun `sort order follows declaration order and is unique`() {
        assertEquals((1..9).toList(), StoolForm.entries.map { it.sortOrder })
    }

    @Test
    fun `extension points map between standard Bristol values`() {
        assertEquals(4.5, StoolForm.FORMED_BUT_SOFT.bristolEquivalent)
        assertEquals(5.5, StoolForm.SEMI_FORMED_MUSHY.bristolEquivalent)
    }

    @Test
    fun `labels are presentation ready`() {
        assertEquals("Formed but softer than normal", StoolForm.FORMED_BUT_SOFT.label)
        assertEquals("Liquid", StoolForm.LIQUID.label)
    }
}
