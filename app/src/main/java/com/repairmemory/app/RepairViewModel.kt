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
    fun delete(item: Item) = launch { dao.delete(item) }
    fun setDone(repair: Repair, done: Boolean) = launch { dao.update(repair.copy(done = done)) }

    fun saveRebuild(stepId: Long, file: String) = launch {
        val old = dao.rebuildOf(stepId).orEmpty()
        dao.setRebuild(stepId, file)
        photos.delete(listOf(old))
    }
    fun exportPdf(repair: Repair, uri: Uri) = transfer("PDF saved", "Couldn't save the PDF") {
        val out = requireNotNull(getApplication<Application>().contentResolver.openOutputStream(uri, "wt"))
        val steps = dao.steps(repair.id).first()
        val items = dao.items(repair.id).first()
        out.use { PdfExport(photos).write(repair, steps, items, it) }
    }

    fun addRepair(name: String) = launch { dao.insert(Repair(name = name)) }
    fun rename(repair: Repair, name: String) = launch { dao.update(repair.copy(name = name)) }
    fun delete(repair: Repair) = launch {
        stopAudio()
        val files = dao.filesForRepair(repair.id) + dao.audioForRepair(repair.id) +
            dao.rebuildForRepair(repair.id)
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
