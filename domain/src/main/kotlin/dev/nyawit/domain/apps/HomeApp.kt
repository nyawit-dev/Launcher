package dev.nyawit.domain.apps

/** One app as the home screen shows it: the installed app, named and categorized as the user chose. */
data class HomeApp(
    val app: InstalledApp,
    val name: String,
    val pinned: Boolean = false,
    val categoryOverride: Category? = null,
    val lastOpenedAt: Long = 0L,
) {
    val key: String get() = app.key

    val tvApp: Boolean get() = app.tvApp

    val versionName: String get() = app.versionName

    val description: String? get() = app.description

    val appCategory: AppCategory get() = app.appCategory

    val firstInstallTime: Long get() = app.firstInstallTime

    /** Returns true when installed within [windowMillis] of [nowMillis] and never opened yet. */
    fun isNew(nowMillis: Long, windowMillis: Long = SEVEN_DAYS_MILLIS): Boolean =
        firstInstallTime > 0L &&
            lastOpenedAt == 0L &&
            nowMillis >= firstInstallTime &&
            (nowMillis - firstInstallTime) <= windowMillis

    private companion object {
        const val SEVEN_DAYS_MILLIS = 7L * 24L * 60L * 60L * 1000L
    }
}
