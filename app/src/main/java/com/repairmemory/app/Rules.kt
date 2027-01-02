package com.repairmemory.app

/** Returns the trimmed name, or null if it is blank. */
fun cleanName(input: String): String? = input.trim().ifEmpty { null }

/** Reassembly runs teardown steps backwards. */
fun <T> reassemblyOrder(steps: List<T>): List<T> = steps.asReversed()

/** Accepts only plain media file names, so a backup can't write outside the media folder. */
fun isMediaEntry(name: String) = Regex("media/[A-Za-z0-9-]+\\.[a-z0-9]{1,8}").matches(name)
