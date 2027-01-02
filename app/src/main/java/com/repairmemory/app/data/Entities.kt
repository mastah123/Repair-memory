package com.repairmemory.app.data

import androidx.room.*

@Entity
data class Repair(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val done: Boolean = false,
    val status: String = "In progress",
    val created: Long = System.currentTimeMillis(),
    val completed: Long = 0,
    val maker: String = "",
    val model: String = "",
    val serial: String = "",
    val category: String = "",
    val initialCondition: String = "",
    val finalCondition: String = ""
)

@Entity(
    foreignKeys = [ForeignKey(Repair::class, ["id"], ["repairId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("repairId")]
)
data class Step(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val repairId: Long,
    val note: String = "",
    val label: String = "",
    val done: Boolean = false,
    val warning: Boolean = false,
    val audio: String = "",
    val rebuild: String = "",
    val position: Int = 0,
    val skipped: Boolean = false
)

@Entity(
    foreignKeys = [ForeignKey(Step::class, ["id"], ["stepId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("stepId")]
)
data class Photo(@PrimaryKey(autoGenerate = true) val id: Long = 0, val stepId: Long, val file: String, val marks: String = "")

data class StepWithPhotos(
    @Embedded val step: Step,
    @Relation(parentColumn = "id", entityColumn = "stepId") val photos: List<Photo>
)

/** A part or tool needed for a repair. */
@Entity(
    foreignKeys = [ForeignKey(Repair::class, ["id"], ["repairId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("repairId")]
)
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val repairId: Long,
    val name: String,
    val tool: Boolean,
    val checked: Boolean = false,
    val screw: Boolean = false,
    val stepId: Long = 0,
    val quantity: Int = 1,
    val details: String = "",
    val state: String = "",
    val notes: String = "",
    val photo: String = "",
    val missing: Boolean = false
)
