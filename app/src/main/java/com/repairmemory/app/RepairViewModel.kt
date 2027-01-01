package com.repairmemory.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.repairmemory.app.data.*
import kotlinx.coroutines.launch

class RepairViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Room.databaseBuilder(app, AppDatabase::class.java, "repairs.db")
        .addMigrations(MIGRATION_1_2).build().dao()
    val photos = PhotoStore(app)
    val audio = AudioNotes(app)
    val repairs = dao.repairs()
    fun steps(repairId: Long) = dao.steps(repairId)

    fun addRepair(name: String) = launch { dao.insert(Repair(name = name)) }
    fun rename(repair: Repair, name: String) = launch { dao.update(repair.copy(name = name)) }
    fun delete(repair: Repair) = launch {
        stopAudio()
        val files = dao.filesForRepair(repair.id) + dao.audioForRepair(repair.id)
        dao.delete(repair)
        photos.delete(files)
    }

    /** A stepId of 0 starts a new step. */
    fun savePhoto(repairId: Long, stepId: Long, file: String) = launch {
        val id = if (stepId == 0L) dao.insert(Step(repairId = repairId)) else stepId
        dao.insert(Photo(stepId = id, file = file))
    }
    fun update(step: Step) = launch { dao.update(step) }
    fun delete(item: StepWithPhotos) = launch {
        dao.delete(item.step)
        audio.stopPlaying()
        photos.delete(item.photos.map { it.file } + item.step.audio)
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
    fun resetDone(repairId: Long) = launch { dao.resetDone(repairId) }

    private fun launch(block: suspend () -> Unit) { viewModelScope.launch { block() } }
}
