package dev.nyawit.domain.apps

import kotlinx.coroutines.flow.Flow

/**
 * Port: what the user changed about each app, by [InstalledApp.key], kept on the device.
 * [observe] emits the changes now and again whenever one is made.
 */
interface AppCustomizations {

    fun observe(): Flow<Map<String, AppCustomization>>

    fun setHidden(key: String, hidden: Boolean)

    /** Gives the app a name of the user's; null goes back to the app's own. */
    fun rename(key: String, name: String?)

    fun setPinned(key: String, pinned: Boolean)

    /** Assigns a manual category override for Home filtering; null restores system detection. */
    fun setCategory(key: String, category: Category?)

    /** Records when the user launched this app so Recent sorting can prioritize it. */
    fun recordLaunch(key: String, timestampMillis: Long)

    /** Sets or clears a custom app icon path/URI for [key]. */
    fun setCustomIcon(key: String, path: String?) {}

    /** Sets or clears a custom TV banner path/URI for [key]. */
    fun setCustomBanner(key: String, path: String?) {}
}
