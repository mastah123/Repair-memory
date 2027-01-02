package com.repairmemory.app

import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    @Test fun namesAreTrimmedAndBlankRejected() {
        assertEquals("Toaster", cleanName("  Toaster "))
        assertNull(cleanName("   "))
    }
    @Test fun marksSurviveSaving() {
        val marks = listOf(
            Mark(MarkKind.CIRCLE, 0.1f, 0.2f, 0.3f, 0.4f),
            Mark(MarkKind.TEXT, 0f, 0f, text = "a,b; c")
        )
        assertEquals(marks, decodeMarks(encodeMarks(marks)))
        assertTrue(decodeMarks("").isEmpty())
    }
    @Test fun unsafeBackupEntriesAreRejected() {
        assertTrue(isMediaEntry("media/ab-12.jpg"))
        assertFalse(isMediaEntry("media/../x.jpg"))
    }
    @Test fun reassemblyIsReversed() = assertEquals(listOf(3, 2, 1), reassemblyOrder(listOf(1, 2, 3)))
}
