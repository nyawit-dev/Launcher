package dev.nyawit.platform.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import dev.nyawit.domain.apps.AppCategory
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.domain.apps.InstalledApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * [InstalledApps] backed by PackageManager. Needs the manifest's `<queries>` on API 30+.
 *
 * Changes come from [LauncherApps.Callback], which Android calls on the main thread, and are
 * watched only while the apps are observed: a hidden home screen costs nothing.
 */
class PackageManagerInstalledApps(context: Context) : InstalledApps {

    private val appContext = context.applicationContext

    private val packageManager = appContext.packageManager

    private val launcherApps = appContext.getSystemService(LauncherApps::class.java)

    private val cacheLock = Any()

    @Volatile
    private var cachedApps: List<InstalledApp>? = null

    override fun observe(): Flow<List<InstalledApp>> = callbackFlow {
        // PackageManager reads run on IO and are cached: the callbacks arrive on the main
        // thread, but a full re-read there is what made page entries jank. Every collector
        // shares the cached list until a package change invalidates it.
        fun reload() {
            launch(Dispatchers.IO) {
                val apps = synchronized(cacheLock) {
                    cachedApps ?: readApps().also { cachedApps = it }
                }
                trySend(apps)
            }
        }

        fun invalidate() {
            synchronized(cacheLock) { cachedApps = null }
        }

        val callback = object : LauncherApps.Callback() {
            override fun onPackageAdded(packageName: String, user: UserHandle) {
                invalidate(); reload()
            }

            override fun onPackageRemoved(packageName: String, user: UserHandle) {
                invalidate(); reload()
            }

            override fun onPackageChanged(packageName: String, user: UserHandle) {
                invalidate(); reload()
            }

            override fun onPackagesAvailable(
                packageNames: Array<String>,
                user: UserHandle,
                replacing: Boolean,
            ) {
                invalidate(); reload()
            }

            override fun onPackagesUnavailable(
                packageNames: Array<String>,
                user: UserHandle,
                replacing: Boolean,
            ) {
                invalidate(); reload()
            }
        }

        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        reload()

        awaitClose { launcherApps.unregisterCallback(callback) }
    }.conflate().distinctUntilChanged()

    private fun readApps(): List<InstalledApp> {
        val tv = query(TV_LAUNCHER_INTENT, tvApp = true)
        val tvKeys = tv.mapTo(HashSet()) { it.key }
        val rest = query(LAUNCHER_INTENT, tvApp = false).filter { it.key !in tvKeys }
        return (tv + rest)
            .filter { it.packageName != appContext.packageName }
            .sortedWith(
                compareByDescending<InstalledApp> { it.tvApp }
                    .thenBy { it.label.lowercase(Locale.getDefault()) },
            )
    }

    @Suppress("DEPRECATION")
    private fun query(intent: Intent, tvApp: Boolean): List<InstalledApp> =
        packageManager.queryIntentActivities(intent, 0).mapNotNull { resolveInfo ->
            resolveInfo.activityInfo?.let { activity ->
                val appInfo = activity.applicationInfo
                val packageInfo = runCatching { packageManager.getPackageInfo(activity.packageName, 0) }.getOrNull()
                val versionName = packageInfo?.versionName.orEmpty()
                val firstInstallTime = packageInfo?.firstInstallTime ?: 0L
                val description = runCatching {
                    appInfo?.loadDescription(packageManager)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
                }.getOrNull()
                InstalledApp(
                    packageName = activity.packageName,
                    activityName = activity.name,
                    label = resolveInfo.loadLabel(packageManager).toString(),
                    tvApp = tvApp,
                    versionName = versionName,
                    description = description,
                    appCategory = classifyApp(appInfo),
                    firstInstallTime = firstInstallTime,
                )
            }
        }

    @Suppress("DEPRECATION")
    private fun classifyApp(appInfo: ApplicationInfo?): AppCategory {
        if (appInfo == null) return AppCategory.OTHER
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) return AppCategory.GAME
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> AppCategory.GAME
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_IMAGE,
                ApplicationInfo.CATEGORY_NEWS -> AppCategory.MEDIA
                else -> AppCategory.OTHER
            }
        }
        return AppCategory.OTHER
    }

    private companion object {
        val TV_LAUNCHER_INTENT: Intent =
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)

        val LAUNCHER_INTENT: Intent =
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    }
}
