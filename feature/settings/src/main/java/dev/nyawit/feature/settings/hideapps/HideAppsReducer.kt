package dev.nyawit.feature.settings.hideapps

import dev.nyawit.core.ui.mvi.Transition

/** A toggle changes the hidden set at once; the stored value comes back and settles it. */
fun reduceHideApps(
    state: HideAppsState,
    intent: HideAppsIntent,
): Transition<HideAppsState, HideAppsEffect> = when (intent) {
    HideAppsIntent.Started, HideAppsIntent.Stopped -> Transition(state)

    is HideAppsIntent.Toggled -> Transition(
        state.copy(
            hidden = if (intent.key in state.hidden) state.hidden - intent.key else state.hidden + intent.key,
        ),
    )
}
