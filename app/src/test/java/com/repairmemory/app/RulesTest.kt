package com.repairmemory.app

import org.junit.Assert.*
import org.junit.Test

class RulesTest {
    @Test fun namesAreTrimmedAndBlankRejected() {
        assertEquals("Toaster", cleanName("  Toaster "))
        assertNull(cleanName("   "))
    }
    @Test fun reassemblyIsReversed() = assertEquals(listOf(3, 2, 1), reassemblyOrder(listOf(1, 2, 3)))
}
