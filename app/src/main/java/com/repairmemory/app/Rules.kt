package com.repairmemory.app

/** Returns the trimmed name, or null if it is blank. */
fun cleanName(input: String): String? = input.trim().ifEmpty { null }

/** Reassembly runs teardown steps backwards. */
fun <T> reassemblyOrder(steps: List<T>): List<T> = steps.asReversed()
