package dev.nyawit.feature.settings

import dev.nyawit.core.ui.mvi.Transition

/** Choosing an app marks it at once; the stored value comes back and settles it. */
fun reduceAutoStart(
    state: AutoStartState,
    intent: AutoStartIntent,
): Transition<AutoStartState, AutoStartEffect> = when (intent) {
    AutoStartIntent.Started, AutoStartIntent.Stopped -> Transition(state)
    is AutoStartIntent.AppSelected -> Transition(state.copy(chosen = intent.packageName))
}
