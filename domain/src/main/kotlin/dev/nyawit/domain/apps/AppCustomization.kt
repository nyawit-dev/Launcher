package dev.nyawit.domain.apps

/**
 * What the user changed about one app: custom display name, hidden state, pinned state,
 * manual [Category] override, and last launch timestamp in epoch millis.
 */
data class AppCustomization(
    val name: String? = null,
    val hidden: Boolean = false,
    val pinned: Boolean = false,
    val categoryOverride: Category? = null,
    val lastOpenedAt: Long = 0L,
)
