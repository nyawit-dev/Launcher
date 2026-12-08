package dev.nyawit.platform.apps

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream

/**
 * Cached app icon and optional Android TV banner loaded from custom artwork files/URIs,
 * an optional [AndroidIconPackStore], or [PackageManager]. Scaled to TV-safe dimensions so memory
 * stays small on low-RAM boxes.
 */
data class AppArtwork(
    val icon: Bitmap?,
    val banner: Bitmap?,
)

class AppArtworks(
    context: Context,
    private val iconPackStore: AndroidIconPackStore?,
) {

    constructor(context: Context) : this(context, null)

    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager
    private val cache = LruCache<String, AppArtwork>(MAX_ENTRIES)

    fun peek(
        packageName: String,
        activityName: String,
        customIconPath: String? = null,
        customBannerPath: String? = null,
        iconPackPackage: String? = null,
    ): AppArtwork? = cache.get(cacheKey(packageName, activityName, customIconPath, customBannerPath, iconPackPackage))

    fun clearCache() {
        cache.evictAll()
    }

    fun invalidate(packageName: String, activityName: String) {
        val prefix = "$packageName/$activityName|"
        val legacyKey = "$packageName/$activityName"
        cache.snapshot().keys.forEach { key ->
            if (key == legacyKey || key.startsWith(prefix)) {
                cache.remove(key)
            }
        }
    }

    suspend fun load(packageName: String, activityName: String): AppArtwork =
        load(
            packageName = packageName,
            activityName = activityName,
            customIconPath = null,
            customBannerPath = null,
            iconPackPackage = null,
        )

    suspend fun load(
        packageName: String,
        activityName: String,
        customIconPath: String?,
        customBannerPath: String?,
        iconPackPackage: String?,
    ): AppArtwork {
        val key = cacheKey(packageName, activityName, customIconPath, customBannerPath, iconPackPackage)
        cache.get(key)?.let { return it }

        val loaded = withContext(Dispatchers.IO) {
            val component = ComponentName(packageName, activityName)

            val customBanner = customBannerPath
                ?.takeIf { it.isNotBlank() }
                ?.let { decodeBitmapFromPathOrUri(it, MAX_BANNER_WIDTH, MAX_BANNER_HEIGHT) }
            val bannerBitmap = customBanner ?: run {
                val bannerDrawable = runCatching { packageManager.getActivityBanner(component) }.getOrNull()
                    ?: runCatching { packageManager.getApplicationBanner(packageName) }.getOrNull()
                bannerDrawable?.toScaledBitmap(MAX_BANNER_WIDTH, MAX_BANNER_HEIGHT)
            }

            val customIcon = customIconPath
                ?.takeIf { it.isNotBlank() }
                ?.let { decodeBitmapFromPathOrUri(it, MAX_ICON_WIDTH, MAX_ICON_HEIGHT) }
            val iconBitmap = customIcon ?: run {
                val packDrawable = iconPackPackage
                    ?.takeIf { it.isNotBlank() }
                    ?.let { pack -> iconPackStore?.loadIconFromPack(pack, packageName, activityName) }
                val iconDrawable = packDrawable
                    ?: runCatching { packageManager.getActivityIcon(component) }.getOrNull()
                    ?: runCatching { packageManager.getApplicationIcon(packageName) }.getOrNull()
                    ?: runCatching { packageManager.defaultActivityIcon }.getOrNull()
                iconDrawable?.toScaledBitmap(MAX_ICON_WIDTH, MAX_ICON_HEIGHT)
            }

            AppArtwork(
                icon = iconBitmap,
                banner = bannerBitmap,
            )
        }
        cache.put(key, loaded)
        return loaded
    }

    suspend fun saveCustomArtwork(key: String, sourceUri: String, isBanner: Boolean): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val maxWidth = if (isBanner) MAX_BANNER_WIDTH else MAX_ICON_WIDTH
                val maxHeight = if (isBanner) MAX_BANNER_HEIGHT else MAX_ICON_HEIGHT
                val decoded = decodeBitmapFromPathOrUri(sourceUri, maxWidth, maxHeight) ?: return@runCatching null

                val dir = File(appContext.filesDir, ARTWORKS_DIR).apply { mkdirs() }
                val safeKey = key.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val kind = if (isBanner) "banner" else "icon"
                val outFile = File(dir, "${safeKey}_${kind}_${System.currentTimeMillis()}.png")

                FileOutputStream(outFile).use { stream ->
                    check(decoded.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                        "Failed to compress custom artwork"
                    }
                }
                outFile.absolutePath
            }.getOrNull()
        }

    fun deleteCustomArtwork(path: String?) {
        if (path.isNullOrBlank() || path.startsWith("content://")) return
        runCatching {
            val file = File(path)
            if (file.isFile) {
                file.delete()
            }
        }
    }

    private fun cacheKey(
        packageName: String,
        activityName: String,
        customIconPath: String?,
        customBannerPath: String?,
        iconPackPackage: String?,
    ): String =
        "$packageName/$activityName|${iconPackPackage.orEmpty()}|${customIconPath.orEmpty()}|${customBannerPath.orEmpty()}"

    private fun decodeBitmapFromPathOrUri(pathOrUri: String, maxWidth: Int, maxHeight: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openStream(pathOrUri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val options = BitmapFactory.Options().apply {
                inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxWidth, maxHeight)
            }
            val decoded = openStream(pathOrUri)?.use { BitmapFactory.decodeStream(it, null, options) }
                ?: return null
            decoded.scaleToFit(maxWidth, maxHeight).also { scaled ->
                if (scaled !== decoded) decoded.recycle()
            }
        }.getOrNull()
    }

    private fun openStream(pathOrUri: String): InputStream? {
        val parsed = Uri.parse(pathOrUri)
        return if (parsed.scheme.isNullOrBlank()) {
            FileInputStream(File(pathOrUri))
        } else {
            appContext.contentResolver.openInputStream(parsed)
        }
    }

    private fun Bitmap.scaleToFit(maxWidth: Int, maxHeight: Int): Bitmap {
        val scale = minOf(maxWidth.toFloat() / width, maxHeight.toFloat() / height, 1f)
        val targetW = (width * scale).toInt().coerceAtLeast(1)
        val targetH = (height * scale).toInt().coerceAtLeast(1)
        if (targetW == width && targetH == height) return this
        return Bitmap.createScaledBitmap(this, targetW, targetH, true)
    }

    private fun sampleSize(width: Int, height: Int, maxWidth: Int, maxHeight: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= maxWidth || height / (sample * 2) >= maxHeight) sample *= 2
        return sample
    }

    private fun Drawable.toScaledBitmap(maxWidth: Int, maxHeight: Int): Bitmap? {
        return runCatching {
            if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
                val src = bitmap
                val scale = minOf(maxWidth.toFloat() / src.width, maxHeight.toFloat() / src.height, 1f)
                val targetW = (src.width * scale).toInt().coerceAtLeast(1)
                val targetH = (src.height * scale).toInt().coerceAtLeast(1)
                if (targetW == src.width && targetH == src.height) return@runCatching src
                return@runCatching Bitmap.createScaledBitmap(src, targetW, targetH, true)
            }

            val width = intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(maxWidth) ?: maxWidth
            val height = intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(maxHeight) ?: maxHeight
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            setBounds(0, 0, canvas.width, canvas.height)
            draw(canvas)
            bitmap
        }.getOrNull()
    }

    private companion object {
        const val ARTWORKS_DIR = "custom_artworks"
        const val MAX_ENTRIES = 96
        const val MAX_ICON_WIDTH = 160
        const val MAX_ICON_HEIGHT = 160
        const val MAX_BANNER_WIDTH = 360
        const val MAX_BANNER_HEIGHT = 200
    }
}
