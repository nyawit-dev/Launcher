package dev.nyawit.feature.settings.parental

import dev.nyawit.domain.security.ParentalControlConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParentalReducerTest {

    @Test
    fun `kid mode and lock settings cannot be toggled without a PIN`() {
        val noPin = ParentalState(config = ParentalControlConfig(pinHash = null))

        val kidAttempt = reduceParental(noPin, ParentalIntent.KidModeToggled).state
        val lockAttempt = reduceParental(noPin, ParentalIntent.LockSettingsToggled).state

        assertFalse(kidAttempt.config.kidMode)
        assertFalse(lockAttempt.config.lockSettings)
    }

    @Test
    fun `kid mode and lock settings toggle when PIN is set`() {
        val withPin = ParentalState(config = ParentalControlConfig(pinHash = "hash"))

        val kidOn = reduceParental(withPin, ParentalIntent.KidModeToggled).state
        assertTrue(kidOn.config.kidMode)

        val lockOn = reduceParental(kidOn, ParentalIntent.LockSettingsToggled).state
        assertTrue(lockOn.config.lockSettings)
    }

    @Test
    fun `set PIN flow requires confirmation and emits SavePin on match`() {
        var state = reduceParental(ParentalState(), ParentalIntent.SetPinClicked).state
        assertEquals(PinDialogMode.SET_NEW, state.pinDialogMode)

        listOf(1, 2, 3).forEach { digit ->
            state = reduceParental(state, ParentalIntent.PinDigitEntered(digit)).state
        }
        assertEquals("123", state.pinInput)
        assertEquals(PinDialogMode.SET_NEW, state.pinDialogMode)

        // Backspace removes last digit
        state = reduceParental(state, ParentalIntent.PinBackspaceClicked).state
        assertEquals("12", state.pinInput)

        state = reduceParental(state, ParentalIntent.PinDigitEntered(3)).state
        state = reduceParental(state, ParentalIntent.PinDigitEntered(4)).state
        assertEquals(PinDialogMode.CONFIRM_NEW, state.pinDialogMode)
        assertEquals("1234", state.pendingPin)
        assertEquals("", state.pinInput)

        // Confirm with matching PIN
        listOf(1, 2, 3).forEach { digit ->
            state = reduceParental(state, ParentalIntent.PinDigitEntered(digit)).state
        }
        val finalTransition = reduceParental(state, ParentalIntent.PinDigitEntered(4))
        assertNull(finalTransition.state.pinDialogMode)
        assertEquals(ParentalEffect.SavePin("1234"), finalTransition.effect)
    }

    @Test
    fun `mismatched confirmation resets to SET_NEW with error`() {
        var state = reduceParental(ParentalState(), ParentalIntent.SetPinClicked).state
        listOf(1, 2, 3, 4).forEach { digit ->
            state = reduceParental(state, ParentalIntent.PinDigitEntered(digit)).state
        }
        assertEquals(PinDialogMode.CONFIRM_NEW, state.pinDialogMode)

        listOf(9, 9, 9, 9).forEach { digit ->
            state = reduceParental(state, ParentalIntent.PinDigitEntered(digit)).state
        }
        assertEquals(PinDialogMode.SET_NEW, state.pinDialogMode)
        assertEquals(PinDialogError.PIN_MISMATCH, state.pinError)
        assertEquals("", state.pinInput)
    }

    @Test
    fun `change PIN verifies current PIN then transitions to SET_NEW`() {
        val withPin = ParentalState(config = ParentalControlConfig(pinHash = "hash"))
        var state = reduceParental(withPin, ParentalIntent.ChangePinClicked).state
        assertEquals(PinDialogMode.VERIFY_FOR_CHANGE, state.pinDialogMode)

        listOf(1, 2, 3).forEach { digit ->
            state = reduceParental(state, ParentalIntent.PinDigitEntered(digit)).state
        }
        val verifyTransition = reduceParental(state, ParentalIntent.PinDigitEntered(4))
        assertEquals(ParentalEffect.VerifyPin("1234", PinDialogMode.VERIFY_FOR_CHANGE), verifyTransition.effect)

        val failed = reduceParental(verifyTransition.state, ParentalIntent.PinVerificationResult(false)).state
        assertEquals(PinDialogMode.VERIFY_FOR_CHANGE, failed.pinDialogMode)
        assertEquals(PinDialogError.INCORRECT_PIN, failed.pinError)
        assertEquals("", failed.pinInput)

        val verified = reduceParental(verifyTransition.state, ParentalIntent.PinVerificationResult(true)).state
        assertEquals(PinDialogMode.SET_NEW, verified.pinDialogMode)
        assertNull(verified.pinError)
    }

    @Test
    fun `remove PIN verifies current PIN then emits ClearPin`() {
        val withPin = ParentalState(config = ParentalControlConfig(pinHash = "hash"))
        var state = reduceParental(withPin, ParentalIntent.RemovePinClicked).state
        assertEquals(PinDialogMode.VERIFY_FOR_REMOVE, state.pinDialogMode)

        listOf(1, 2, 3).forEach { digit ->
            state = reduceParental(state, ParentalIntent.PinDigitEntered(digit)).state
        }
        val verifyTransition = reduceParental(state, ParentalIntent.PinDigitEntered(4))
        assertEquals(ParentalEffect.VerifyPin("1234", PinDialogMode.VERIFY_FOR_REMOVE), verifyTransition.effect)

        val cleared = reduceParental(verifyTransition.state, ParentalIntent.PinVerificationResult(true))
        assertNull(cleared.state.pinDialogMode)
        assertEquals(ParentalEffect.ClearPin, cleared.effect)
    }

    @Test
    fun `app lock toggle adds and removes app key`() {
        val locked = reduceParental(ParentalState(), ParentalIntent.AppLockToggled("pkg/act")).state
        assertTrue("pkg/act" in locked.config.lockedAppKeys)

        val unlocked = reduceParental(locked, ParentalIntent.AppLockToggled("pkg/act")).state
        assertFalse("pkg/act" in unlocked.config.lockedAppKeys)
    }
}
