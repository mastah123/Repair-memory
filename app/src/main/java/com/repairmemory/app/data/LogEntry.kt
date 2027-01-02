package com.repairmemory.app.data

import androidx.room.*

/** A diagnostic finding, measurement or repair action. */
@Entity(
    foreignKeys = [ForeignKey(Repair::class, ["id"], ["repairId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("repairId")]
)
data class LogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val repairId: Long,
    val kind: String,
    val category: String,
    val title: String = "",
    val details: String = "",
    val expected: String = "",
    val actual: String = "",
    val unit: String = "",
    val component: String = "",
    val location: String = "",
    val linkId: Long = 0,
    /** Photo file names separated by semicolons. */
    val photos: String = "",
    val time: Long = System.currentTimeMillis()
) {
    val photoList get() = photos.split(";").filter(String::isNotEmpty)
}
