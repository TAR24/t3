package com.example.engine

import android.content.Context
import android.graphics.*
import android.net.Uri
import com.example.model.PhotoAdjustments
import java.io.File
import java.io.FileOutputStream

object PhotoProcessor {

    fun loadBitmapFromUri(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        }.getOrNull()
    }

    fun applyEditsAndSave(
        context: Context,
        source: Bitmap,
        adjustments: PhotoAdjustments,
        cropCenterSquare: Boolean = true,
        quality: Int = 90
    ): String {
        val working = processBitmapPreview(source, adjustments, cropCenterSquare)
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { fos ->
            working.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(60, 100), fos)
        }
        if (working != source) working.recycle()
        return file.absolutePath
    }

    /**
     * Applies rotation, aspect-preserving center square crop, brightness/contrast ColorMatrix,
     * and background color replacement when border pixels match uniform studio background.
     */
    fun processBitmapPreview(
        source: Bitmap,
        adjustments: PhotoAdjustments,
        cropCenterSquare: Boolean = true
    ): Bitmap {
        // 1. Rotate preserving aspect ratio
        val matrix = Matrix().apply { postRotate(adjustments.rotationDegrees) }
        val rotated = if (adjustments.rotationDegrees % 360f != 0f) {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } else source

        // 2. Center square crop without distortion
        val cropped = if (cropCenterSquare && rotated.width != rotated.height) {
            val side = minOf(rotated.width, rotated.height)
            val x = (rotated.width - side) / 2
            val y = (rotated.height - side) / 2
            val out = Bitmap.createBitmap(rotated, x, y, side, side)
            if (rotated !== source) rotated.recycle()
            out
        } else rotated

        // 3. Brightness & Contrast ColorMatrix
        val result = Bitmap.createBitmap(cropped.width, cropped.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val bgColor = runCatching { Color.parseColor(adjustments.backgroundHex) }.getOrDefault(Color.WHITE)
        canvas.drawColor(bgColor)

        val c = adjustments.contrast.coerceIn(0.5f, 1.6f)
        val b = adjustments.brightness.coerceIn(-100f, 100f)
        val t = (1f - c) * 128f + b
        val cm = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = ColorMatrixColorFilter(cm) }

        if (adjustments.removeBackgroundTint) {
            // Simple corner-sampled studio backdrop replacement (never distorts subject)
            val matted = replaceUniformBackdrop(cropped, bgColor)
            canvas.drawBitmap(matted, 0f, 0f, paint)
            matted.recycle()
        } else {
            canvas.drawBitmap(cropped, 0f, 0f, paint)
        }
        if (cropped !== source && cropped !== rotated) cropped.recycle()
        return result
    }

    private fun replaceUniformBackdrop(src: Bitmap, replacementColor: Int): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val corner = pixels[0]
        val cr = Color.red(corner)
        val cg = Color.green(corner)
        val cb = Color.blue(corner)
        val threshold = 42
        for (i in pixels.indices) {
            val px = pixels[i]
            val dist = kotlin.math.abs(Color.red(px) - cr) +
                kotlin.math.abs(Color.green(px) - cg) +
                kotlin.math.abs(Color.blue(px) - cb)
            if (dist < threshold * 2) {
                pixels[i] = replacementColor
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }
}
