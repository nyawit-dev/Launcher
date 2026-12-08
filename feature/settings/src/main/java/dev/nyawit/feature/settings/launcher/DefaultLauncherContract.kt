package dev.nyawit.feature.settings.launcher

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState
import dev.nyawit.domain.launcher.DefaultLauncherStatus

/** Transient notice shown when the system Home chooser cannot be opened. */
enum class DefaultLauncherMessage {
    NO_SYSTEM_DIALOG,
}

@Immutable
data class DefaultLauncherState(
    val status: DefaultLauncherStatus = DefaultLauncherStatus(),
    val message: DefaultLauncherMessage? = null,
) : UiState

sealed interface DefaultLauncherIntent : UiIntent {
    data object Started : DefaultLauncherIntent
    data object Stopped : DefaultLauncherIntent
    data object Refresh : DefaultLauncherIntent
    data object RequestSystemDefault : DefaultLauncherIntent
    data object OpenAccessibilitySettings : DefaultLauncherIntent
    data object ToggleOverrideHome : DefaultLauncherIntent
    data object SystemDefaultResult : DefaultLauncherIntent
    data object NoSystemDialogAvailable : DefaultLauncherIntent
    data object DismissMessage : DefaultLauncherIntent
}

sealed interface DefaultLauncherEffect : UiEffect {
    data object LaunchSystemDefaultPicker : DefaultLauncherEffect
    data object OpenAccessibilitySettings : DefaultLauncherEffect
}
