package com.repairmemory.app.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.repairmemory.app.MarkKind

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

private enum class Tool(val title: String) { ZOOM("Pan / zoom"), ARROW("Arrow"), CIRCLE("Circle"),
    HIGHLIGHT("Highlight"), TEXT("Text"), SCREW("Screw");

    val kind get() = MarkKind.entries.firstOrNull { it.name == name }
    val taps get() = this == TEXT || this == SCREW
}

@Composable
fun PhotoViewer(photo: Photo, file: File, onSave: (Photo) -> Unit, onClose: () -> Unit) {
    var tool by remember { mutableStateOf(Tool.ZOOM) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var draft by remember { mutableStateOf<Mark?>(null) }
    val marks = decodeMarks(photo.marks)
    val current by rememberUpdatedState(photo)
    var textAt by remember { mutableStateOf<Offset?>(null) }
    fun add(mark: Mark) = onSave(current.copy(marks = encodeMarks(decodeMarks(current.marks) + mark)))
    textAt?.let { at ->
        NameDialog("Text label", "", { textAt = null }) { add(Mark(MarkKind.TEXT, at.x, at.y, text = it)) }
    }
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
                    val kind = tool.kind ?: return@pointerInput
                    if (tool.taps) detectTapGestures {
                        val at = Offset(it.x / size.width, it.y / size.height)
                        if (tool == Tool.TEXT) textAt = at else add(Mark(kind, at.x, at.y))
                    } else detectDragGestures(
                        onDragStart = { draft = Mark(kind, it.x / size.width, it.y / size.height) },
                        onDragEnd = { draft?.let { add(it) }; draft = null },
                        onDragCancel = { draft = null }
                    ) { change, _ -> draft = draft?.copy(x2 = (change.position.x / size.width).coerceIn(0f, 1f), y2 = (change.position.y / size.height).coerceIn(0f, 1f)) }
                })
            }
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Tool.entries.forEach { item ->
                        FilterChip(selected = tool == item, onClick = { tool = item }, label = { Text(item.title) },
                            leadingIcon = { Icon(when (item) { Tool.ZOOM -> Icons.Default.ZoomIn; Tool.ARROW -> Icons.Default.ArrowOutward; Tool.CIRCLE -> Icons.Default.Circle; Tool.HIGHLIGHT -> Icons.Default.Highlight; Tool.TEXT -> Icons.Default.TextFields; Tool.SCREW -> Icons.Default.Build }, null, Modifier.size(17.dp)) })
                    }
                }
            }
        }
    }
}
