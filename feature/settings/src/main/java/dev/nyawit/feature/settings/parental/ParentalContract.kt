package dev.nyawit.feature.settings.parental

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.domain.security.ParentalControlConfig

enum class PinDialogMode {
    SET_NEW,
    CONFIRM_NEW,
    VERIFY_FOR_CHANGE,
    VERIFY_FOR_REMOVE,
}

enum class PinDialogError {
    INCORRECT_PIN,
    PIN_MISMATCH,
}

@Immutable
data class ParentalState(
    val config: ParentalControlConfig = ParentalControlConfig(),
    val apps: List<InstalledApp> = emptyList(),
    val loading: Boolean = true,
    val pinDialogMode: PinDialogMode? = null,
    val pinInput: String = "",
    val pendingPin: String? = null,
    val pinError: PinDialogError? = null,
) : UiState

sealed interface ParentalIntent : UiIntent {
    data object Started : ParentalIntent
    data object Stopped : ParentalIntent
    data object SetPinClicked : ParentalIntent
    data object ChangePinClicked : ParentalIntent
    data object RemovePinClicked : ParentalIntent
    data object PinDialogDismissed : ParentalIntent
    data class PinDigitEntered(val digit: Int) : ParentalIntent
    data object PinBackspaceClicked : ParentalIntent
    data class PinVerificationResult(val verified: Boolean) : ParentalIntent
    data object KidModeToggled : ParentalIntent
    data object LockSettingsToggled : ParentalIntent
    data class AppLockToggled(val key: String) : ParentalIntent
}

sealed interface ParentalEffect : UiEffect {
    data class SavePin(val pin: String) : ParentalEffect
    data object ClearPin : ParentalEffect
    data class VerifyPin(val pin: String, val mode: PinDialogMode) : ParentalEffect
}
