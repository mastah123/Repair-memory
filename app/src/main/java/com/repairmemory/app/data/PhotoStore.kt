package com.repairmemory.app.data

import android.content.Context
import android.net.Uri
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
    fun delete(names: List<String>) = names.filter { it.isNotEmpty() }.forEach { file(it).delete() }
}
