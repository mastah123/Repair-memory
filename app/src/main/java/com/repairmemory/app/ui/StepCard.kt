package com.repairmemory.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repairmemory.app.decodeMarks
import com.repairmemory.app.data.PhotoStore
import com.repairmemory.app.data.StepWithPhotos

@Composable
fun StepCard(
    number: Int, item: StepWithPhotos, store: PhotoStore, rebuilding: Boolean,
    recording: Boolean, playing: Boolean, onOpenPhoto: (Long) -> Unit,
    onRecord: () -> Unit, onRebuild: () -> Unit, onPlay: () -> Unit, onRemoveAudio: () -> Unit,
    onDone: (Boolean) -> Unit, onAddPhoto: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Step $number", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (rebuilding) {
                    Text("Done")
                    Checkbox(item.step.done, onDone)
                }
            }
            item.photos.forEach {
                MarkedPhoto(
                    store.file(it.file), decodeMarks(it.marks), "Photo for step $number, open full screen",
                    Modifier.padding(vertical = 4.dp).heightIn(max = 320.dp).clickable { onOpenPhoto(it.id) }
                )
            }
            if (rebuilding) {
                if (item.step.rebuild.isNotEmpty()) {
                    Text("Your rebuild (compare with the photos above)")
                    MarkedPhoto(
                        store.file(item.step.rebuild), emptyList(), "Rebuild photo for step $number",
                        Modifier.heightIn(max = 320.dp)
                    )
                }
                TextButton(onRebuild) {
                    Text(if (item.step.rebuild.isEmpty()) "Photograph rebuild" else "Retake rebuild photo")
                }
            }
            if (item.step.warning) Text("⚠ Tricky step", color = MaterialTheme.colorScheme.error)
            if (item.step.label.isNotEmpty()) Text("Label: ${item.step.label}")
            if (item.step.note.isNotEmpty()) Text(item.step.note)
            Row {
                if (item.step.audio.isNotEmpty()) TextButton(onPlay) { Text(if (playing) "Stop" else "Play voice note") }
                if (!rebuilding) {
                    if (recording || item.step.audio.isEmpty())
                        TextButton(onRecord) { Text(if (recording) "Stop recording" else "Record note") }
                    else TextButton(onRemoveAudio) { Text("Remove voice note") }
                }
            }
            if (!rebuilding) Row {
                TextButton(onAddPhoto) { Text("Add photo") }
                TextButton(onEdit) { Text("Edit") }
                TextButton(onDelete) { Text("Delete") }
            }
        }
    }
}
