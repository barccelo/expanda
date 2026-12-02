package dev.diego.expanda.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

/** Only exposes generated clipboard files through a narrow, non-exported provider. */
class SnippetImageFileProvider : FileProvider()

internal object SnippetImageFiles {
    fun importPng(context: Context, uri: Uri): String {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Not an image" }
        var sample = 1
        val maxDimension = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxDimension.toLong() / sample > ImageSnippetData.MAX_DIMENSION.toLong() * 2) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: throw IllegalArgumentException("Could not decode image")
        try {
            fun resizeTo(longest: Int) {
                val ratio = longest.toDouble() / maxOf(bitmap.width, bitmap.height)
                val scaled = Bitmap.createScaledBitmap(
                    bitmap, (bitmap.width * ratio).toInt().coerceAtLeast(1),
                    (bitmap.height * ratio).toInt().coerceAtLeast(1), true,
                )
                if (scaled !== bitmap) {
                    bitmap.recycle()
                    bitmap = scaled
                }
            }
            if (maxOf(bitmap.width, bitmap.height) > ImageSnippetData.MAX_DIMENSION) {
                resizeTo(ImageSnippetData.MAX_DIMENSION)
            }
            repeat(12) {
                val bytes = ByteArrayOutputStream().use { output ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                    output.toByteArray()
                }
                if (bytes.size <= ImageSnippetData.MAX_BYTES) return ImageSnippetData.encode(bytes)
                val longest = maxOf(bitmap.width, bitmap.height)
                if (longest <= 1) throw IllegalArgumentException("Image could not be compressed")
                resizeTo((longest * 0.75).toInt().coerceAtLeast(1))
            }
            throw IllegalArgumentException("Image could not be compressed")
        } finally {
            bitmap.recycle()
        }
    }

    fun preview(encoded: String): Bitmap? {
        val bytes = ImageSnippetData.decode(encoded)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    fun clipboardUri(context: Context, encoded: String): Uri {
        val bytes = ImageSnippetData.decode(encoded)
        val directory = File(context.cacheDir, "snippet-images").apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L
        directory.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { it.delete() }
        val file = File(directory, "${UUID.randomUUID()}.png")
        file.writeBytes(bytes)
        return FileProvider.getUriForFile(context, "${context.packageName}.snippet-images", file)
    }
}
