package com.repairmemory.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.repairmemory.app.*
import com.repairmemory.app.data.Photo
import java.io.File

private enum class Tool(val title: String) { ZOOM("Pan / zoom"), ARROW("Arrow"), CIRCLE("Circle") }

@Composable
fun PhotoViewer(photo: Photo, file: File, onSave: (Photo) -> Unit, onClose: () -> Unit) {
    var tool by remember { mutableStateOf(Tool.ZOOM) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var draft by remember { mutableStateOf<Mark?>(null) }
    val marks = decodeMarks(photo.marks)
    val current by rememberUpdatedState(photo)
    BackHandler(onBack = onClose)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClose) { Icon(Icons.Default.Close, "Close photo") }
                Column(Modifier.weight(1f)) {
                    Text("Photo editor", style = MaterialTheme.typography.titleMedium)
                    Text("Annotate important areas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton({ zoom = 1f; pan = Offset.Zero }) { Icon(Icons.Default.FitScreen, "Fit photo") }
                IconButton({ onSave(photo.copy(marks = encodeMarks(marks.dropLast(1)))) }, enabled = marks.isNotEmpty()) { Icon(Icons.Default.Undo, "Undo last mark") }
            }
            HorizontalDivider()
            Box(
                Modifier.weight(1f).fillMaxWidth().padding(vertical = 10.dp).clipToBounds().pointerInput(tool) {
                    if (tool == Tool.ZOOM) detectTransformGestures { _, drag, scale, _ ->
                        zoom = (zoom * scale).coerceIn(1f, 6f)
                        pan = if (zoom == 1f) Offset.Zero else pan + drag
                    }
                }, contentAlignment = Alignment.Center
            ) {
                MarkedPhoto(file, marks + listOfNotNull(draft), "Full-screen photo", Modifier.graphicsLayer(scaleX = zoom, scaleY = zoom, translationX = pan.x, translationY = pan.y).pointerInput(tool) {
                    if (tool != Tool.ZOOM) detectDragGestures(
                        onDragStart = { draft = Mark(tool == Tool.CIRCLE, it.x / size.width, it.y / size.height, it.x / size.width, it.y / size.height) },
                        onDragEnd = { draft?.let { onSave(current.copy(marks = encodeMarks(decodeMarks(current.marks) + it))) }; draft = null },
                        onDragCancel = { draft = null }
                    ) { change, _ -> draft = draft?.copy(x2 = (change.position.x / size.width).coerceIn(0f, 1f), y2 = (change.position.y / size.height).coerceIn(0f, 1f)) }
                })
            }
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Tool.entries.forEach { item ->
                        FilterChip(selected = tool == item, onClick = { tool = item }, label = { Text(item.title) },
                            leadingIcon = { Icon(when (item) { Tool.ZOOM -> Icons.Default.ZoomIn; Tool.ARROW -> Icons.Default.ArrowOutward; Tool.CIRCLE -> Icons.Default.Circle }, null, Modifier.size(17.dp)) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
