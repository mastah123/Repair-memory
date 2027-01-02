package com.repairmemory.app.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import com.repairmemory.app.data.Item
import com.repairmemory.app.data.StepWithPhotos

@Composable
fun PartsList(model: RepairViewModel, repairId: Long, steps: List<StepWithPhotos>) {
    val items by remember(repairId) { model.items(repairId) }.collectAsState(initial = emptyList())
    val repairs by remember { model.search("") }.collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<Item?>(null) }
    var deleting by remember { mutableStateOf<Item?>(null) }
    var target by rememberSaveable { mutableLongStateOf(0L) }
    var pending by rememberSaveable { mutableStateOf("") }
    val stepIds = steps.map { it.step.id }

    val camera = rememberLauncherForActivityResult(TakePicture()) { saved ->
        val item = items.firstOrNull { it.id == target }
        if (saved && item != null) model.setItemPhoto(item, pending)
        else model.photos.delete(listOf(pending))
    }
    val gallery = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        val item = items.firstOrNull { it.id == target }
        if (uri != null && item != null) model.pickItemPhoto(item, uri)
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button({ editing = Item(repairId = repairId, name = "", tool = false) }) { Text("Add item") }
                Spacer(Modifier.weight(1f))
                val others = repairs.filter { it.id != repairId }
                if (others.isNotEmpty()) {
                    Text("Copy tools from")
                    OverflowMenu("Copy tools from another repair",
                        others.map { MenuAction(it.name) { model.copyTools(it.id, repairId) } })
                }
            }
            val missing = items.count { it.missing }
            if (missing > 0) Text("$missing flagged missing", color = MaterialTheme.colorScheme.error)
            if (items.isEmpty()) Text("Log parts, screws and tools here so nothing is left over.")
        }
        listOf(
            "Parts" to items.filter { !it.tool && !it.screw },
            "Screws and fasteners" to items.filter { it.screw },
            "Tools" to items.filter { it.tool }
        ).filter { it.second.isNotEmpty() }.forEach { (title, group) ->
            item {
                val ready = if (title == "Tools") "available" else "accounted for"
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text("${group.count { it.checked }} of ${group.size} $ready",
                    style = MaterialTheme.typography.bodySmall)
            }
            items(group, key = { it.id }) { item ->
                Card {
                    Column(Modifier.padding(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(item.checked,
                                { model.update(item.copy(checked = it, missing = item.missing && !it)) })
                            Column(Modifier.weight(1f)) {
                                Text("${item.quantity} × ${item.name}")
                                val step = stepIds.indexOf(item.stepId) + 1
                                val info = listOf(item.details, item.state, if (step > 0) "Step $step" else "", item.notes)
                                    .filter(String::isNotEmpty).joinToString(" · ")
                                if (info.isNotEmpty()) Text(info, style = MaterialTheme.typography.bodySmall)
                                if (item.missing) Text("Missing", color = MaterialTheme.colorScheme.error)
                            }
                            OverflowMenu("Options for ${item.name}", listOf(
                                MenuAction("Edit") { editing = item },
                                MenuAction("Take photo") {
                                    target = item.id
                                    pending = model.photos.newName()
                                    try {
                                        camera.launch(model.photos.uri(pending))
                                    } catch (e: ActivityNotFoundException) {
                                        model.message = "No camera app found"
                                    }
                                },
                                MenuAction("Photo from gallery") {
                                    target = item.id
                                    gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                                },
                                MenuAction(if (item.missing) "Mark found" else "Flag missing") {
                                    model.update(item.copy(missing = !item.missing, checked = false))
                                },
                                MenuAction("Delete") { deleting = item }
                            ))
                        }
                        if (item.photo.isNotEmpty()) AsyncImage(
                            model.photos.file(item.photo), "Photo of ${item.name}",
                            Modifier.fillMaxWidth().height(140.dp)
                        )
                    }
                }
            }
        }
    }
    editing?.let { e ->
        ItemDialog(e, stepIds, { editing = null }) {
            if (it.id == 0L) model.addItem(it) else model.update(it)
        }
    }
    deleting?.let { d -> ConfirmDialog("Delete ${d.name}?", { deleting = null }) { model.delete(d) } }
}
