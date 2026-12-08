package dev.nyawit.platform.pictures

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.provider.DocumentsContract
import dev.nyawit.domain.pictures.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads TV-sized wallpapers from either picked device URIs or built-in [WallpaperPreset]s,
 * applying optional software blur across all supported Android TV API levels (24+).
 */
class WallpaperImages(context: Context) {

    private val appContext = context.applicationContext

    @Volatile
    private var cachedKey: String? = null

    @Volatile
    private var cachedBitmap: Bitmap? = null

    fun clearCache() {
        cachedKey = null
        cachedBitmap = null
    }

    suspend fun listFolderImages(treeUri: String): List<String> = withContext(Dispatchers.IO) {
        runCatching {
            val parsedTreeUri = Uri.parse(treeUri)
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    parsedTreeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val treeDocumentId = DocumentsContract.getTreeDocumentId(parsedTreeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(parsedTreeUri, treeDocumentId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
            )
            val images = mutableListOf<String>()
            appContext.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                if (idIdx >= 0 && mimeIdx >= 0) {
                    while (cursor.moveToNext()) {
                        val docId = cursor.getString(idIdx) ?: continue
                        val mimeType = cursor.getString(mimeIdx) ?: continue
                        if (mimeType.startsWith("image/", ignoreCase = true)) {
                            images += DocumentsContract.buildDocumentUriUsingTree(parsedTreeUri, docId).toString()
                        }
                    }
                }
            }
            images
        }.getOrDefault(emptyList())
    }

    suspend fun load(uri: String, blurRadiusDp: Int = 0): Bitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "$uri@$blurRadiusDp"
        if (cacheKey == cachedKey && cachedBitmap != null) return@withContext cachedBitmap

        val decoded = WallpaperPreset.fromUri(uri)?.let { preset ->
            renderPreset(preset)
        } ?: decodeUri(uri)

        val processed = if (decoded != null && blurRadiusDp > 0) {
            blurBitmap(decoded, blurRadiusDp)
        } else {
            decoded
        }

        if (processed != null) {
            cachedKey = cacheKey
            cachedBitmap = processed
        }
        processed
    }

    private fun decodeUri(uri: String): Bitmap? = runCatching {
        val parsed = Uri.parse(uri)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(parsed)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, MAX_WIDTH, MAX_HEIGHT)
        }
        appContext.contentResolver.openInputStream(parsed)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }
    }.getOrNull()

    private fun renderPreset(preset: WallpaperPreset): Bitmap {
        val width = 1280
        val height = 720
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        when (preset) {
            WallpaperPreset.AURORA -> {
                paint.shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(0xFF07131A.toInt(), 0xFF0B2530.toInt(), 0xFF101927.toInt()),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

                paint.shader = RadialGradient(
                    width * 0.25f, height * 0.22f, width * 0.45f,
                    0x7710B981, 0x0010B981, Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

                paint.shader = RadialGradient(
                    width * 0.78f, height * 0.72f, width * 0.48f,
                    0x6638BDF8, 0x0038BDF8, Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            }

            WallpaperPreset.MIDNIGHT -> {
                paint.shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    intArrayOf(0xFF090D16.toInt(), 0xFF111827.toInt(), 0xFF07090F.toInt()),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

                paint.shader = RadialGradient(
                    width * 0.68f, height * 0.30f, width * 0.42f,
                    0x55818CF8, 0x00818CF8, Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            }

            WallpaperPreset.HORIZON -> {
                paint.shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(0xFF1B1020.toInt(), 0xFF33182B.toInt(), 0xFF12101B.toInt()),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

                paint.shader = RadialGradient(
                    width * 0.50f, height * 0.85f, width * 0.55f,
                    0x66F59E0B, 0x00F59E0B, Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            }

            WallpaperPreset.GRID -> {
                paint.shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    intArrayOf(0xFF0B1211.toInt(), 0xFF12211D.toInt(), 0xFF080D0C.toInt()),
                    null,
                    Shader.TileMode.CLAMP,
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

                val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0x2234D399
                    strokeWidth = 1.5f
                }
                val step = 64f
                var x = 0f
                while (x <= width) {
                    canvas.drawLine(x, 0f, x, height.toFloat(), linePaint)
                    x += step
                }
                var y = 0f
                while (y <= height) {
                    canvas.drawLine(0f, y, width.toFloat(), y, linePaint)
                    y += step
                }
            }
        }
        return bitmap
    }

    private fun blurBitmap(source: Bitmap, radiusDp: Int): Bitmap {
        // Downscale before running two separable box passes for fast smooth blur on TV hardware.
        val scale = 4
        val w = (source.width / scale).coerceAtLeast(16)
        val h = (source.height / scale).coerceAtLeast(16)
        val small = Bitmap.createScaledBitmap(source, w, h, true)
        val radius = (radiusDp / 3).coerceIn(1, 10)
        val pixels = IntArray(w * h)
        small.getPixels(pixels, 0, w, 0, 0, w, h)
        repeat(2) {
            boxBlurHorizontal(pixels, w, h, radius)
            boxBlurVertical(pixels, w, h, radius)
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun boxBlurHorizontal(pixels: IntArray, w: Int, h: Int, r: Int) {
        val out = IntArray(w)
        val div = r * 2 + 1
        for (y in 0 until h) {
            val row = y * w
            var rSum = 0
            var gSum = 0
            var bSum = 0
            for (k in -r..r) {
                val c = pixels[row + k.coerceIn(0, w - 1)]
                rSum += (c shr 16) and 0xFF
                gSum += (c shr 8) and 0xFF
                bSum += c and 0xFF
            }
            for (x in 0 until w) {
                out[x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                val next = pixels[row + (x + r + 1).coerceAtMost(w - 1)]
                val prev = pixels[row + (x - r).coerceAtLeast(0)]
                rSum += ((next shr 16) and 0xFF) - ((prev shr 16) and 0xFF)
                gSum += ((next shr 8) and 0xFF) - ((prev shr 8) and 0xFF)
                bSum += (next and 0xFF) - (prev and 0xFF)
            }
            System.arraycopy(out, 0, pixels, row, w)
        }
    }

    private fun boxBlurVertical(pixels: IntArray, w: Int, h: Int, r: Int) {
        val out = IntArray(h)
        val div = r * 2 + 1
        for (x in 0 until w) {
            var rSum = 0
            var gSum = 0
            var bSum = 0
            for (k in -r..r) {
                val c = pixels[k.coerceIn(0, h - 1) * w + x]
                rSum += (c shr 16) and 0xFF
                gSum += (c shr 8) and 0xFF
                bSum += c and 0xFF
            }
            for (y in 0 until h) {
                out[y] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                val next = pixels[(y + r + 1).coerceAtMost(h - 1) * w + x]
                val prev = pixels[(y - r).coerceAtLeast(0) * w + x]
                rSum += ((next shr 16) and 0xFF) - ((prev shr 16) and 0xFF)
                gSum += ((next shr 8) and 0xFF) - ((prev shr 8) and 0xFF)
                bSum += (next and 0xFF) - (prev and 0xFF)
            }
            for (y in 0 until h) {
                pixels[y * w + x] = out[y]
            }
        }
    }

    private fun sampleSize(width: Int, height: Int, maxWidth: Int, maxHeight: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= maxWidth || height / (sample * 2) >= maxHeight) sample *= 2
        return sample
    }

    private companion object {
        const val MAX_WIDTH = 1920
        const val MAX_HEIGHT = 1080
    }
}
