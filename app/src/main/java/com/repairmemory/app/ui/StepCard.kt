package com.repairmemory.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.repairmemory.app.data.PhotoStore
import com.repairmemory.app.data.StepWithPhotos

@Composable
fun StepCard(
    number: Int, item: StepWithPhotos, store: PhotoStore, rebuilding: Boolean,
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
                AsyncImage(
                    model = store.file(it.file), contentDescription = "Photo for step $number",
                    modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp).padding(vertical = 4.dp),
                    contentScale = ContentScale.Fit
                )
            }
            if (item.step.label.isNotEmpty()) Text("Label: ${item.step.label}")
            if (item.step.note.isNotEmpty()) Text(item.step.note)
            if (!rebuilding) Row {
                TextButton(onAddPhoto) { Text("Add photo") }
                TextButton(onEdit) { Text("Edit") }
                TextButton(onDelete) { Text("Delete") }
            }
        }
    }
}
