package com.repairmemory.app

import java.net.URLDecoder
import java.net.URLEncoder

enum class MarkKind(val code: String) { ARROW("A"), CIRCLE("C"), HIGHLIGHT("H"), TEXT("T"), SCREW("S") }

/** A photo annotation; coordinates are fractions of the photo size. */
data class Mark(
    val kind: MarkKind, val x1: Float, val y1: Float, val x2: Float = x1, val y2: Float = y1,
    val text: String = ""
)

fun encodeMarks(marks: List<Mark>) = marks.joinToString(";") {
    "${it.kind.code},${it.x1},${it.y1},${it.x2},${it.y2},${URLEncoder.encode(it.text, "UTF-8")}"
}

/** Also reads the five-field marks saved by earlier versions. */
fun decodeMarks(text: String): List<Mark> = text.split(";").mapNotNull { entry ->
    val p = entry.split(",")
    val kind = MarkKind.entries.firstOrNull { it.code == p[0] }
    val n = p.drop(1).take(4).mapNotNull { it.toFloatOrNull() }
    if (kind == null || n.size != 4) null
    else Mark(kind, n[0], n[1], n[2], n[3], URLDecoder.decode(p.getOrElse(5) { "" }, "UTF-8"))
}
