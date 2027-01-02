package com.repairmemory.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.LogEntry
import com.repairmemory.app.data.StepDocument

/** Chooses which documents belong to a step. */
@Composable
fun StepDocumentsDialog(
    model: RepairViewModel, repairId: Long, stepId: Long,
    documents: List<LogEntry>, linked: Set<Long>, onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) model.addDocument(repairId, uri, stepId)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Step documents") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (documents.isEmpty()) Text("Add a schematic or manual to link it to this step.")
                documents.forEach { entry ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(entry.id in linked, { model.setLinked(StepDocument(stepId, entry.id), it) })
                        TextButton({ openDocument(context, model, entry) }) { Text(entry.title) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text("Done") } },
        dismissButton = { TextButton({ picker.launch(arrayOf("*/*")) }, enabled = !model.busy) { Text("Add file") } }
    )
}
