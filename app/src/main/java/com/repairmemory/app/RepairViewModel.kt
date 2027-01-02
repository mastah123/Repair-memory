package com.repairmemory.app

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.repairmemory.app.data.*
import kotlinx.coroutines.launch

class RepairViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val dao = db.dao()
    val photos = PhotoStore(app)
    val audio = AudioNotes(app)
    val repairs = dao.repairs()
    fun steps(repairId: Long) = dao.steps(repairId)

    private val backup = Backup(db, photos)
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)

    fun export(uri: Uri) = transfer("Backup saved", "Couldn't save the backup") {
        val out = requireNotNull(getApplication<Application>().contentResolver.openOutputStream(uri, "wt"))
        backup.export(out)
    }
    fun import(uri: Uri) = transfer("Backup imported", "Couldn't import that file") {
        backup.import(requireNotNull(getApplication<Application>().contentResolver.openInputStream(uri)))
    }
    private fun transfer(success: String, failure: String, block: suspend () -> Unit) {
        if (busy) return
        busy = true
        stopAudio()
        viewModelScope.launch {
            message = try {
                withContext(Dispatchers.IO) { block() }
                success
            } catch (e: Exception) {
                failure
            }
            busy = false
        }
    }

    fun search(text: String) = dao.search(text)
    fun items(repairId: Long) = dao.items(repairId)
    fun addItem(item: Item) = launch { dao.insert(item) }
    fun update(item: Item) = launch { dao.update(item) }
    fun delete(item: Item) = launch {
        dao.delete(item)
        photos.delete(listOf(item.photo))
    }
    fun setItemPhoto(item: Item, file: String) = launch {
        dao.setItemPhoto(item.id, file)
        photos.delete(listOf(item.photo))
    }
    fun pickItemPhoto(item: Item, uri: Uri) = launch {
        val file = withContext(Dispatchers.IO) { photos.copyFrom(uri) }
        if (file == null) message = "Couldn't add that picture"
        else setItemPhoto(item, file)
    }
    /** A stepId of 0 puts the pictures in one new step. */
    fun addFromGallery(repairId: Long, stepId: Long, uris: List<Uri>) = launch {
        val files = withContext(Dispatchers.IO) { uris.mapNotNull(photos::copyFrom) }
        if (files.size < uris.size) message = "Some pictures couldn't be added"
        if (files.isEmpty()) return@launch
        val id = if (stepId != 0L) stepId
        else dao.insert(Step(repairId = repairId, position = dao.nextPosition(repairId)))
        files.forEach { dao.insert(Photo(stepId = id, file = it)) }
    }
    /** Adds another repair's tools that this one doesn't have yet. */
    fun copyTools(from: Long, to: Long) = launch {
        val have = dao.items(to).first().filter { it.tool }.map { it.name.lowercase() }.toSet()
        dao.items(from).first().filter { it.tool && it.name.lowercase() !in have }.forEach {
            dao.insert(Item(repairId = to, name = it.name, tool = true, notes = it.notes, quantity = it.quantity))
        }
    }
    fun setDone(repair: Repair, done: Boolean) =
        save(repair.withStatus(if (done) "Completed" else "In progress"))

    fun saveRebuild(stepId: Long, file: String) = launch {
        val old = dao.rebuildOf(stepId).orEmpty()
        dao.setRebuild(stepId, file)
        photos.delete(listOf(old))
    }
    fun exportPdf(repair: Repair, uri: Uri) = transfer("PDF saved", "Couldn't save the PDF") {
        val out = requireNotNull(getApplication<Application>().contentResolver.openOutputStream(uri, "wt"))
        val steps = dao.steps(repair.id).first()
        val items = dao.items(repair.id).first()
        out.use { PdfExport(photos).write(repair, steps, items, dao.entries(repair.id).first(), it) }
    }

    fun entries(repairId: Long) = dao.entries(repairId)
    fun save(entry: LogEntry) = launch { if (entry.id == 0L) dao.insert(entry) else dao.update(entry) }
    fun delete(entry: LogEntry) = launch {
        dao.unlinkEntries(entry.id)
        dao.delete(entry)
        photos.delete(entry.photoList)
    }
    fun addEntryPhoto(entry: LogEntry, file: String) = launch {
        dao.update(entry.copy(photos = (entry.photoList + file).joinToString(";")))
    }
    fun pickEntryPhotos(entry: LogEntry, uris: List<Uri>) = launch {
        val files = withContext(Dispatchers.IO) { uris.mapNotNull(photos::copyFrom) }
        if (files.size < uris.size) message = "Some pictures couldn't be added"
        dao.update(entry.copy(photos = (entry.photoList + files).joinToString(";")))
    }

    fun history() = dao.history()
    fun save(repair: Repair) = launch { dao.update(repair) }
    fun exportRepair(repairId: Long, uri: Uri) = transfer("Repair exported", "Couldn't export the repair") {
        val out = requireNotNull(getApplication<Application>().contentResolver.openOutputStream(uri, "wt"))
        backup.export(out, repairId)
    }
    fun duplicate(repair: Repair, name: String, status: String) =
        transfer(if (status == "Template") "Template saved" else "Repair created", "Couldn't copy the repair") {
            duplicateRepair(db, photos, repair, name, status)
        }
    fun addDocument(repairId: Long, uri: Uri, stepId: Long = 0) = transfer("Document added", "Couldn't add that document") {
        val (title, file) = requireNotNull(photos.importDocument(uri))
        val id = dao.insert(
            LogEntry(repairId = repairId, kind = "Document", category = "Document", title = title, photos = file)
        )
        if (stepId != 0L) dao.link(StepDocument(stepId, id))
    }

    fun links(repairId: Long) = dao.links(repairId)
    fun setLinked(link: StepDocument, linked: Boolean) = launch { if (linked) dao.link(link) else dao.unlink(link) }

    fun addRepair(name: String) = launch { dao.insert(Repair(name = name)) }
    fun rename(repair: Repair, name: String) = launch { dao.update(repair.copy(name = name)) }
    fun delete(repair: Repair) = launch {
        stopAudio()
        val files = dao.filesForRepair(repair.id) + dao.audioForRepair(repair.id) +
            dao.rebuildForRepair(repair.id) +
            dao.items(repair.id).first().map { it.photo } +
            dao.entries(repair.id).first().flatMap { it.photoList }
        dao.delete(repair)
        photos.delete(files)
    }

    /** A stepId of 0 starts a new step. */
    fun savePhoto(repairId: Long, stepId: Long, file: String) = launch {
        val id = if (stepId == 0L) dao.insert(Step(repairId = repairId, position = dao.nextPosition(repairId))) else stepId
        dao.insert(Photo(stepId = id, file = file))
    }
    fun update(step: Step) = launch { dao.update(step) }
    fun delete(item: StepWithPhotos) = launch {
        dao.unlinkItems(item.step.id)
        dao.delete(item.step)
        audio.stopPlaying()
        photos.delete(item.photos.map { it.file } + item.step.audio + item.step.rebuild)
    }
    fun update(photo: Photo) = launch { dao.update(photo) }
    fun stopAudio() {
        audio.stopPlaying()
        audio.stopRecording()?.let { (step, file) -> launch { dao.setAudio(step, file) } }
    }
    fun removeAudio(step: Step) = launch {
        audio.stopPlaying()
        dao.setAudio(step.id, "")
        photos.delete(listOf(step.audio))
    }
    fun swap(a: Step, b: Step) = launch { dao.swap(a, b) }
    fun resetDone(repairId: Long) = launch { dao.resetDone(repairId) }

    private fun launch(block: suspend () -> Unit) { viewModelScope.launch { block() } }
}
