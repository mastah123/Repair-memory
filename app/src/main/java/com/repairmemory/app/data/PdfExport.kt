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

    fun write(repair: Repair, steps: List<StepWithPhotos>, items: List<Item>, out: OutputStream) {
        try {
            text(repair.name, 20f)
            if (items.isNotEmpty()) text("Parts and tools", 14f)
            items.forEach { text("${if (it.tool) "Tool" else "Part"}: ${it.name}") }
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
        val red = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.RED
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        decodeMarks(marks).forEach { m ->
            val x1 = MARGIN + m.x1 * w
            val y1 = y + m.y1 * h
            val x2 = MARGIN + m.x2 * w
            val y2 = y + m.y2 * h
            if (m.circle) c.drawOval(RectF(min(x1, x2), min(y1, y2), max(x1, x2), max(y1, y2)), red)
            else {
                c.drawLine(x1, y1, x2, y2, red)
                val angle = atan2(y2 - y1, x2 - x1)
                for (turn in listOf(2.6f, -2.6f)) {
                    c.drawLine(x2, y2, x2 + cos(angle + turn) * 12f, y2 + sin(angle + turn) * 12f, red)
                }
            }
        }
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
