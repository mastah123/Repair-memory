package com.repairmemory.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repairmemory.app.cleanName

@Composable
fun NameDialog(title: String, initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Build, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(title) },
        text = { OutlinedTextField(text, { text = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Repair name") }, singleLine = true, leadingIcon = { Icon(Icons.Default.Edit, null) }) },
        confirmButton = { Button(enabled = cleanName(text) != null, onClick = { cleanName(text)?.let(onSave); onDismiss() }) { Icon(Icons.Default.Check, null); Spacer(Modifier.width(6.dp)); Text("Save") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DetailsDialog(note: String, label: String, warning: Boolean, onDismiss: () -> Unit, onSave: (String, String, Boolean) -> Unit) {
    var flagged by rememberSaveable { mutableStateOf(warning) }
    var newNote by rememberSaveable { mutableStateOf(note) }
    var newLabel by rememberSaveable { mutableStateOf(label) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.EditNote, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Step details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(newLabel, { newLabel = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Part or screw label") }, leadingIcon = { Icon(Icons.Default.Label, null) }, singleLine = true)
                OutlinedTextField(newNote, { newNote = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Repair notes") }, leadingIcon = { Icon(Icons.Default.Notes, null) }, minLines = 3)
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(flagged, { flagged = it })
                        Icon(Icons.Default.WarningAmber, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Text("Mark as a tricky step", Modifier.padding(start = 8.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = { Button({ onSave(newNote.trim(), newLabel.trim(), flagged); onDismiss() }) { Icon(Icons.Default.Check, null); Spacer(Modifier.width(6.dp)); Text("Save changes") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ConfirmDialog(title: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
        title = { Text(title) },
        text = { Text("Its photos are deleted too. This can't be undone.") },
        confirmButton = { Button(onClick = { onConfirm(); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Icon(Icons.Default.Delete, null); Spacer(Modifier.width(6.dp)); Text("Delete") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
