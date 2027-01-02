package com.repairmemory.app.data

import androidx.room.*

/** Links a document entry to a step. One document can serve several steps. */
@Entity(
    primaryKeys = ["stepId", "entryId"],
    foreignKeys = [
        ForeignKey(Step::class, ["id"], ["stepId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(LogEntry::class, ["id"], ["entryId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("entryId")]
)
data class StepDocument(val stepId: Long, val entryId: Long)
