package dev.nyawit.feature.settings.launcher

import dev.nyawit.core.ui.mvi.Transition

/** Pure state transitions for the Default Launcher settings screen. */
fun reduceDefaultLauncher(
    state: DefaultLauncherState,
    intent: DefaultLauncherIntent,
): Transition<DefaultLauncherState, DefaultLauncherEffect> = when (intent) {
    DefaultLauncherIntent.Started,
    DefaultLauncherIntent.Stopped,
    DefaultLauncherIntent.Refresh,
    -> Transition(state)

    DefaultLauncherIntent.RequestSystemDefault -> Transition(
        state = state.copy(message = null),
        effect = DefaultLauncherEffect.LaunchSystemDefaultPicker,
    )

    DefaultLauncherIntent.OpenAccessibilitySettings -> Transition(
        state = state.copy(message = null),
        effect = DefaultLauncherEffect.OpenAccessibilitySettings,
    )

    DefaultLauncherIntent.ToggleOverrideHome -> Transition(
        state = state.copy(
            status = state.status.copy(
                overrideHomeEnabled = !state.status.overrideHomeEnabled,
            ),
        ),
    )

    DefaultLauncherIntent.SystemDefaultResult -> Transition(
        state = state.copy(message = null),
    )

    DefaultLauncherIntent.NoSystemDialogAvailable -> Transition(
        state = state.copy(message = DefaultLauncherMessage.NO_SYSTEM_DIALOG),
    )

    DefaultLauncherIntent.DismissMessage -> Transition(
        state = state.copy(message = null),
    )
}
