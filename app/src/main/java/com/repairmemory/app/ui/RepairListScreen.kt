@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.repairmemory.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.repairmemory.app.data.statuses

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.Repair

@Composable
fun RepairListScreen(model: RepairViewModel, repairs: List<Repair>, onOpen: (Long) -> Unit) {
    var adding by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Repair?>(null) }
    var deleting by remember { mutableStateOf<Repair?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("All") }
    var history by rememberSaveable { mutableStateOf(false) }
    val found by remember(query) { model.search(query.trim()) }.collectAsState(initial = emptyList())
    val shown = found.filter {
        if (status == "All") it.status != "Archived" && it.status != "Template" else it.status == status
    }
    val export = rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri -> uri?.let(model::export) }
    val import = rememberLauncherForActivityResult(OpenDocument()) { uri -> uri?.let(model::import) }
    val context = LocalContext.current
    LaunchedEffect(model.message) { model.message?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show(); model.message = null } }
    val reminder = rememberReminderAction()

    if (history) {
        HistoryScreen(model, repairs, onOpen) { history = false }
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("REPAIR MEMORY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Workshop", style = MaterialTheme.typography.titleLarge)
                    }
                },
                actions = { OverflowMenu("More options", listOf(
                    MenuAction("Repair history") { history = true },
                    MenuAction("Export backup", !model.busy) { export.launch("repair-memory-backup.zip") },
                    MenuAction("Import backup", !model.busy) { import.launch(arrayOf("application/zip")) }, reminder
                )) }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { adding = true }, icon = { Icon(Icons.Default.Add, null) }, text = { Text("New repair") })
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primaryContainer) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Repair with confidence.", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Document each step. Rebuild with confidence.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = .72f), modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Handyman, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp)) }
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Your repairs", style = MaterialTheme.typography.titleMedium)
                        Text("${repairs.size} saved ${if (repairs.size == 1) "project" else "projects"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (model.busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search repairs", maxLines = 1) }, leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Default.Close, "Clear search") } },
                    singleLine = true, shape = MaterialTheme.shapes.medium, textStyle = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("All") + statuses + "Template").map { it to it }.forEach { (value, title) ->
                        FilterChip(selected = status == value, onClick = { status = value }, label = { Text(title) },
                            leadingIcon = if (status == value) ({ Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }) else null)
                    }
                }
            }
            if (repairs.isEmpty()) item {
                EmptyWorkshopState(onAdd = { adding = true })
            } else if (shown.isEmpty()) item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.SearchOff, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(34.dp))
                        Text("No matching repairs", style = MaterialTheme.typography.titleMedium)
                        Text("Try another search or status filter.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            items(shown, key = { it.id }) { repair ->
                Card(
                    onClick = { onOpen(repair.id) }, modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(start = 14.dp, top = 13.dp, bottom = 13.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = MaterialTheme.shapes.medium, color = if (repair.done) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(if (repair.done) Icons.Default.TaskAlt else Icons.Default.Build, null, tint = MaterialTheme.colorScheme.primary) }
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(repair.name, style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(if (repair.done) Icons.Default.CheckCircle else Icons.Default.PendingActions, null, modifier = Modifier.size(14.dp), tint = if (repair.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(listOf(repair.status, repair.maker, repair.model).filter(String::isNotEmpty).joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        OverflowMenu("Options for ${repair.name}", listOf(MenuAction("Rename") { renaming = repair },
                            MenuAction(if (repair.status == "Template") "Start repair from template" else "Duplicate", !model.busy) {
                                model.duplicate(repair, "${repair.name} (copy)", "In progress")
                            },
                            MenuAction("Save as template", !model.busy && repair.status != "Template") {
                                model.duplicate(repair, "${repair.name} template", "Template")
                            }, MenuAction("Delete") { deleting = repair }))
                    }
                }
            }
        }
    }
    if (adding) NameDialog("New repair", "", { adding = false }) { model.addRepair(it) }
    renaming?.let { r -> NameDialog("Rename repair", r.name, { renaming = null }) { model.rename(r, it) } }
    deleting?.let { r -> ConfirmDialog("Delete ${r.name}?", { deleting = null }) { model.delete(r) } }
}

@Composable
private fun EmptyWorkshopState(onAdd: () -> Unit) {
    Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(76.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Construction, null, modifier = Modifier.size(38.dp), tint = MaterialTheme.colorScheme.primary) }
            }
            Text("Your workbench is clear", style = MaterialTheme.typography.titleLarge)
            Text("Start a repair before removing the first screw. Add photos and notes as you go, then use them to put everything back together.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Create your first repair") }
        }
    }
}
