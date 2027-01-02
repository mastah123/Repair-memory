package com.repairmemory.app.ui

import android.graphics.RectF
import androidx.compose.ui.graphics.nativeCanvas
import com.repairmemory.app.data.drawMarks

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
            drawMarks(drawContext.canvas.nativeCanvas, marks, RectF(0f, 0f, size.width, size.height), 1.dp.toPx())
        }
    }
}
