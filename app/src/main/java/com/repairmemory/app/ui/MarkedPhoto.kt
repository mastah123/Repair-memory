package com.repairmemory.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.repairmemory.app.Mark
import java.io.File
import kotlin.math.*

/** A photo with its marks drawn on top. The original file is never changed. */
@Composable
fun MarkedPhoto(file: File, marks: List<Mark>, description: String, modifier: Modifier = Modifier) {
    var ratio by remember(file) { mutableFloatStateOf(4f / 3f) }
    Box(Modifier.aspectRatio(ratio).then(modifier)) {
        AsyncImage(
            model = file, contentDescription = description, modifier = Modifier.fillMaxSize(),
            onSuccess = {
                val d = it.result.drawable
                if (d.intrinsicHeight > 0) ratio = d.intrinsicWidth.toFloat() / d.intrinsicHeight
            }
        )
        Canvas(Modifier.fillMaxSize()) {
            val width = 4.dp.toPx()
            marks.forEach { m ->
                val a = Offset(m.x1 * size.width, m.y1 * size.height)
                val b = Offset(m.x2 * size.width, m.y2 * size.height)
                if (m.circle) {
                    val box = Size(abs(b.x - a.x), abs(b.y - a.y))
                    drawOval(Color.Red, Offset(min(a.x, b.x), min(a.y, b.y)), box, style = Stroke(width))
                } else {
                    drawLine(Color.Red, a, b, width, StrokeCap.Round)
                    val angle = atan2(b.y - a.y, b.x - a.x)
                    for (turn in listOf(2.6f, -2.6f)) {
                        val tip = b + Offset(cos(angle + turn), sin(angle + turn)) * 16.dp.toPx()
                        drawLine(Color.Red, b, tip, width, StrokeCap.Round)
                    }
                }
            }
        }
    }
}
