@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.repairmemory.app.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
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
    val reminder = rememberReminderAction()
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Repair Memory") }, actions = {
                OverflowMenu("More options", listOf(
                    MenuAction("Export backup", !model.busy) { export.launch("repair-memory-backup.zip") },
                    MenuAction("Import backup", !model.busy) { import.launch(arrayOf("application/zip")) },
                    reminder
                ))
            })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton({ adding = true }) { Text("New repair") }
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 88.dp)) {
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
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
                Card(
                    onClick = { onOpen(repair.id) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(repair.name, style = MaterialTheme.typography.titleMedium)
                            Text(if (repair.done) "Done" else "In progress",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        OverflowMenu("Options for ${repair.name}", listOf(
                            MenuAction("Rename") { renaming = repair },
                            MenuAction("Delete") { deleting = repair }
                        ))
                    }
                }
            }
        }
    }
    if (adding) NameDialog("New repair", "", { adding = false }) { model.addRepair(it) }
    renaming?.let { r -> NameDialog("Rename repair", r.name, { renaming = null }) { model.rename(r, it) } }
    deleting?.let { r -> ConfirmDialog("Delete ${r.name}?", { deleting = null }) { model.delete(r) } }
}
