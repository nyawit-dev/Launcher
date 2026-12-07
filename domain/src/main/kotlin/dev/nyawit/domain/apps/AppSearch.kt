package dev.nyawit.domain.apps

/**
 * The apps whose name or package matches [query], case-insensitively; every app for a blank
 * query.
 */
fun searchApps(apps: List<InstalledApp>, query: String): List<InstalledApp> {
    val asked = query.trim()
    if (asked.isEmpty()) return apps
    return apps.filter {
        it.label.contains(asked, ignoreCase = true) || it.packageName.contains(asked, ignoreCase = true)
    }
}
