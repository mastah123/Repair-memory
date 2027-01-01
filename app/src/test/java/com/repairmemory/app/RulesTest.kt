package com.repairmemory.app

import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    @Test fun namesAreTrimmedAndBlankRejected() {
        assertEquals("Toaster", cleanName("  Toaster "))
        assertNull(cleanName("   "))
    }
    @Test fun marksSurviveSaving() {
        val marks = listOf(Mark(true, 0.1f, 0.2f, 0.3f, 0.4f), Mark(false, 0f, 0f, 1f, 1f))
        assertEquals(marks, decodeMarks(encodeMarks(marks)))
        assertTrue(decodeMarks("").isEmpty())
    }
    @Test fun unsafeBackupEntriesAreRejected() {
        assertTrue(isMediaEntry("media/ab-12.jpg"))
        assertFalse(isMediaEntry("media/../x.jpg"))
    }
    @Test fun reassemblyIsReversed() = assertEquals(listOf(3, 2, 1), reassemblyOrder(listOf(1, 2, 3)))
}
