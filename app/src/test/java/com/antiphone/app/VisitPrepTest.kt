package com.antiphone.app

import com.antiphone.app.domain.model.EntryReminder
import com.antiphone.app.domain.model.VisitPrep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VisitPrepTest {
    @Test
    fun recurringItemsUncheckOnVisit() {
        val items = listOf(
            EntryReminder(id = 1, title = "Water", everyVisit = true, done = true),
            EntryReminder(id = 2, title = "Call dentist", everyVisit = false, done = true),
        )
        val reset = VisitPrep.resetForVisit(items)
        assertFalse(reset[0].done)
        assertTrue(reset[1].done)
    }

    @Test
    fun pendingSkipsDisabledAndDone() {
        val items = listOf(
            EntryReminder(id = 1, title = "Water", enabled = true, done = false),
            EntryReminder(id = 2, title = "Old", enabled = false, done = false),
            EntryReminder(id = 3, title = "Done once", enabled = true, done = true),
        )
        val pending = VisitPrep.pending(items)
        assertEquals(listOf("Water"), pending.map { it.title })
    }
}
