@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.repairmemory.app.ui

import androidx.compose.material.icons.filled.Search

import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia

import android.content.ActivityNotFoundException
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.Repair
import com.repairmemory.app.data.StepWithPhotos
import com.repairmemory.app.reassemblyOrder

@Composable
fun StepsScreen(model: RepairViewModel, repairId: Long, repair: Repair?, onBack: () -> Unit) {
    val context = LocalContext.current
    val flow = remember(repairId) { model.steps(repairId) }
    val steps by flow.collectAsState(initial = emptyList())
    var tab by rememberSaveable(repairId) { mutableIntStateOf(0) }
    val rebuilding = tab == 1
    var pendingFile by rememberSaveable { mutableStateOf("") }
    var pendingStep by rememberSaveable { mutableLongStateOf(0L) }
    var pendingRebuild by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<StepWithPhotos?>(null) }
    var confirming by remember { mutableStateOf<StepWithPhotos?>(null) }
    var describing by remember { mutableStateOf(false) }
    var documents by rememberSaveable { mutableStateOf(false) }
    var linkingStep by rememberSaveable { mutableLongStateOf(0L) }
    var deleting by remember { mutableStateOf<StepWithPhotos?>(null) }

    val camera = rememberLauncherForActivityResult(TakePicture()) { saved ->
        if (saved) {
            if (pendingRebuild) model.saveRebuild(pendingStep, pendingFile)
            else model.savePhoto(repairId, pendingStep, pendingFile)
        } else model.photos.delete(listOf(pendingFile))
    }
    fun capture(stepId: Long, rebuild: Boolean = false) {
        pendingRebuild = rebuild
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

    val items by remember(repairId) { model.items(repairId) }.collectAsState(initial = emptyList())
    var galleryStep by rememberSaveable { mutableLongStateOf(0L) }
    val gallery = rememberLauncherForActivityResult(PickMultipleVisualMedia()) { uris ->
        if (uris.isNotEmpty()) model.addFromGallery(repairId, galleryStep, uris)
    }
    fun pick(stepId: Long) {
        galleryStep = stepId
        gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
    }
    val single = rememberLauncherForActivityResult(CreateDocument("application/zip")) { uri ->
        if (uri != null) model.exportRepair(repairId, uri)
    }
    val links by remember(repairId) { model.links(repairId) }.collectAsState(initial = emptyList())
    val logged by remember(repairId) { model.entries(repairId) }.collectAsState(initial = emptyList())
    val attached = logged.filter { it.kind == "Document" }
    fun linkedTo(stepId: Long) = links.filter { it.stepId == stepId }.map { it.entryId }.toSet()
    val pdf = rememberLauncherForActivityResult(CreateDocument("application/pdf")) { uri ->
        if (uri != null && repair != null) model.exportPdf(repair, uri)
    }
    LaunchedEffect(model.message) {
        model.message?.let {
            toast(it)
            model.message = null
        }
    }

    steps.flatMap { it.photos }.firstOrNull { it.id == viewing }?.let { photo ->
        PhotoViewer(photo, model.photos.file(photo.file), { model.update(it) }) { viewing = null }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column { Text("REPAIR WORKSPACE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary); Text(repair?.name.orEmpty(), style = MaterialTheme.typography.titleLarge) } },
                navigationIcon = { IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    repair?.let { r ->
                        OverflowMenu("Repair options", listOf(
                            MenuAction("Device details") { describing = true },
                            MenuAction("Documents") { documents = true },
                            MenuAction("Export this repair", !model.busy) { single.launch("repair-${r.id}.zip") },
                            MenuAction(if (r.done) "Reopen repair" else "Mark repair done") {
                                model.setDone(r, !r.done)
                            },
                            MenuAction("Export PDF", !model.busy) { pdf.launch("repair-${r.id}.pdf") }
                        ))
                    }
                }
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(
                selectedTabIndex = tab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                listOf(Triple(Icons.Default.Build, "Take apart", 0), Triple(Icons.Default.Replay, "Reassemble", 1), Triple(Icons.Default.Inventory2, "Parts", 2), Triple(Icons.Default.Search, "Diagnose", 3)).forEach { (icon, title, index) ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = {
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(icon, null, modifier = Modifier.size(18.dp))
                            Text(title, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                        }
                    })
                }
            }
            if (tab < 2) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 18.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(if (rebuilding) "Reassembly checklist" else "Disassembly guide",
                            style = MaterialTheme.typography.titleLarge)
                        Text(if (rebuilding) "Work backwards through your photos" else "Document each stage as you take it apart",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.large) {
                        Text("${steps.size} ${if (steps.size == 1) "STEP" else "STEPS"}",
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
                if (!rebuilding) {
                    Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 16.dp, bottom = 4.dp),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                        TextButton({ pick(0L) }) { Text("From gallery") }
                        TextButton(onClick = { capture(0L) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                            Icon(Icons.Default.AddAPhoto, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (steps.isEmpty()) "Photograph first step" else "Add step")
                        }
                    }
                }
            }
            if (rebuilding && steps.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${steps.count { it.step.done }} of ${steps.size} completed · ${steps.count { it.step.skipped }} skipped", style = MaterialTheme.typography.labelLarge)
                        LinearProgressIndicator(
                            progress = { steps.count { it.step.done }.toFloat() / steps.size.toFloat() },
                            Modifier.fillMaxWidth().padding(top = 6.dp)
                        )
                    }
                    TextButton({ model.resetDone(repairId) }) { Text("Reset") }
                }
            }
            if (tab == 3) DiagnosticsList(model, repairId)
            else if (tab == 2) PartsList(model, repairId, steps)
            else LazyColumn(state = listState, contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp)) {
                if (steps.isEmpty()) item {
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Icon(Icons.Default.PhotoCamera, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                            Text("Start with a photo", style = MaterialTheme.typography.titleMedium)
                            Text("Take a photo before removing the first part. Add more photos as you go, so you can follow the process in reverse later.",
                                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = { capture(0L) }) { Icon(Icons.Default.AddAPhoto, null); Spacer(Modifier.width(8.dp)); Text("Photograph first step") }
                        }
                    }
                }
                items((if (rebuilding) reassemblyOrder(steps) else steps).withIndex().toList(), key = { it.value.step.id }) { indexed ->
                    val item = indexed.value
                    StepCard(
                        number = steps.indexOf(item) + 1,
                        documents = linkedTo(item.step.id).size,
                        onDocuments = {
                            val found = attached.filter { it.id in linkedTo(item.step.id) }
                            if (found.size == 1) openDocument(context, model, found.first())
                            else linkingStep = item.step.id
                        },
                        onLink = { linkingStep = item.step.id },
                        parts = items.filter { !it.tool && it.stepId == item.step.id }.joinToString {
                            "${it.quantity} × ${it.name}" + if (it.missing) " (missing)" else ""
                        },
                        onGallery = { pick(item.step.id) },
                        isNext = rebuilding && item.step.id ==
                            reassemblyOrder(steps).firstOrNull { !it.step.done && !it.step.skipped }?.step?.id,
                        onMoveUp = steps.getOrNull(steps.indexOf(item) - 1)?.let { { model.swap(item.step, it.step) } },
                        onMoveDown = steps.getOrNull(steps.indexOf(item) + 1)?.let { { model.swap(item.step, it.step) } }, item = item, store = model.photos,
                        rebuilding = rebuilding,
                        recording = model.audio.recordingStep == item.step.id,
                        playing = item.step.audio.isNotEmpty() && model.audio.playing == item.step.audio,
                        onOpenPhoto = { model.stopAudio(); viewing = it },
                        onRebuild = { capture(item.step.id, true) },
                        onRecord = { toggleRecording(item.step.id) },
                        onPlay = {
                            if (model.audio.playing == item.step.audio) model.audio.stopPlaying()
                            else { model.stopAudio(); model.audio.play(model.photos.file(item.step.audio)) }
                        },
                        onRemoveAudio = { model.removeAudio(item.step) },
                        onStatus = { done, skipped ->
                            if (done && item.step.warning) confirming = item
                            else model.update(item.step.copy(done = done, skipped = skipped))
                        },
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
    confirming?.let { c ->
        AlertDialog(
            onDismissRequest = { confirming = null },
            title = { Text("Tricky step") },
            text = { Text(c.step.note.ifEmpty { "You flagged this step. Check it carefully before marking it done." }) },
            confirmButton = {
                TextButton({ model.update(c.step.copy(done = true, skipped = false)); confirming = null }) { Text("It's done") }
            },
            dismissButton = { TextButton({ confirming = null }) { Text("Check again") } }
        )
    }
    if (describing && repair != null) DeviceDialog(repair, { describing = false }) { model.save(it) }
    if (documents) DocumentsDialog(model, repairId) { documents = false }
    if (linkingStep != 0L) {
        StepDocumentsDialog(model, repairId, linkingStep, attached, linkedTo(linkingStep)) { linkingStep = 0L }
    }
    deleting?.let { d -> ConfirmDialog("Delete this step?", { deleting = null }) { model.delete(d) } }
}
