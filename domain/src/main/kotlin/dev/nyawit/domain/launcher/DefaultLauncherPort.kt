package dev.nyawit.domain.launcher

import kotlinx.coroutines.flow.Flow

/** Status of how the launcher handles the TV Home button (system default and/or Accessibility override). */
data class DefaultLauncherStatus(
    val isSystemDefault: Boolean = false,
    val isAccessibilityEnabled: Boolean = false,
    val overrideHomeEnabled: Boolean = true,
    val currentSystemHomePackage: String? = null,
)

/**
 * Port: observes default-launcher & Accessibility override status and opens the system screens
 * needed to switch the Home app without ADB.
 */
interface DefaultLauncherController {
    fun observe(): Flow<DefaultLauncherStatus>
    fun refresh()
    fun openAccessibilitySettings()
    fun setOverrideHomeEnabled(enabled: Boolean)
}

private val KNOWN_STOCK_TV_LAUNCHERS = setOf(
    "com.google.android.tvlauncher",
    "com.google.android.leanbacklauncher",
    "com.google.android.apps.tv.launcherx",
    "com.amazon.tv.launcher",
    "com.amazon.firetv.launcher",
    "com.xiaomi.mitv.tvhome",
    "com.mitv.tvhome",
)

/** Returns true when [packageName] is a known stock Android TV / Google TV / Fire TV launcher. */
fun isStockTvLauncherPackage(packageName: String?): Boolean =
    packageName != null && packageName in KNOWN_STOCK_TV_LAUNCHERS
