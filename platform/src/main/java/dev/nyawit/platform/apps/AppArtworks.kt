package dev.nyawit.platform.apps

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Cached app icon and optional Android TV banner loaded from [PackageManager] without any
 * extra permissions. Scaled to TV-safe dimensions so memory stays small on low-RAM boxes.
 */
data class AppArtwork(
    val icon: Bitmap?,
    val banner: Bitmap?,
)

class AppArtworks(context: Context) {

    private val packageManager = context.applicationContext.packageManager
    private val cache = LruCache<String, AppArtwork>(MAX_ENTRIES)

    fun peek(packageName: String, activityName: String): AppArtwork? =
        cache.get("$packageName/$activityName")

    suspend fun load(packageName: String, activityName: String): AppArtwork {
        val key = "$packageName/$activityName"
        cache.get(key)?.let { return it }

        val loaded = withContext(Dispatchers.IO) {
            val component = ComponentName(packageName, activityName)
            val bannerDrawable = runCatching { packageManager.getActivityBanner(component) }.getOrNull()
                ?: runCatching { packageManager.getApplicationBanner(packageName) }.getOrNull()
            val iconDrawable = runCatching { packageManager.getActivityIcon(component) }.getOrNull()
                ?: runCatching { packageManager.getApplicationIcon(packageName) }.getOrNull()
                ?: runCatching { packageManager.defaultActivityIcon }.getOrNull()

            AppArtwork(
                icon = iconDrawable?.toScaledBitmap(MAX_ICON_WIDTH, MAX_ICON_HEIGHT),
                banner = bannerDrawable?.toScaledBitmap(MAX_BANNER_WIDTH, MAX_BANNER_HEIGHT),
            )
        }
        cache.put(key, loaded)
        return loaded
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
        const val MAX_ENTRIES = 96
        const val MAX_ICON_WIDTH = 160
        const val MAX_ICON_HEIGHT = 160
        const val MAX_BANNER_WIDTH = 360
        const val MAX_BANNER_HEIGHT = 200
    }
}
