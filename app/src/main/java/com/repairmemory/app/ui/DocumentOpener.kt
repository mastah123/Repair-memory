package com.repairmemory.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.webkit.MimeTypeMap
import com.repairmemory.app.RepairViewModel
import com.repairmemory.app.data.LogEntry

/** Opens an attached file in whichever viewer the phone has. */
fun openDocument(context: Context, model: RepairViewModel, entry: LogEntry) {
    val file = entry.photoList.firstOrNull() ?: return
    val type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.substringAfterLast('.')) ?: "*/*"
    val intent = Intent(Intent.ACTION_VIEW).setDataAndType(model.photos.uri(file), type)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        model.message = "No app on this phone can open that file"
    }
}
