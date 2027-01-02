package com.repairmemory.app.data

val statuses = listOf("In progress", "On hold", "Completed", "Unsuccessful", "Archived")

/** Keeps the completion date and the older done flag in step with the status. */
fun Repair.withStatus(value: String): Repair {
    if (value == status) return this
    val finished = value == "Completed" || value == "Unsuccessful"
    return copy(
        status = value, done = value == "Completed",
        completed = if (finished) System.currentTimeMillis() else if (value == "Archived") completed else 0
    )
}
