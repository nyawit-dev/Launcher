package dev.nyawit.platform.launcher

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import dev.nyawit.domain.launcher.DefaultLauncherController
import dev.nyawit.domain.launcher.DefaultLauncherStatus
import dev.nyawit.platform.preferences.changes
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.update

/**
 * Android implementation of [DefaultLauncherController] combining system Home role/resolver state,
 * [LauncherAccessibilityService] state, and the user's Home-override preference.
 */
class AndroidDefaultLauncherController(context: Context) : DefaultLauncherController {

    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceComponent = ComponentName(appContext, LauncherAccessibilityService::class.java)

    override fun observe(): Flow<DefaultLauncherStatus> =
        merge(
            preferences.changes(),
            accessibilitySettingsChanges(),
            refreshTrigger.map { },
        )
            .map { readStatus() }
            .distinctUntilChanged()

    override fun refresh() {
        notifyServiceStateChanged()
    }

    override fun openAccessibilitySettings() {
        val candidates = listOf(
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        for (candidate in candidates) {
            candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { appContext.startActivity(candidate) }.isSuccess) return
        }
    }

    override fun setOverrideHomeEnabled(enabled: Boolean) {
        preferences.edit()
            .putBoolean(KEY_OVERRIDE_HOME_ENABLED, enabled)
            .apply()
    }

    /**
     * Returns candidate intents, ordered from most direct to broadest fallback, for letting the
     * user choose Nyawit Launcher as the system Home app without ADB.
     */
    fun buildDefaultHomeIntents(): List<Intent> = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val roleManager = appContext.getSystemService(RoleManager::class.java)
                if (roleManager != null &&
                    roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                    !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                ) {
                    add(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                }
            }
        }
        add(Intent(Settings.ACTION_HOME_SETTINGS))
        add(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
        add(Intent(Settings.ACTION_SETTINGS))
    }

    private fun readStatus(): DefaultLauncherStatus {
        val resolvedHomePackage = resolveCurrentHomePackage(appContext)
        val holdsHomeRole = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                appContext.getSystemService(RoleManager::class.java)
                    ?.isRoleHeld(RoleManager.ROLE_HOME) == true
            }.getOrDefault(false)
        } else {
            false
        }
        // resolveActivity(ACTION_MAIN + CATEGORY_HOME) reflects what the Home key actually launches;
        // some Android TV ROMs hold ROLE_HOME while a higher-priority stock launcher still wins.
        val isSystemDefault = resolvedHomePackage == appContext.packageName
        val currentHome = resolvedHomePackage ?: if (holdsHomeRole) appContext.packageName else null
        val overrideHomeEnabled = preferences.getBoolean(KEY_OVERRIDE_HOME_ENABLED, true)

        return DefaultLauncherStatus(
            isSystemDefault = isSystemDefault,
            isAccessibilityEnabled = isAccessibilityServiceEnabled(),
            overrideHomeEnabled = overrideHomeEnabled,
            currentSystemHomePackage = currentHome,
        )
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val enabledInManager = runCatching {
            val manager = appContext.getSystemService(AccessibilityManager::class.java) ?: return@runCatching false
            manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { info ->
                    val serviceInfo = info.resolveInfo?.serviceInfo
                    serviceInfo?.packageName == serviceComponent.packageName &&
                        serviceInfo.name == serviceComponent.className
                }
        }.getOrDefault(false)
        if (enabledInManager) return true

        val masterEnabled = runCatching {
            Settings.Secure.getInt(appContext.contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1) == 1
        }.getOrDefault(true)
        if (!masterEnabled) return false

        val enabledServices = runCatching {
            Settings.Secure.getString(
                appContext.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            )
        }.getOrNull()

        return matchesEnabledAccessibilityService(
            enabledServicesSetting = enabledServices,
            packageName = serviceComponent.packageName,
            className = serviceComponent.className,
        )
    }

    private fun accessibilitySettingsChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(mainHandler) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        val uris = listOfNotNull(
            runCatching { Settings.Secure.getUriFor(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) }.getOrNull(),
            runCatching { Settings.Secure.getUriFor(Settings.Secure.ACCESSIBILITY_ENABLED) }.getOrNull(),
        )
        val registered = uris.count { uri ->
            runCatching {
                appContext.contentResolver.registerContentObserver(uri, false, observer)
                true
            }.getOrDefault(false)
        } > 0

        trySend(Unit)
        awaitClose {
            if (registered) {
                runCatching { appContext.contentResolver.unregisterContentObserver(observer) }
            }
        }
    }.conflate()

    companion object {
        internal const val PREFS_NAME = "default_launcher"
        internal const val KEY_OVERRIDE_HOME_ENABLED = "override_home_enabled"

        private val refreshTrigger = MutableStateFlow(0L)

        fun notifyServiceStateChanged() {
            refreshTrigger.update { it + 1L }
        }
    }
}

private const val ANDROID_FRAMEWORK_PACKAGE = "android"

internal fun resolveCurrentHomePackage(context: Context): String? {
    val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val pkg = runCatching {
        context.packageManager
            .resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo
            ?.packageName
    }.getOrNull()
    return pkg?.takeIf { it.isNotBlank() && it != ANDROID_FRAMEWORK_PACKAGE }
}

internal fun matchesEnabledAccessibilityService(
    enabledServicesSetting: String?,
    packageName: String,
    className: String,
): Boolean {
    if (enabledServicesSetting.isNullOrBlank()) return false
    val shortClass = if (className.startsWith(packageName)) {
        className.substring(packageName.length)
    } else {
        className
    }
    val expectedFull = "$packageName/$className"
    val expectedShort = "$packageName/$shortClass"
    return enabledServicesSetting.split(':').any { rawEntry ->
        val entry = rawEntry.trim()
        entry == expectedFull || entry == expectedShort
    }
}
