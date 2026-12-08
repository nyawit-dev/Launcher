package dev.nyawit.platform.apps

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.drawable.Drawable
import androidx.core.content.res.ResourcesCompat
import dev.nyawit.domain.apps.IconPackInfo
import dev.nyawit.domain.apps.IconPackStore
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Discovers installed ADW/Nova-compatible icon packs and resolves themed app icons
 * from each pack's `appfilter.xml`.
 */
class AndroidIconPackStore(context: Context) : IconPackStore {

    private val packageManager = context.applicationContext.packageManager
    private val appFilterCache = ConcurrentHashMap<String, Map<String, String>>()

    @Suppress("DEPRECATION")
    override fun listIconPacks(): List<IconPackInfo> {
        val packsByPackage = LinkedHashMap<String, IconPackInfo>()
        THEME_ACTIONS.forEach { action ->
            val matches = runCatching {
                packageManager.queryIntentActivities(Intent(action), 0)
            }.getOrDefault(emptyList())

            matches.forEach { resolveInfo ->
                val packageName = resolveInfo.activityInfo?.packageName ?: return@forEach
                if (packageName !in packsByPackage) {
                    val label = runCatching {
                        resolveInfo.loadLabel(packageManager).toString().trim()
                    }.getOrNull()?.takeIf { it.isNotEmpty() } ?: packageName
                    packsByPackage[packageName] = IconPackInfo(
                        packageName = packageName,
                        label = label,
                    )
                }
            }
        }
        return packsByPackage.values.sortedWith(
            compareBy<IconPackInfo> { it.label.lowercase(Locale.getDefault()) }
                .thenBy { it.packageName },
        )
    }

    /**
     * Resolves a themed [Drawable] for [componentPackage]/[componentActivity] from [packPackage],
     * caching the parsed `appfilter.xml` mapping per pack.
     */
    fun loadIconFromPack(
        packPackage: String,
        componentPackage: String,
        componentActivity: String,
    ): Drawable? {
        if (packPackage.isBlank()) return null
        val packResources = runCatching {
            packageManager.getResourcesForApplication(packPackage)
        }.getOrNull() ?: return null

        val appFilter = appFilterCache.getOrPut(packPackage) {
            loadAppFilter(packPackage, packResources)
        }
        if (appFilter.isEmpty()) return null

        val drawableName = findDrawableName(appFilter, componentPackage, componentActivity)
            ?: return null
        val drawableResId = packResources.getIdentifier(drawableName, "drawable", packPackage)
        if (drawableResId == 0) return null

        return runCatching { ResourcesCompat.getDrawable(packResources, drawableResId, null) }.getOrNull()
    }

    private fun loadAppFilter(packPackage: String, resources: Resources): Map<String, String> {
        runCatching {
            resources.assets.open(APP_FILTER_ASSET).use { stream ->
                val parser = XmlPullParserFactory.newInstance().newPullParser().apply {
                    setInput(stream, null)
                }
                return parseAppFilter(parser)
            }
        }

        val xmlResId = resources.getIdentifier(APP_FILTER_XML_NAME, "xml", packPackage)
        if (xmlResId != 0) {
            runCatching {
                resources.getXml(xmlResId).use { parser ->
                    return parseAppFilter(parser)
                }
            }
        }
        return emptyMap()
    }

    private fun findDrawableName(
        appFilter: Map<String, String>,
        componentPackage: String,
        componentActivity: String,
    ): String? {
        appFilter["ComponentInfo{$componentPackage/$componentActivity}"]?.let { return it }

        if (componentActivity.startsWith(".")) {
            appFilter["ComponentInfo{$componentPackage/$componentPackage$componentActivity}"]?.let { return it }
        } else if (componentActivity.startsWith("$componentPackage.")) {
            val shortName = componentActivity.removePrefix(componentPackage)
            appFilter["ComponentInfo{$componentPackage/$shortName}"]?.let { return it }
        }
        return null
    }

    internal companion object {
        private val THEME_ACTIONS = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
        )
        private const val APP_FILTER_ASSET = "appfilter.xml"
        private const val APP_FILTER_XML_NAME = "appfilter"

        internal fun parseAppFilter(parser: XmlPullParser): Map<String, String> {
            val entries = HashMap<String, String>()
            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                    val component = parser.getAttributeValue(null, "component")?.trim()
                    val drawable = parser.getAttributeValue(null, "drawable")?.trim()
                    if (!component.isNullOrEmpty() && !drawable.isNullOrEmpty()) {
                        entries[component] = drawable
                    }
                }
                eventType = parser.next()
            }
            return entries
        }
    }
}
