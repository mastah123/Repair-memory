package com.repairmemory.app.data

import androidx.room.*

@Entity
data class Repair(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String)

@Entity(
    foreignKeys = [ForeignKey(Repair::class, ["id"], ["repairId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("repairId")]
)
data class Step(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val repairId: Long,
    val note: String = "",
    val label: String = "",
    val done: Boolean = false
)

@Entity(
    foreignKeys = [ForeignKey(Step::class, ["id"], ["stepId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("stepId")]
)
data class Photo(@PrimaryKey(autoGenerate = true) val id: Long = 0, val stepId: Long, val file: String)

data class StepWithPhotos(
    @Embedded val step: Step,
    @Relation(parentColumn = "id", entityColumn = "stepId") val photos: List<Photo>
)
