@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.repairmemory.app.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.Repair

@Composable
fun RepairListScreen(model: RepairViewModel, repairs: List<Repair>, onOpen: (Long) -> Unit) {
    var adding by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Repair?>(null) }
    var deleting by remember { mutableStateOf<Repair?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val found by remember(query) { model.search(query.trim()) }.collectAsState(initial = emptyList())
    val shown = found.filter { status == null || it.done == status }
    val export = rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri ->
        uri?.let(model::export)
    }
    val import = rememberLauncherForActivityResult(OpenDocument()) { uri -> uri?.let(model::import) }
    val context = LocalContext.current
    LaunchedEffect(model.message) {
        model.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            model.message = null
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Repair Memory") }, actions = {
                TextButton({ export.launch("repair-memory-backup.zip") }, enabled = !model.busy) { Text("Export") }
                TextButton({ import.launch(arrayOf("application/zip")) }, enabled = !model.busy) { Text("Import") }
            })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton({ adding = true }) { Text("New repair") }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 88.dp)) {
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    ReminderSwitch()
                    if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
                        label = { Text("Search repairs, notes, parts") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(null to "All", false to "In progress", true to "Done").forEach { (value, title) ->
                            FilterChip(status == value, { status = value }, { Text(title) })
                        }
                    }
                }
            }
            if (repairs.isNotEmpty() && shown.isEmpty()) item {
                Text("No matching repairs.", Modifier.padding(16.dp))
            }
            if (repairs.isEmpty()) item {
                Text("No repairs yet. Tap New repair before you remove the first screw.", Modifier.padding(16.dp))
            }
            items(shown, key = { it.id }) { repair ->
                ListItem(
                    headlineContent = { Text(repair.name) },
                    supportingContent = { Text(if (repair.done) "Done" else "In progress") },
                    modifier = Modifier.clickable { onOpen(repair.id) },
                    trailingContent = {
                        Row {
                            TextButton({ renaming = repair }) { Text("Rename") }
                            TextButton({ deleting = repair }) { Text("Delete") }
                        }
                    }
                )
            }
        }
    }
    if (adding) NameDialog("New repair", "", { adding = false }) { model.addRepair(it) }
    renaming?.let { r -> NameDialog("Rename repair", r.name, { renaming = null }) { model.rename(r, it) } }
    deleting?.let { r -> ConfirmDialog("Delete ${r.name}?", { deleting = null }) { model.delete(r) } }
}
