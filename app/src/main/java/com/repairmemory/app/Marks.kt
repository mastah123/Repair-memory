package com.repairmemory.app

/** An arrow or circle; coordinates are fractions of the photo size. */
data class Mark(val circle: Boolean, val x1: Float, val y1: Float, val x2: Float, val y2: Float)

fun encodeMarks(marks: List<Mark>) =
    marks.joinToString(";") { "${if (it.circle) "C" else "A"},${it.x1},${it.y1},${it.x2},${it.y2}" }

fun decodeMarks(text: String): List<Mark> = text.split(";").mapNotNull { entry ->
    val p = entry.split(",")
    val n = p.drop(1).mapNotNull { it.toFloatOrNull() }
    if (n.size == 4) Mark(p[0] == "C", n[0], n[1], n[2], n[3]) else null
}
