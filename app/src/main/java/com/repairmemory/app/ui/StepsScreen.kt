@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.repairmemory.app.ui

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.StepWithPhotos
import com.repairmemory.app.reassemblyOrder

@Composable
fun StepsScreen(model: RepairViewModel, repairId: Long, name: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val flow = remember(repairId) { model.steps(repairId) }
    val steps by flow.collectAsState(initial = emptyList())
    var rebuilding by rememberSaveable(repairId) { mutableStateOf(false) }
    var pendingFile by rememberSaveable { mutableStateOf("") }
    var pendingStep by rememberSaveable { mutableLongStateOf(0L) }
    var editing by remember { mutableStateOf<StepWithPhotos?>(null) }
    var deleting by remember { mutableStateOf<StepWithPhotos?>(null) }

    val camera = rememberLauncherForActivityResult(TakePicture()) { saved ->
        if (saved) model.savePhoto(repairId, pendingStep, pendingFile)
        else model.photos.delete(listOf(pendingFile))
    }
    fun capture(stepId: Long) {
        pendingStep = stepId
        pendingFile = model.photos.newName()
        try {
            camera.launch(model.photos.uri(pendingFile))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No camera app found", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(name) }, navigationIcon = { TextButton(onBack) { Text("Back") } })
        },
        floatingActionButton = {
            if (!rebuilding) ExtendedFloatingActionButton({ capture(0L) }) { Text("Photograph step") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(if (rebuilding) 1 else 0) {
                Tab(!rebuilding, { rebuilding = false }, text = { Text("Take apart") })
                Tab(rebuilding, { rebuilding = true }, text = { Text("Reassemble") })
            }
            if (rebuilding && steps.isNotEmpty()) Row(Modifier.padding(horizontal = 16.dp)) {
                Text("${steps.count { it.step.done }} of ${steps.size} done", Modifier.weight(1f).padding(top = 12.dp))
                TextButton({ model.resetDone(repairId) }) { Text("Start over") }
            }
            LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                if (steps.isEmpty()) item { Text("No steps yet.", Modifier.padding(16.dp)) }
                items(if (rebuilding) reassemblyOrder(steps) else steps, key = { it.step.id }) { item ->
                    StepCard(
                        number = steps.indexOf(item) + 1, item = item, store = model.photos,
                        rebuilding = rebuilding,
                        onDone = { model.update(item.step.copy(done = it)) },
                        onAddPhoto = { capture(item.step.id) },
                        onEdit = { editing = item },
                        onDelete = { deleting = item }
                    )
                }
            }
        }
    }
    editing?.let { e ->
        DetailsDialog(e.step.note, e.step.label, { editing = null }) { note, label ->
            model.update(e.step.copy(note = note, label = label))
        }
    }
    deleting?.let { d -> ConfirmDialog("Delete this step?", { deleting = null }) { model.delete(d) } }
}
