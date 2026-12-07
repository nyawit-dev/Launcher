package dev.nyawit.core.ui.designsystem

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import dev.nyawit.core.ui.R
import dev.nyawit.domain.appearance.ThemeStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Returns the bundled CC0 / Public Domain default background drawable for [style].
 */
@DrawableRes
fun styleBackdropResource(style: ThemeStyle): Int = when (style) {
    ThemeStyle.DEFAULT_DARK -> R.drawable.bg_default_dark
    ThemeStyle.AMOLED_BLACK -> R.drawable.bg_amoled_black
    ThemeStyle.NORDIC_FROST -> R.drawable.bg_nordic_frost
    ThemeStyle.GLASS_DARK -> R.drawable.bg_glass_dark
    ThemeStyle.CINEMA_NOIR -> R.drawable.bg_cinema_noir
    ThemeStyle.COMIC_DARK -> R.drawable.bg_comic_dark
    ThemeStyle.CYBER_NEON -> R.drawable.bg_cyber_neon
    ThemeStyle.RETRO_ARCADE -> R.drawable.bg_retro_arcade
    ThemeStyle.ANTARIKSA -> R.drawable.bg_antariksa
    ThemeStyle.SAWIT_ESTATE -> R.drawable.bg_sawit_estate
    ThemeStyle.SUNSET_LOUNGE -> R.drawable.bg_sunset_lounge
    ThemeStyle.AQUA_LIQUID -> R.drawable.bg_aqua_liquid
    ThemeStyle.DEFAULT_LIGHT -> R.drawable.bg_default_light
    ThemeStyle.NORDIC_SNOW -> R.drawable.bg_nordic_snow
    ThemeStyle.GLASS_LIGHT -> R.drawable.bg_glass_light
    ThemeStyle.CRYSTAL_PRISM -> R.drawable.bg_crystal_prism
    ThemeStyle.COMIC_LIGHT -> R.drawable.bg_comic_light
    ThemeStyle.WARM_PARCHMENT -> R.drawable.bg_warm_parchment
    ThemeStyle.MINT_BREEZE -> R.drawable.bg_mint_breeze
    ThemeStyle.SUNSET_DAY -> R.drawable.bg_sunset_day
}

private object StyleBackdropCache {
    // Bounded memory caches: 24 small thumbnails (~5 MB total) and 3 full 720p backdrops (~11 MB max).
    val thumbnails = LruCache<String, ImageBitmap>(24)
    val fulls = LruCache<String, ImageBitmap>(3)
}

@Composable
internal fun rememberStyleBackdropBitmap(
    style: ThemeStyle,
    thumbnail: Boolean,
    blurDp: Int,
): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    val effectiveBlur = if (thumbnail) 0 else blurDp.coerceIn(0, 24)
    val key = "${style.name}@$thumbnail@$effectiveBlur"
    val cache = if (thumbnail) StyleBackdropCache.thumbnails else StyleBackdropCache.fulls

    var bitmap by remember(key) { mutableStateOf(cache.get(key)) }

    LaunchedEffect(key) {
        if (bitmap == null) {
            val loaded = decodeStyleBackdrop(context, style, thumbnail, effectiveBlur)
            if (loaded != null) {
                cache.put(key, loaded)
                bitmap = loaded
            }
        }
    }

    return bitmap
}

private suspend fun decodeStyleBackdrop(
    context: Context,
    style: ThemeStyle,
    thumbnail: Boolean,
    blurDp: Int,
): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val options = BitmapFactory.Options().apply {
            inSampleSize = if (thumbnail) 4 else 1
        }
        val decoded = BitmapFactory.decodeResource(
            context.resources,
            styleBackdropResource(style),
            options,
        ) ?: return@withContext null

        val result = if (blurDp > 0) blurBackdrop(decoded, blurDp) else decoded
        result.asImageBitmap()
    }.getOrNull()
}

private fun blurBackdrop(source: Bitmap, radiusDp: Int): Bitmap {
    val scale = 4
    val w = (source.width / scale).coerceAtLeast(16)
    val h = (source.height / scale).coerceAtLeast(16)
    val small = Bitmap.createScaledBitmap(source, w, h, true)
    val r = (radiusDp / 3).coerceIn(1, 8)
    val pixels = IntArray(w * h)
    small.getPixels(pixels, 0, w, 0, 0, w, h)
    val out = IntArray(maxOf(w, h))
    val div = r * 2 + 1
    repeat(2) {
        for (y in 0 until h) {
            val row = y * w
            var rSum = 0; var gSum = 0; var bSum = 0
            for (k in -r..r) {
                val c = pixels[row + k.coerceIn(0, w - 1)]
                rSum += (c shr 16) and 0xFF; gSum += (c shr 8) and 0xFF; bSum += c and 0xFF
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
        for (x in 0 until w) {
            var rSum = 0; var gSum = 0; var bSum = 0
            for (k in -r..r) {
                val c = pixels[k.coerceIn(0, h - 1) * w + x]
                rSum += (c shr 16) and 0xFF; gSum += (c shr 8) and 0xFF; bSum += c and 0xFF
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
    return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
}
