package com.hacaton.metroai.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File

object ImageUtils {

    private const val MAX_WIDTH = 1280
    private const val MAX_HEIGHT = 1280
    private const val QUALITY = 85
    private const val MAX_BYTES = 500 * 1024 // 500 KB

    /**
     * Сжимает изображение, сохраняя читаемость. Записывает в файл и возвращает base64.
     */
    fun compressAndEncode(file: File): String? {
        val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null
        val (width, height) = scaleDimensions(bitmap.width, bitmap.height)
        val scaled = Bitmap.createScaledBitmap(bitmap, width, height, true)
        if (scaled != bitmap) bitmap.recycle()

        var quality = QUALITY
        var output = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, output)
        while (output.size() > MAX_BYTES && quality > 30) {
            output.reset()
            quality -= 10
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, output)
        }
        val bytes = output.toByteArray()
        scaled.recycle()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun compressToFile(input: File, output: File): Boolean {
        val bitmap = BitmapFactory.decodeFile(input.absolutePath) ?: return false
        val (width, height) = scaleDimensions(bitmap.width, bitmap.height)
        val scaled = Bitmap.createScaledBitmap(bitmap, width, height, true)
        if (scaled != bitmap) bitmap.recycle()

        var quality = QUALITY
        var success = false
        val out = java.io.FileOutputStream(output)
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        out.close()
        if (output.length() <= MAX_BYTES) success = true
        else {
            output.delete()
            var q = quality - 10
            while (q >= 30) {
                val o2 = java.io.FileOutputStream(output)
                scaled.compress(Bitmap.CompressFormat.JPEG, q, o2)
                o2.close()
                if (output.length() <= MAX_BYTES) { success = true; break }
                output.delete()
                q -= 10
            }
        }
        scaled.recycle()
        return success
    }

    private fun scaleDimensions(w: Int, h: Int): Pair<Int, Int> {
        if (w <= MAX_WIDTH && h <= MAX_HEIGHT) return w to h
        val ratio = minOf(MAX_WIDTH.toDouble() / w, MAX_HEIGHT.toDouble() / h)
        return (w * ratio).toInt() to (h * ratio).toInt()
    }
}
