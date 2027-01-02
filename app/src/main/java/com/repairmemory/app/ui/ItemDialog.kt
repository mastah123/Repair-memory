package com.repairmemory.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.repairmemory.app.cleanName
import com.repairmemory.app.data.Item

@Composable
private fun Choices(options: List<String>, selected: String, onPick: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { FilterChip(selected == it, { onPick(it) }, { Text(it) }) }
    }
}

/** Adds or edits a part, screw or tool. */
@Composable
fun ItemDialog(item: Item, stepIds: List<Long>, onDismiss: () -> Unit, onSave: (Item) -> Unit) {
    var draft by remember { mutableStateOf(item) }
    var quantity by remember { mutableStateOf(item.quantity.toString()) }
    val kind = if (draft.tool) "Tool" else if (draft.screw) "Screw" else "Part"
    val count = quantity.toIntOrNull()?.takeIf { it > 0 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item.id == 0L) "Add item" else "Edit item") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Choices(listOf("Part", "Screw", "Tool"), kind) {
                    draft = draft.copy(tool = it == "Tool", screw = it == "Screw")
                }
                OutlinedTextField(draft.name, { draft = draft.copy(name = it) }, label = { Text("Name") })
                OutlinedTextField(
                    quantity, { quantity = it }, label = { Text("Quantity") }, isError = count == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(draft.details, { draft = draft.copy(details = it) },
                    label = { Text(if (draft.screw) "Size and type" else "Description") })
                OutlinedTextField(draft.notes, { draft = draft.copy(notes = it) },
                    label = { Text(if (draft.tool) "Special equipment notes" else "Location and removal notes") })
                if (!draft.tool) {
                    Text("Condition")
                    Choices(listOf("Reusable", "Damaged", "Replaced", "Discarded"), draft.state) {
                        draft = draft.copy(state = if (draft.state == it) "" else it)
                    }
                    Text("Removed at step")
                    val steps = listOf("None") + stepIds.indices.map { "${it + 1}" }
                    Choices(steps, steps[stepIds.indexOf(draft.stepId) + 1]) {
                        draft = draft.copy(stepId = stepIds.getOrElse(steps.indexOf(it) - 1) { 0L })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = cleanName(draft.name) != null && count != null, onClick = {
                onSave(draft.copy(name = draft.name.trim(), quantity = count ?: 1))
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
