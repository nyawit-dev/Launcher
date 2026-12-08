package dev.nyawit.feature.settings.parental

import dev.nyawit.core.ui.mvi.Transition

/** Pure transitions for Parental Controls, PIN keypad flow, and per-app locks. */
fun reduceParental(
    state: ParentalState,
    intent: ParentalIntent,
): Transition<ParentalState, ParentalEffect> = when (intent) {
    ParentalIntent.Started, ParentalIntent.Stopped -> Transition(state)

    ParentalIntent.SetPinClicked -> {
        if (state.config.hasPin) {
            Transition(state)
        } else {
            Transition(
                state.copy(
                    pinDialogMode = PinDialogMode.SET_NEW,
                    pinInput = "",
                    pendingPin = null,
                    pinError = null,
                ),
            )
        }
    }

    ParentalIntent.ChangePinClicked -> {
        if (!state.config.hasPin) {
            Transition(state)
        } else {
            Transition(
                state.copy(
                    pinDialogMode = PinDialogMode.VERIFY_FOR_CHANGE,
                    pinInput = "",
                    pendingPin = null,
                    pinError = null,
                ),
            )
        }
    }

    ParentalIntent.RemovePinClicked -> {
        if (!state.config.hasPin) {
            Transition(state)
        } else {
            Transition(
                state.copy(
                    pinDialogMode = PinDialogMode.VERIFY_FOR_REMOVE,
                    pinInput = "",
                    pendingPin = null,
                    pinError = null,
                ),
            )
        }
    }

    ParentalIntent.PinDialogDismissed -> Transition(
        state.copy(
            pinDialogMode = null,
            pinInput = "",
            pendingPin = null,
            pinError = null,
        ),
    )

    ParentalIntent.PinBackspaceClicked -> {
        if (state.pinDialogMode == null) {
            Transition(state)
        } else {
            Transition(
                state.copy(
                    pinInput = state.pinInput.dropLast(1),
                    pinError = null,
                ),
            )
        }
    }

    is ParentalIntent.PinDigitEntered -> {
        val mode = state.pinDialogMode
        if (mode == null || intent.digit !in 0..9 || state.pinInput.length >= 4) {
            Transition(state)
        } else {
            val nextPin = state.pinInput + intent.digit.toString()
            if (nextPin.length < 4) {
                Transition(state.copy(pinInput = nextPin, pinError = null))
            } else {
                when (mode) {
                    PinDialogMode.SET_NEW -> Transition(
                        state.copy(
                            pinDialogMode = PinDialogMode.CONFIRM_NEW,
                            pinInput = "",
                            pendingPin = nextPin,
                            pinError = null,
                        ),
                    )

                    PinDialogMode.CONFIRM_NEW -> {
                        if (nextPin == state.pendingPin) {
                            Transition(
                                state = state.copy(
                                    pinDialogMode = null,
                                    pinInput = "",
                                    pendingPin = null,
                                    pinError = null,
                                ),
                                effect = ParentalEffect.SavePin(nextPin),
                            )
                        } else {
                            Transition(
                                state.copy(
                                    pinDialogMode = PinDialogMode.SET_NEW,
                                    pinInput = "",
                                    pendingPin = null,
                                    pinError = PinDialogError.PIN_MISMATCH,
                                ),
                            )
                        }
                    }

                    PinDialogMode.VERIFY_FOR_CHANGE,
                    PinDialogMode.VERIFY_FOR_REMOVE,
                    -> Transition(
                        state = state.copy(pinInput = nextPin, pinError = null),
                        effect = ParentalEffect.VerifyPin(nextPin, mode),
                    )
                }
            }
        }
    }

    is ParentalIntent.PinVerificationResult -> {
        when (state.pinDialogMode) {
            PinDialogMode.VERIFY_FOR_CHANGE -> {
                if (intent.verified) {
                    Transition(
                        state.copy(
                            pinDialogMode = PinDialogMode.SET_NEW,
                            pinInput = "",
                            pendingPin = null,
                            pinError = null,
                        ),
                    )
                } else {
                    Transition(state.copy(pinInput = "", pinError = PinDialogError.INCORRECT_PIN))
                }
            }

            PinDialogMode.VERIFY_FOR_REMOVE -> {
                if (intent.verified) {
                    Transition(
                        state = state.copy(
                            pinDialogMode = null,
                            pinInput = "",
                            pendingPin = null,
                            pinError = null,
                        ),
                        effect = ParentalEffect.ClearPin,
                    )
                } else {
                    Transition(state.copy(pinInput = "", pinError = PinDialogError.INCORRECT_PIN))
                }
            }

            else -> Transition(state)
        }
    }

    ParentalIntent.KidModeToggled -> {
        if (!state.config.hasPin) {
            Transition(state)
        } else {
            Transition(
                state.copy(config = state.config.copy(kidMode = !state.config.kidMode)),
            )
        }
    }

    ParentalIntent.LockSettingsToggled -> {
        if (!state.config.hasPin) {
            Transition(state)
        } else {
            Transition(
                state.copy(config = state.config.copy(lockSettings = !state.config.lockSettings)),
            )
        }
    }

    is ParentalIntent.AppLockToggled -> {
        val current = state.config.lockedAppKeys
        val updated = if (intent.key in current) current - intent.key else current + intent.key
        Transition(state.copy(config = state.config.copy(lockedAppKeys = updated)))
    }
}
