package com.repairmemory.app.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.LogEntry
import java.text.DateFormat
import java.util.Date

private val sections = listOf("Finding" to "Findings", "Measurement" to "Measurements", "Action" to "Actions")

@Composable
fun DiagnosticsList(model: RepairViewModel, repairId: Long) {
    val entries by remember(repairId) { model.entries(repairId) }.collectAsState(initial = emptyList())
    var kind by rememberSaveable { mutableStateOf("Finding") }
    var editing by remember { mutableStateOf<LogEntry?>(null) }
    var deleting by remember { mutableStateOf<LogEntry?>(null) }
    var target by rememberSaveable { mutableLongStateOf(0L) }
    var pending by rememberSaveable { mutableStateOf("") }

    val camera = rememberLauncherForActivityResult(TakePicture()) { saved ->
        val entry = entries.firstOrNull { it.id == target }
        if (saved && entry != null) model.addEntryPhoto(entry, pending)
        else model.photos.delete(listOf(pending))
    }
    val gallery = rememberLauncherForActivityResult(PickMultipleVisualMedia()) { uris ->
        entries.firstOrNull { it.id == target }?.let { if (uris.isNotEmpty()) model.pickEntryPhotos(it, uris) }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            val diagnosis = entries.lastOrNull { it.category == "Diagnosis" }
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("CONCLUSION", style = MaterialTheme.typography.labelMedium)
                    Text(diagnosis?.title ?: "No diagnosis yet", style = MaterialTheme.typography.titleLarge)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                sections.forEach { (value, title) -> FilterChip(kind == value, { kind = value }, { Text(title) }) }
            }
            Button({
                editing = LogEntry(
                    repairId = repairId, kind = kind, category = categories.getValue(kind).first(),
                    unit = if (kind == "Measurement") "V" else ""
                )
            }) { Text("Add ${kind.lowercase()}") }
        }
        items(entries.filter { it.kind == kind }, key = { it.id }) { entry ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp, end = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(entry.category.uppercase(), Modifier.weight(1f),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        OverflowMenu("Options for ${entry.category}", listOf(
                            MenuAction("Edit") { editing = entry },
                            MenuAction("Take photo") {
                                target = entry.id
                                pending = model.photos.newName()
                                try {
                                    camera.launch(model.photos.uri(pending))
                                } catch (e: ActivityNotFoundException) {
                                    model.message = "No camera app found"
                                }
                            },
                            MenuAction("Photos from gallery") {
                                target = entry.id
                                gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                            },
                            MenuAction("Delete") { deleting = entry }
                        ))
                    }
                    if (entry.title.isNotEmpty()) Text(entry.title, style = MaterialTheme.typography.titleMedium)
                    if (entry.kind == "Measurement") {
                        Text("${entry.actual} ${entry.unit}", style = MaterialTheme.typography.headlineSmall)
                        if (entry.expected.isNotEmpty()) Text("Expected ${entry.expected} ${entry.unit}")
                    }
                    val where = listOf(entry.component, entry.location).filter(String::isNotEmpty).joinToString(" · ")
                    if (where.isNotEmpty()) Text(where)
                    entries.firstOrNull { it.id == entry.linkId }?.let { Text("For: ${it.title}") }
                    if (entry.details.isNotEmpty()) Text(entry.details)
                    entry.photoList.forEach {
                        AsyncImage(model.photos.file(it), "Photo for ${entry.category}",
                            Modifier.fillMaxWidth().height(160.dp).padding(top = 8.dp))
                    }
                    Text(DateFormat.getDateTimeInstance().format(Date(entry.time)),
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    editing?.let { e ->
        EntryDialog(e, entries.filter { it.kind == "Finding" }, { editing = null }) { model.save(it) }
    }
    deleting?.let { d -> ConfirmDialog("Delete this ${d.kind.lowercase()}?", { deleting = null }) { model.delete(d) } }
}
