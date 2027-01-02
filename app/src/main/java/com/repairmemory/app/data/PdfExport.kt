package com.repairmemory.app.data

import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.media.ExifInterface
import android.text.StaticLayout
import android.text.TextPaint
import com.repairmemory.app.decodeMarks
import java.io.File
import java.io.OutputStream
import kotlin.math.*

private const val WIDTH = 595
private const val HEIGHT = 842
private const val MARGIN = 40f

/** Writes a repair as an A4 PDF. */
class PdfExport(private val store: PhotoStore) {
    private val doc = PdfDocument()
    private var page: PdfDocument.Page? = null
    private var y = MARGIN
    private var number = 0

    fun write(repair: Repair, steps: List<StepWithPhotos>, items: List<Item>, entries: List<LogEntry>, out: OutputStream) {
        try {
            text(repair.name, 20f)
            listOf(
                "Repair outcome" to repair.status, "Category" to repair.category, "Manufacturer" to repair.maker,
                "Model" to repair.model, "Serial number" to repair.serial,
                "Initial condition" to repair.initialCondition, "Final condition" to repair.finalCondition
            ).filter { it.second.isNotEmpty() }.forEach { text("${it.first}: ${it.second}") }
            if (items.isNotEmpty()) text("Parts and tools", 14f)
            items.forEach {
                val kind = if (it.tool) "Tool" else if (it.screw) "Screw" else "Part"
                val extra = listOf(it.details, it.state, if (it.missing) "MISSING" else "", it.notes)
                    .filter(String::isNotEmpty).joinToString(", ")
                text("$kind: ${it.quantity} x ${it.name}" + if (extra.isEmpty()) "" else " ($extra)")
                if (it.photo.isNotEmpty()) photo(store.file(it.photo), "")
            }
            steps.forEachIndexed { i, (step, photos) ->
                text("Step ${i + 1}" + if (step.warning) " (tricky)" else "", 14f)
                if (step.label.isNotEmpty()) text("Label: ${step.label}")
                if (step.note.isNotEmpty()) text(step.note)
                photos.forEach { photo(store.file(it.file), it.marks) }
                if (step.rebuild.isNotEmpty()) {
                    text("Rebuilt")
                    photo(store.file(step.rebuild), "")
                }
            }
            val date = java.text.DateFormat.getDateTimeInstance()
            listOf("Finding" to "Diagnostics", "Measurement" to "Measurements", "Action" to "Repair actions")
                .forEach { (kind, heading) ->
                    val group = entries.filter { it.kind == kind }
                    if (group.isNotEmpty()) text(heading, 14f)
                    group.forEach { e ->
                        text("${e.category}: ${e.title} (${date.format(java.util.Date(e.time))})")
                        if (kind == "Measurement") text("Expected ${e.expected} ${e.unit}, actual ${e.actual} ${e.unit}")
                        val where = listOf(e.component, e.location).filter(String::isNotEmpty).joinToString(", ")
                        if (where.isNotEmpty()) text(where)
                        entries.firstOrNull { it.id == e.linkId }?.let { text("For: ${it.category}, ${it.title}") }
                        if (e.details.isNotEmpty()) text(e.details)
                        e.photoList.forEach { photo(store.file(it), "") }
                    }
                }
            val documents = entries.filter { it.kind == "Document" }
            if (documents.isNotEmpty()) text("Attached documents", 14f)
            documents.forEach { text(it.title) }
            page?.let(doc::finishPage)
            doc.writeTo(out)
        } finally {
            doc.close()
        }
    }

    private fun canvas(height: Float): Canvas {
        if (page == null || y + height > HEIGHT - MARGIN) {
            page?.let(doc::finishPage)
            page = doc.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, ++number).create())
            y = MARGIN
        }
        return page!!.canvas
    }

    private fun text(value: String, size: Float = 11f) {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = size }
        val width = (WIDTH - 2 * MARGIN).toInt()
        val layout = StaticLayout.Builder.obtain(value, 0, value.length, paint, width).build()
        // Draw line by line so long notes can continue on the next page.
        for (line in 0 until layout.lineCount) {
            val height = (layout.getLineBottom(line) - layout.getLineTop(line)).toFloat()
            val c = canvas(height)
            val part = value.substring(layout.getLineStart(line), layout.getLineEnd(line)).trimEnd()
            c.drawText(part, MARGIN, y - paint.ascent(), paint)
            y += height
        }
        y += 6f
    }

    private fun photo(file: File, marks: String) {
        val bitmap = load(file) ?: return
        val scale = min((WIDTH - 2 * MARGIN) / bitmap.width, 320f / bitmap.height)
        val w = bitmap.width * scale
        val h = bitmap.height * scale
        val c = canvas(h)
        c.drawBitmap(bitmap, null, RectF(MARGIN, y, MARGIN + w, y + h), Paint(Paint.FILTER_BITMAP_FLAG))
        drawMarks(c, decodeMarks(marks), RectF(MARGIN, y, MARGIN + w, y + h), 1f)
        y += h + 10f
    }

    /** Loads a downscaled, upright copy of a photo. */
    private fun load(file: File): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = BitmapFactory.decodeFile(file.path, options) ?: return null
        val degrees = when (ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
