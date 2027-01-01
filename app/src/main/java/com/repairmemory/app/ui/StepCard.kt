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
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("${number.toString().padStart(2, '0')}", Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Step $number", style = MaterialTheme.typography.titleMedium)
                    Text(if (rebuilding) "Reassembly" else "Disassembly", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (rebuilding) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Done", style = MaterialTheme.typography.labelMedium)
                        Checkbox(checked = item.step.done, onCheckedChange = onDone)
                    }
                }
            }

            if (item.photos.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.photos.forEachIndexed { index, photo ->
                        Box {
                            MarkedPhoto(
                                store.file(photo.file), decodeMarks(photo.marks), "Photo ${index + 1} for step $number",
                                Modifier.fillMaxWidth().heightIn(max = 280.dp).clickable { onOpenPhoto(photo.id) }
                            )
                            Surface(
                                Modifier.align(Alignment.BottomStart).padding(8.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = .9f),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text("Photo ${index + 1}", Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            } else if (!rebuilding) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.large) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("No photos attached yet", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (rebuilding && item.step.rebuild.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your reassembly photo", style = MaterialTheme.typography.titleSmall)
                    MarkedPhoto(store.file(item.step.rebuild), emptyList(), "Reassembly photo for step $number",
                        Modifier.fillMaxWidth().heightIn(max = 280.dp))
                }
            }
            if (item.step.warning) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
                    Text("⚠  Tricky step — take extra care", Modifier.fillMaxWidth().padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.labelLarge)
                }
            }
            if (item.step.label.isNotEmpty()) {
                Text("PART / LABEL   ${item.step.label}", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
            }
            if (item.step.note.isNotEmpty()) Text(item.step.note, style = MaterialTheme.typography.bodyMedium)

            if (item.step.audio.isNotEmpty() || (!rebuilding && recording)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (item.step.audio.isNotEmpty()) TextButton(onPlay) { Text(if (playing) "Stop voice note" else "Play voice note") }
                    if (!rebuilding) {
                        if (recording) TextButton(onRecord) { Text("Stop recording") }
                        else if (item.step.audio.isNotEmpty()) TextButton(onRemoveAudio) { Text("Remove voice note") }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (rebuilding) {
                OutlinedButton(onRebuild, Modifier.fillMaxWidth()) {
                    Text(if (item.step.rebuild.isEmpty()) "Photograph completed step" else "Retake reassembly photo")
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onAddPhoto, modifier = Modifier.weight(1f)) { Text("+ Photo") }
                    if (recording || item.step.audio.isEmpty()) TextButton(onRecord, modifier = Modifier.weight(1f)) { Text(if (recording) "Stop note" else "Voice note") }
                    TextButton(onEdit, modifier = Modifier.weight(1f)) { Text("Edit") }
                    TextButton(onDelete, modifier = Modifier.weight(1f)) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}
