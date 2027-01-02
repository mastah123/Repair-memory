package com.repairmemory.app.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.first

/** Copies the reusable parts of a repair: steps, parts, tools and documents. */
suspend fun duplicateRepair(db: AppDatabase, store: PhotoStore, source: Repair, name: String, status: String) {
    val dao = db.dao()
    val copies = mutableListOf<String>()
    fun copy(file: String) = store.duplicate(file).also { copies += it }
    try {
        db.withTransaction {
            val repairId = dao.insert(
                Repair(
                    name = name, status = status, category = source.category,
                    maker = source.maker, model = source.model
                )
            )
            val stepIds = mutableMapOf<Long, Long>()
            dao.steps(source.id).first().forEach { (step, photos) ->
                val id = dao.insert(
                    step.copy(
                        id = 0, repairId = repairId, done = false, skipped = false,
                        rebuild = "", audio = copy(step.audio)
                    )
                )
                stepIds[step.id] = id
                photos.forEach {
                    val file = copy(it.file)
                    if (file.isNotEmpty()) dao.insert(it.copy(id = 0, stepId = id, file = file))
                }
            }
            dao.items(source.id).first().forEach {
                dao.insert(
                    it.copy(
                        id = 0, repairId = repairId, stepId = stepIds[it.stepId] ?: 0,
                        checked = false, missing = false, state = "", photo = copy(it.photo)
                    )
                )
            }
            dao.entries(source.id).first().filter { it.kind == "Document" }.forEach {
                val id = dao.insert(it.copy(id = 0, repairId = repairId, photos = copy(it.photos)))
                dao.links(source.id).first().filter { link -> link.entryId == it.id }.forEach { link ->
                    stepIds[link.stepId]?.let { step -> dao.link(StepDocument(step, id)) }
                }
            }
        }
    } catch (e: Exception) {
        store.delete(copies)
        throw e
    }
}
