package dev.nyawit.feature.settings.appearance

import dev.nyawit.core.ui.mvi.Transition
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.ThemeStyleCategory
import dev.nyawit.domain.appearance.category

/** The appearance editor's decisions, pure: each intent makes the appearance it changes. */
fun reduceAppearance(
    state: AppearanceState,
    intent: AppearanceIntent,
): Transition<AppearanceState, AppearanceEffect> = when (intent) {
    AppearanceIntent.Started, AppearanceIntent.Stopped -> Transition(state)

    is AppearanceIntent.StyleSelected -> {
        val currentAuto = state.appearance.autoTheme
        val updatedAuto = if (currentAuto.enabled) {
            when (intent.style.category) {
                ThemeStyleCategory.LIGHT -> currentAuto.copy(dayStyle = intent.style)
                ThemeStyleCategory.DARK -> currentAuto.copy(nightStyle = intent.style)
            }
        } else {
            currentAuto
        }
        Transition(
            state.copy(
                appearance = state.appearance.copy(
                    theme = ThemeAppearance(style = intent.style),
                    autoTheme = updatedAuto,
                ),
            ),
        )
    }

    AppearanceIntent.AutoThemeToggled -> Transition(
        state.copy(
            appearance = state.appearance.copy(
                autoTheme = state.appearance.autoTheme.copy(enabled = !state.appearance.autoTheme.enabled),
            ),
        ),
    )

    AppearanceIntent.AppNamesToggled -> Transition(
        state.copy(appearance = state.appearance.copy(showAppNames = !state.appearance.showAppNames)),
    )

    is AppearanceIntent.TileSizeSelected -> Transition(
        state.copy(appearance = state.appearance.copy(tileSizeDp = intent.sizeDp)),
    )

    is AppearanceIntent.TileStyleSelected -> Transition(
        state.copy(appearance = state.appearance.copy(tileStyle = intent.tileStyle)),
    )

    is AppearanceIntent.ClockStyleSelected -> Transition(
        state.copy(appearance = state.appearance.copy(clockStyle = intent.clockStyle)),
    )

    is AppearanceIntent.HomeLayoutSelected -> Transition(
        state.copy(appearance = state.appearance.copy(homeLayout = intent.layout)),
    )

    is AppearanceIntent.SortOrderSelected -> Transition(
        state.copy(appearance = state.appearance.copy(sortOrder = intent.sortOrder)),
    )

    is AppearanceIntent.IconPackSelected -> Transition(
        state.copy(appearance = state.appearance.copy(iconPackPackage = intent.packageName)),
    )
}
