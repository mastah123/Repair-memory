package com.repairmemory.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import com.repairmemory.app.*
import com.repairmemory.app.data.Photo
import java.io.File

private enum class Tool(val title: String) { ZOOM("Zoom"), ARROW("Arrow"), CIRCLE("Circle") }

@Composable
fun PhotoViewer(photo: Photo, file: File, onSave: (Photo) -> Unit, onClose: () -> Unit) {
    var tool by remember { mutableStateOf(Tool.ZOOM) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var draft by remember { mutableStateOf<Mark?>(null) }
    val marks = decodeMarks(photo.marks)
    val current by rememberUpdatedState(photo)
    BackHandler(onBack = onClose)

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding()) {
            Row {
                TextButton(onClose) { Text("Close") }
                Spacer(Modifier.weight(1f))
                TextButton({ zoom = 1f; pan = Offset.Zero }) { Text("Fit") }
                TextButton(
                    { onSave(photo.copy(marks = encodeMarks(marks.dropLast(1)))) },
                    enabled = marks.isNotEmpty()
                ) { Text("Undo mark") }
            }
            Box(
                Modifier.weight(1f).fillMaxWidth().clipToBounds().pointerInput(tool) {
                    if (tool == Tool.ZOOM) detectTransformGestures { _, drag, scale, _ ->
                        zoom = (zoom * scale).coerceIn(1f, 6f)
                        pan = if (zoom == 1f) Offset.Zero else pan + drag
                    }
                },
                contentAlignment = Alignment.Center
            ) {
                MarkedPhoto(
                    file, marks + listOfNotNull(draft), "Full-screen photo",
                    Modifier.graphicsLayer(scaleX = zoom, scaleY = zoom, translationX = pan.x, translationY = pan.y)
                        .pointerInput(tool) {
                            if (tool != Tool.ZOOM) detectDragGestures(
                                onDragStart = {
                                    val x = it.x / size.width
                                    val y = it.y / size.height
                                    draft = Mark(tool == Tool.CIRCLE, x, y, x, y)
                                },
                                onDragEnd = {
                                    draft?.let {
                                        onSave(current.copy(marks = encodeMarks(decodeMarks(current.marks) + it)))
                                    }
                                    draft = null
                                },
                                onDragCancel = { draft = null }
                            ) { change, _ ->
                                draft = draft?.copy(
                                    x2 = (change.position.x / size.width).coerceIn(0f, 1f),
                                    y2 = (change.position.y / size.height).coerceIn(0f, 1f)
                                )
                            }
                        }
                )
            }
            Row(Modifier.align(Alignment.CenterHorizontally)) {
                Tool.entries.forEach {
                    FilterChip(tool == it, { tool = it }, { Text(it.title) })
                    Spacer(Modifier.size(androidx.compose.ui.unit.Dp(8f)))
                }
            }
        }
    }
}
