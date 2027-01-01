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
    fun delete(names: List<String>) = names.filter { it.isNotEmpty() }.forEach { file(it).delete() }
}
