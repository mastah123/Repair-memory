@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.repairmemory.app.ui

import android.content.ActivityNotFoundException
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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

    var audioStep by rememberSaveable { mutableLongStateOf(0L) }
    var viewing by rememberSaveable { mutableStateOf<Long?>(null) }
    val listState = rememberLazyListState()
    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_LONG).show()
    fun startRecording() {
        val file = model.photos.file(model.photos.newName().replace(".jpg", ".m4a"))
        if (!model.audio.record(audioStep, file)) toast("Couldn't start recording")
    }
    val microphone = rememberLauncherForActivityResult(RequestPermission()) { granted ->
        if (granted) startRecording() else toast("Microphone access is needed for voice notes")
    }
    fun toggleRecording(stepId: Long) {
        val wasThisStep = model.audio.recordingStep == stepId
        model.stopAudio()
        if (wasThisStep) return
        audioStep = stepId
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
            startRecording()
        else microphone.launch(Manifest.permission.RECORD_AUDIO)
    }

    steps.flatMap { it.photos }.firstOrNull { it.id == viewing }?.let { photo ->
        PhotoViewer(photo, model.photos.file(photo.file), { model.update(it) }) { viewing = null }
        return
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
            LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 88.dp)) {
                if (steps.isEmpty()) item { Text("No steps yet.", Modifier.padding(16.dp)) }
                items(if (rebuilding) reassemblyOrder(steps) else steps, key = { it.step.id }) { item ->
                    StepCard(
                        number = steps.indexOf(item) + 1, item = item, store = model.photos,
                        rebuilding = rebuilding,
                        recording = model.audio.recordingStep == item.step.id,
                        playing = item.step.audio.isNotEmpty() && model.audio.playing == item.step.audio,
                        onOpenPhoto = { model.stopAudio(); viewing = it },
                        onRecord = { toggleRecording(item.step.id) },
                        onPlay = {
                            if (model.audio.playing == item.step.audio) model.audio.stopPlaying()
                            else { model.stopAudio(); model.audio.play(model.photos.file(item.step.audio)) }
                        },
                        onRemoveAudio = { model.removeAudio(item.step) },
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
        DetailsDialog(e.step.note, e.step.label, e.step.warning, { editing = null }) { note, label, warning ->
            model.update(e.step.copy(note = note, label = label, warning = warning))
        }
    }
    deleting?.let { d -> ConfirmDialog("Delete this step?", { deleting = null }) { model.delete(d) } }
}
