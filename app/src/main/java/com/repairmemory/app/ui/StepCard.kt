package com.repairmemory.app.ui

import androidx.compose.material.icons.filled.Schema

import androidx.compose.foundation.BorderStroke

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
    documents: Int, onDocuments: () -> Unit, onLink: () -> Unit, parts: String, onGallery: () -> Unit, isNext: Boolean, onStatus: (Boolean, Boolean) -> Unit,
    onMoveUp: (() -> Unit)?, onMoveDown: (() -> Unit)?, onAddPhoto: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = MaterialTheme.shapes.extraLarge,
        border = if (isNext) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium) {
                    Text(number.toString().padStart(2, '0'), Modifier.padding(horizontal = 13.dp, vertical = 10.dp), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.step.label.ifEmpty { "Step $number" }, style = MaterialTheme.typography.titleMedium)
                    Text(
                        when {
                            !rebuilding -> "STEP $number"
                            item.step.done -> "DONE"
                            item.step.skipped -> "SKIPPED"
                            isNext -> "NEXT UP"
                            else -> "TO DO"
                        }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (documents > 0) IconButton(onDocuments) {
                    Icon(Icons.Default.Schema, "Open documents for step $number",
                        tint = MaterialTheme.colorScheme.primary)
                }
                if (rebuilding && (item.step.done || item.step.skipped)) {
                    TextButton({ onStatus(false, false) }) { Text("Reopen") }
                } else if (item.step.warning) {
                    Icon(Icons.Default.WarningAmber, "Tricky step", tint = MaterialTheme.colorScheme.error)
                }
            }
            // Finished steps collapse so the next one stays in view.
            if (rebuilding && (item.step.done || item.step.skipped)) return@Column
            if (item.photos.isNotEmpty()) {
                item.photos.forEachIndexed { index, photo ->
                    Box {
                        MarkedPhoto(store.file(photo.file), decodeMarks(photo.marks), "Photo ${index + 1} for step $number",
                            Modifier.fillMaxWidth().height(190.dp).clickable { onOpenPhoto(photo.id) })
                        Surface(Modifier.align(Alignment.BottomStart).padding(9.dp), color = MaterialTheme.colorScheme.surface.copy(alpha = .94f), shape = MaterialTheme.shapes.small) {
                            Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(13.dp))
                                Text("Photo ${index + 1}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            } else if (!rebuilding) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.AddPhotoAlternate, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("No photos attached yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (rebuilding && item.step.rebuild.isNotEmpty()) {
                Text("REASSEMBLY REFERENCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                MarkedPhoto(store.file(item.step.rebuild), emptyList(), "Reassembly photo for step $number", Modifier.fillMaxWidth().height(190.dp))
            }
            if (item.step.warning) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.WarningAmber, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Text("Take extra care with this step", color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            if (parts.isNotEmpty()) Text("Removed here: $parts", style = MaterialTheme.typography.bodyMedium)
            if (item.step.note.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("REPAIR NOTE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(item.step.note, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (item.step.audio.isNotEmpty() || (!rebuilding && recording)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (item.step.audio.isNotEmpty()) OutlinedButton(onPlay) { Icon(if (playing) Icons.Default.Stop else Icons.Default.PlayArrow, null); Spacer(Modifier.width(5.dp)); Text(if (playing) "Stop audio" else "Play voice note") }
                    if (!rebuilding && recording) TextButton(onRecord) { Icon(Icons.Default.Stop, null); Text("Stop recording") }
                    else if (!rebuilding && item.step.audio.isNotEmpty()) TextButton(onRemoveAudio) { Icon(Icons.Default.DeleteOutline, null); Text("Remove") }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (rebuilding) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button({ onStatus(true, false) }, Modifier.weight(1f)) { Text("Mark done") }
                    OutlinedButton({ onStatus(false, true) }) { Text("Skip") }
                }
                OutlinedButton(onRebuild, Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PhotoCamera, null); Spacer(Modifier.width(8.dp)); Text(if (item.step.rebuild.isEmpty()) "Add completion photo" else "Retake completion photo")
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    StepAction(Icons.Default.AddPhotoAlternate, "Photo", onAddPhoto, Modifier.weight(1f))
                    StepAction(if (recording) Icons.Default.Stop else Icons.Default.Mic, if (recording) "Stop" else "Voice", onRecord, Modifier.weight(1f))
                    OverflowMenu("Options for step $number", listOf(
                        MenuAction("Edit details", run = onEdit),
                        MenuAction("Add from gallery", run = onGallery),
                        MenuAction("Link document", run = onLink),
                        MenuAction("Move earlier", onMoveUp != null) { onMoveUp?.invoke() },
                        MenuAction("Move later", onMoveDown != null) { onMoveDown?.invoke() },
                        MenuAction("Delete step", run = onDelete)
                    ))
                }
            }
        }
    }
}

@Composable
private fun StepAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, modifier: Modifier, destructive: Boolean = false) {
    val tint = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 5.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1,
                color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        }
    }
}
