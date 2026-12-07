package dev.nyawit.domain.apps

/** High-level category reported by Android's package metadata. */
enum class AppCategory {
    GAME,
    MEDIA,
    OTHER,
}

/**
 * One app the launcher can open, as the device lists it.
 */
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    /** Whether it declares a TV entry (`LEANBACK_LAUNCHER`), rather than only a phone one. */
    val tvApp: Boolean,
    val versionName: String = "",
    val description: String? = null,
    val appCategory: AppCategory = AppCategory.OTHER,
    val firstInstallTime: Long = 0L,
) {
    /** Names this app among all of them: the package and the activity. */
    val key: String get() = "$packageName/$activityName"
}
