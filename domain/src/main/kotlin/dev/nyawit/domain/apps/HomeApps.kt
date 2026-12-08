package dev.nyawit.domain.apps

import dev.nyawit.domain.appearance.AppSortOrder
import java.util.Locale

/**
 * The apps the home screen shows: hidden apps are excluded, filtered by [category] (honoring any
 * manual category override), ordered with pinned apps first followed by [sortOrder].
 */
fun homeApps(
    installed: List<InstalledApp>,
    order: List<String>,
    customizations: Map<String, AppCustomization>,
    category: Category,
    sortOrder: AppSortOrder = AppSortOrder.CUSTOM,
    kidMode: Boolean = false,
    lockedAppKeys: Set<String> = emptySet(),
): List<HomeApp> {
    val byKey = installed.associateBy { it.key }
    val arranged = order.mapNotNull { byKey[it] }
    val arrangedKeys = arranged.mapTo(HashSet()) { it.key }
    val rest = installed.filter { it.key !in arrangedKeys }
    val baseOrdered = arranged + rest

    val filtered = baseOrdered
        .filter { customizations[it.key]?.hidden != true }
        .filter { !kidMode || it.key !in lockedAppKeys }
        .filter { app ->
            val override = customizations[app.key]?.categoryOverride ?: app.shortcut?.category
            when (category) {
                Category.ALL -> true
                Category.TV -> if (override != null) override == Category.TV else app.tvApp
                Category.GAMES -> if (override != null) override == Category.GAMES else app.appCategory == AppCategory.GAME
                Category.MEDIA -> if (override != null) override == Category.MEDIA else app.appCategory == AppCategory.MEDIA
                Category.OTHER -> if (override != null) override == Category.OTHER else app.appCategory == AppCategory.OTHER
            }
        }
        .map { app ->
            val custom = customizations[app.key]
            HomeApp(
                app = app,
                name = custom?.name ?: app.label,
                pinned = custom?.pinned == true,
                categoryOverride = custom?.categoryOverride,
                lastOpenedAt = custom?.lastOpenedAt ?: 0L,
            )
        }

    return when (sortOrder) {
        AppSortOrder.CUSTOM -> filtered.sortedWith(
            compareByDescending<HomeApp> { it.pinned },
        )

        AppSortOrder.RECENT -> filtered.sortedWith(
            compareByDescending<HomeApp> { it.pinned }
                .thenByDescending { it.lastOpenedAt }
                .thenBy { it.name.lowercase(Locale.getDefault()) },
        )

        AppSortOrder.NAME -> filtered.sortedWith(
            compareByDescending<HomeApp> { it.pinned }
                .thenBy { it.name.lowercase(Locale.getDefault()) },
        )
    }
}
