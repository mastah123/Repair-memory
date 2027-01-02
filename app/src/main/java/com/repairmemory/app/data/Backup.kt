package com.repairmemory.app.data

import androidx.room.withTransaction
import com.repairmemory.app.isMediaEntry
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Zip layout: data.json plus media/<file name>. Import only adds, never overwrites. */
class Backup(private val db: AppDatabase, private val store: PhotoStore) {
    private val dao = db.dao()

    suspend fun export(out: OutputStream, only: Long = 0) = ZipOutputStream(out).use { zip ->
        val media = mutableListOf<String>()
        val repairs = JSONArray()
        dao.repairs().first().reversed().filter { only == 0L || it.id == only }.forEach { r ->
            val steps = JSONArray()
            val links = dao.links(r.id).first()
            val logged = dao.entries(r.id).first()
            val ordered = dao.steps(r.id).first()
            ordered.forEach { (s, photos) ->
                val list = JSONArray()
                photos.forEach {
                    media += it.file
                    list.put(JSONObject().put("file", it.file).put("marks", it.marks))
                }
                if (s.audio.isNotEmpty()) media += s.audio
                if (s.rebuild.isNotEmpty()) media += s.rebuild
                steps.put(
                    JSONObject().put("note", s.note).put("label", s.label).put("done", s.done)
                        .put("warning", s.warning).put("audio", s.audio).put("rebuild", s.rebuild).put("skipped", s.skipped).put(
                        "documents",
                        JSONArray(links.filter { it.stepId == s.id }.map { link ->
                            logged.indexOfFirst { it.id == link.entryId }
                        })
                    ).put("photos", list)
                )
            }
            val items = JSONArray()
            dao.items(r.id).first().forEach {
                if (it.photo.isNotEmpty()) media += it.photo
                items.put(
                    JSONObject().put("name", it.name).put("tool", it.tool).put("checked", it.checked)
                        .put("screw", it.screw).put("quantity", it.quantity).put("details", it.details)
                        .put("state", it.state).put("notes", it.notes).put("photo", it.photo)
                        .put("missing", it.missing)
                        .put("step", ordered.indexOfFirst { s -> s.step.id == it.stepId })
                )
            }
            val log = dao.entries(r.id).first()
            val entries = JSONArray()
            log.forEach { e ->
                media += e.photoList
                entries.put(
                    JSONObject().put("kind", e.kind).put("category", e.category).put("title", e.title)
                        .put("details", e.details).put("expected", e.expected).put("actual", e.actual)
                        .put("unit", e.unit).put("component", e.component).put("location", e.location)
                        .put("photos", e.photos).put("time", e.time)
                        .put("link", log.indexOfFirst { it.id == e.linkId })
                )
            }
            repairs.put(
                JSONObject().put("name", r.name).put("done", r.done).put("steps", steps).put("items", items).put("status", r.status).put("created", r.created)
                    .put("completed", r.completed).put("maker", r.maker)
                    .put("model", r.model)
                    .put("serial", r.serial)
                    .put("category", r.category)
                    .put("initialCondition", r.initialCondition)
                    .put("finalCondition", r.finalCondition).put("entries", entries)
            )
        }
        val checksums = JSONObject()
        media.map(store::file).filter { it.exists() }.forEach { checksums.put(it.name, sha256(it)) }
        zip.putNextEntry(ZipEntry("data.json"))
        zip.write(JSONObject().put("version", 1).put("repairs", repairs).put("checksums", checksums).toString().toByteArray())
        media.map(store::file).filter { it.exists() }.forEach { file ->
            zip.putNextEntry(ZipEntry("media/${file.name}"))
            file.inputStream().use { it.copyTo(zip) }
        }
    }

    /** Returns the number of repairs added. Throws if the file is not a valid backup. */
    suspend fun import(input: InputStream): Int {
        val names = mutableMapOf<String, String>()
        var json: String? = null
        try {
            ZipInputStream(input).use { zip ->
                generateSequence { zip.nextEntry }.forEach { entry ->
                    if (entry.name == "data.json") json = zip.readBytes().decodeToString()
                    else if (isMediaEntry(entry.name)) {
                        val old = entry.name.removePrefix("media/")
                        val name = store.newName().substringBeforeLast('.') + "." + old.substringAfterLast('.')
                        names[old] = name
                        store.file(name).outputStream().use { zip.copyTo(it) }
                    }
                }
            }
            val root = JSONObject(requireNotNull(json))
            require(root.getInt("version") == 1)
            // Backups made before checksums were added have none to verify.
            root.optJSONObject("checksums")?.let { sums ->
                sums.keys().forEach { old ->
                    val copy = requireNotNull(names[old]) { "A file is missing" }
                    require(sha256(store.file(copy)) == sums.getString(old)) { "A file is damaged" }
                }
            }
            return db.withTransaction { insert(root.getJSONArray("repairs"), names) }
        } catch (e: Exception) {
            store.delete(names.values.toList())
            throw e
        }
    }

    private suspend fun insert(repairs: JSONArray, names: Map<String, String>): Int {
        repairs.objects().forEach { r ->
            val repairId = dao.insert(
                Repair(
                    name = r.getString("name"), done = r.getBoolean("done"),
                    status = r.optString("status", if (r.getBoolean("done")) "Completed" else "In progress"),
                    created = r.optLong("created"), completed = r.optLong("completed"),
                    maker = r.optString("maker"), model = r.optString("model"), serial = r.optString("serial"), category = r.optString("category"), initialCondition = r.optString("initialCondition"), finalCondition = r.optString("finalCondition")
                )
            )
            val stepIds = r.getJSONArray("steps").objects().map { s ->
                val stepId = dao.insert(
                    Step(
                        repairId = repairId, note = s.getString("note"), label = s.getString("label"),
                        done = s.getBoolean("done"), warning = s.getBoolean("warning"),
                        audio = names[s.getString("audio")].orEmpty(),
                        rebuild = names[s.optString("rebuild")].orEmpty(),
                        position = dao.nextPosition(repairId), skipped = s.optBoolean("skipped")
                    )
                )
                s.getJSONArray("photos").objects().forEach { p ->
                    names[p.getString("file")]?.let {
                        dao.insert(Photo(stepId = stepId, file = it, marks = p.getString("marks")))
                    }
                }
                stepId
            }
            val entryIds = mutableListOf<Long>()
            val links = mutableListOf<Pair<LogEntry, Int>>()
            r.optJSONArray("entries")?.objects()?.forEach { e ->
                val entry = LogEntry(
                    repairId = repairId, kind = e.getString("kind"), category = e.getString("category"),
                    title = e.optString("title"), details = e.optString("details"),
                    expected = e.optString("expected"), actual = e.optString("actual"),
                    unit = e.optString("unit"), component = e.optString("component"),
                    location = e.optString("location"), time = e.getLong("time"),
                    photos = e.optString("photos").split(";").mapNotNull { names[it] }.joinToString(";")
                )
                val id = dao.insert(entry)
                entryIds += id
                links += entry.copy(id = id) to e.optInt("link", -1)
            }
            links.forEach { (entry, link) ->
                entryIds.getOrNull(link)?.let { dao.update(entry.copy(linkId = it)) }
            }
            r.getJSONArray("steps").objects().forEachIndexed { index, s ->
                val documents = s.optJSONArray("documents") ?: return@forEachIndexed
                val step = stepIds.getOrNull(index) ?: return@forEachIndexed
                (0 until documents.length()).forEach { i ->
                    entryIds.getOrNull(documents.getInt(i))?.let { dao.link(StepDocument(step, it)) }
                }
            }
            r.getJSONArray("items").objects().forEach {
                dao.insert(
                    Item(
                        repairId = repairId, name = it.getString("name"),
                        tool = it.getBoolean("tool"), checked = it.getBoolean("checked"),
                        screw = it.optBoolean("screw"), quantity = it.optInt("quantity", 1),
                        details = it.optString("details"), state = it.optString("state"),
                        notes = it.optString("notes"), missing = it.optBoolean("missing"),
                        photo = names[it.optString("photo")].orEmpty(),
                        stepId = stepIds.getOrNull(it.optInt("step", -1)) ?: 0
                    )
                )
            }
        }
        return repairs.length()
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }
}
