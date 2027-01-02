package com.repairmemory.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repairmemory.app.data.LogEntry

val categories = mapOf(
    "Finding" to listOf("Symptom", "Suspected problem", "Test", "Test result", "Possible cause", "Diagnosis"),
    "Measurement" to listOf("Voltage", "Current", "Resistance", "Continuity", "Capacitance", "Temperature", "Custom"),
    "Action" to listOf("Repair", "Replacement", "Adjustment")
)
private val units = mapOf(
    "Voltage" to "V", "Current" to "A", "Resistance" to "Ω", "Capacitance" to "µF", "Temperature" to "°C"
)

@Composable
fun EntryDialog(entry: LogEntry, findings: List<LogEntry>, onDismiss: () -> Unit, onSave: (LogEntry) -> Unit) {
    var draft by remember { mutableStateOf(entry) }
    val measuring = entry.kind == "Measurement"
    val valid = if (measuring) draft.actual.isNotBlank() else draft.title.isNotBlank()

    @Composable
    fun field(label: String, value: String, change: (String) -> Unit) =
        OutlinedTextField(value, change, Modifier.fillMaxWidth(), label = { Text(label) })

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(entry.kind) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.getValue(entry.kind).forEach {
                        FilterChip(draft.category == it, {
                            draft = draft.copy(category = it, unit = units[it].orEmpty())
                        }, { Text(it) })
                    }
                }
                field(if (measuring) "Label (optional)" else "Summary", draft.title) { draft = draft.copy(title = it) }
                if (measuring) {
                    field("Expected reading", draft.expected) { draft = draft.copy(expected = it) }
                    field("Actual reading", draft.actual) { draft = draft.copy(actual = it) }
                    field("Unit", draft.unit) { draft = draft.copy(unit = it) }
                    field("Test location", draft.location) { draft = draft.copy(location = it) }
                }
                field("Component", draft.component) { draft = draft.copy(component = it) }
                field("Notes", draft.details) { draft = draft.copy(details = it) }
                if (entry.kind == "Action" && findings.isNotEmpty()) {
                    Text("Addresses finding")
                    findings.forEach {
                        FilterChip(draft.linkId == it.id, {
                            draft = draft.copy(linkId = if (draft.linkId == it.id) 0 else it.id)
                        }, { Text("${it.category}: ${it.title}") })
                    }
                }
            }
        },
        confirmButton = { TextButton({ onSave(draft); onDismiss() }, enabled = valid) { Text("Save") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
