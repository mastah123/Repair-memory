package com.repairmemory.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

class PhotoStore(private val context: Context) {
    private val dir = File(context.filesDir, "photos").apply { mkdirs() }
    fun newName() = "${UUID.randomUUID()}.jpg"
    fun file(name: String) = File(dir, name)
    fun uri(name: String): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.files", file(name))
    /** Copies a picked picture into app storage and returns its name. */
    fun copyFrom(source: Uri): String? {
        val name = newName()
        val ok = runCatching {
            context.contentResolver.openInputStream(source)!!.use { input ->
                file(name).outputStream().use { input.copyTo(it) }
            }
        }.isSuccess
        if (!ok) file(name).delete()
        return name.takeIf { ok }
    }
    /** Copies a stored file under a new name, keeping its extension. */
    fun duplicate(name: String): String {
        if (name.isEmpty() || !file(name).exists()) return ""
        val copy = newName().substringBeforeLast('.') + "." + name.substringAfterLast('.')
        file(name).copyTo(file(copy))
        return copy
    }
    /** Copies a picked document and returns its display name and stored name. */
    fun importDocument(source: Uri): Pair<String, String>? = runCatching {
        val resolver = context.contentResolver
        val title = resolver.query(source, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "Document"
        val extension = title.substringAfterLast('.', "").lowercase()
            .filter { it in 'a'..'z' || it in '0'..'9' }.take(8).ifEmpty { "bin" }
        val name = newName().substringBeforeLast('.') + "." + extension
        try {
            resolver.openInputStream(source)!!.use { input -> file(name).outputStream().use { input.copyTo(it) } }
        } catch (e: Exception) {
            file(name).delete()
            throw e
        }
        title to name
    }.getOrNull()
    fun delete(names: List<String>) = names.filter { it.isNotEmpty() }.forEach { file(it).delete() }
}
