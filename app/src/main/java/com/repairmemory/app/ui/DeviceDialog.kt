package com.repairmemory.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repairmemory.app.data.*
import java.text.DateFormat
import java.util.Date

fun formatDate(time: Long): String =
    if (time == 0L) "Not recorded" else DateFormat.getDateInstance().format(Date(time))

@Composable
fun DeviceDialog(repair: Repair, onDismiss: () -> Unit, onSave: (Repair) -> Unit) {
    var draft by remember { mutableStateOf(repair) }
    @Composable
    fun field(label: String, value: String, change: (String) -> Unit) =
        OutlinedTextField(value, change, Modifier.fillMaxWidth(), label = { Text(label) })

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Device details") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    statuses.forEach {
                        FilterChip(draft.status == it, { draft = draft.withStatus(it) }, { Text(it) })
                    }
                }
                field("Category", draft.category) { draft = draft.copy(category = it) }
                field("Manufacturer", draft.maker) { draft = draft.copy(maker = it) }
                field("Model", draft.model) { draft = draft.copy(model = it) }
                field("Serial number (optional)", draft.serial) { draft = draft.copy(serial = it) }
                field("Initial condition", draft.initialCondition) { draft = draft.copy(initialCondition = it) }
                field("Final condition", draft.finalCondition) { draft = draft.copy(finalCondition = it) }
                Text("Started: ${formatDate(draft.created)}\nFinished: ${formatDate(draft.completed)}")
            }
        },
        confirmButton = { TextButton({ onSave(draft); onDismiss() }) { Text("Save") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
