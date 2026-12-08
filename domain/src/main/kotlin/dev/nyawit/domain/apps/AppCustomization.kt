package dev.nyawit.domain.apps

/**
 * What the user changed about one app: custom display name, hidden state, pinned state,
 * manual [Category] override, last launch timestamp, and optional custom artwork paths.
 */
data class AppCustomization(
    val name: String? = null,
    val hidden: Boolean = false,
    val pinned: Boolean = false,
    val categoryOverride: Category? = null,
    val lastOpenedAt: Long = 0L,
    val customIconPath: String? = null,
    val customBannerPath: String? = null,
)
