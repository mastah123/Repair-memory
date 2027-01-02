package com.repairmemory.app.data

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.repairmemory.app.Mark
import com.repairmemory.app.MarkKind
import kotlin.math.*

/** Draws marks over a photo at the given bounds. Shared by the screen and the PDF. */
fun drawMarks(c: Canvas, marks: List<Mark>, at: RectF, unit: Float) {
    val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 3 * unit
        strokeCap = Paint.Cap.ROUND
    }
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 12 * unit }
    var screw = 0
    marks.forEach { m ->
        val x1 = at.left + m.x1 * at.width()
        val y1 = at.top + m.y1 * at.height()
        val x2 = at.left + m.x2 * at.width()
        val y2 = at.top + m.y2 * at.height()
        val box = RectF(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2))
        when (m.kind) {
            MarkKind.CIRCLE -> c.drawOval(box, line)
            MarkKind.HIGHLIGHT -> c.drawRect(box, fill.apply { color = 0x66FFEB3B })
            MarkKind.ARROW -> {
                c.drawLine(x1, y1, x2, y2, line)
                val angle = atan2(y2 - y1, x2 - x1)
                for (turn in listOf(2.6f, -2.6f)) {
                    c.drawLine(x2, y2, x2 + cos(angle + turn) * 12 * unit, y2 + sin(angle + turn) * 12 * unit, line)
                }
            }
            MarkKind.TEXT -> {
                val back = RectF(x1, y1 - 16 * unit, x1 + ink.measureText(m.text) + 8 * unit, y1 + 4 * unit)
                c.drawRect(back, fill.apply { color = 0xCC000000.toInt() })
                c.drawText(m.text, x1 + 4 * unit, y1 - 2 * unit, ink)
            }
            MarkKind.SCREW -> {
                c.drawCircle(x1, y1, 10 * unit, fill.apply { color = Color.RED })
                val number = (++screw).toString()
                c.drawText(number, x1 - ink.measureText(number) / 2, y1 + 4 * unit, ink)
            }
        }
    }
}
