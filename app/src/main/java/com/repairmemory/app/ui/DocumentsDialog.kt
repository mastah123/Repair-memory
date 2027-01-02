package com.repairmemory.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.LogEntry

/** Manuals, schematics, datasheets and other files kept with a repair. */
@Composable
fun DocumentsDialog(model: RepairViewModel, repairId: Long, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val entries by remember(repairId) { model.entries(repairId) }.collectAsState(initial = emptyList())
    val documents = entries.filter { it.kind == "Document" }
    var deleting by remember { mutableStateOf<LogEntry?>(null) }
    val picker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) model.addDocument(repairId, uri)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Documents") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (documents.isEmpty()) Text("Add manuals, schematics or datasheets.")
                documents.forEach { entry ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton({ openDocument(context, model, entry) }, Modifier.weight(1f)) { Text(entry.title) }
                        OverflowMenu("Options for ${entry.title}",
                            listOf(MenuAction("Remove") { deleting = entry }))
                    }
                }
            }
        },
        confirmButton = { TextButton({ picker.launch(arrayOf("*/*")) }, enabled = !model.busy) { Text("Add file") } },
        dismissButton = { TextButton(onDismiss) { Text("Close") } }
    )
    deleting?.let { d -> ConfirmDialog("Remove ${d.title}?", { deleting = null }) { model.delete(d) } }
}
