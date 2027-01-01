package com.repairmemory.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.repairmemory.app.cleanName

@Composable
fun NameDialog(title: String, initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(text, { text = it }, label = { Text("Name") }, singleLine = true) },
        confirmButton = {
            TextButton(enabled = cleanName(text) != null, onClick = {
                cleanName(text)?.let(onSave)
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DetailsDialog(
    note: String, label: String, warning: Boolean, onDismiss: () -> Unit,
    onSave: (String, String, Boolean) -> Unit
) {
    var flagged by rememberSaveable { mutableStateOf(warning) }
    var newNote by rememberSaveable { mutableStateOf(note) }
    var newLabel by rememberSaveable { mutableStateOf(label) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Step details") },
        text = {
            Column {
                OutlinedTextField(newNote, { newNote = it }, label = { Text("Note") })
                OutlinedTextField(newLabel, { newLabel = it }, label = { Text("Screw or part label") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(flagged, { flagged = it })
                    Text("Flag as tricky")
                }
            }
        },
        confirmButton = {
            TextButton({ onSave(newNote.trim(), newLabel.trim(), flagged); onDismiss() }) { Text("Save") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ConfirmDialog(title: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text("Its photos are deleted too. This can't be undone.") },
        confirmButton = { TextButton({ onConfirm(); onDismiss() }) { Text("Delete") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
