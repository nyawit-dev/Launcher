package dev.nyawit.feature.settings.parental

import androidx.lifecycle.viewModelScope
import dev.nyawit.core.ui.mvi.MviViewModel
import dev.nyawit.domain.apps.InstalledApps
import dev.nyawit.domain.security.SecuritySettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Parental controls MVI loop: observes installed apps and [SecuritySettings], manages PIN
 * setup/change/removal, Kid Mode, Settings lock, and per-app lock toggles.
 */
class ParentalViewModel(
    private val installedApps: InstalledApps,
    private val securitySettings: SecuritySettings,
) : MviViewModel<ParentalState, ParentalIntent, ParentalEffect>(ParentalState()) {

    private var watching: Job? = null

    override fun dispatch(intent: ParentalIntent) {
        when (intent) {
            ParentalIntent.Started -> startWatching()
            ParentalIntent.Stopped -> stopWatching()
            ParentalIntent.KidModeToggled -> {
                val before = currentState
                val after = reduceParental(before, intent).state
                setState { after }
                if (after.config.kidMode != before.config.kidMode) {
                    securitySettings.setKidMode(after.config.kidMode)
                }
            }
            ParentalIntent.LockSettingsToggled -> {
                val before = currentState
                val after = reduceParental(before, intent).state
                setState { after }
                if (after.config.lockSettings != before.config.lockSettings) {
                    securitySettings.setLockSettings(after.config.lockSettings)
                }
            }
            is ParentalIntent.AppLockToggled -> {
                val after = reduceParental(currentState, intent).state
                setState { after }
                securitySettings.setAppLocked(intent.key, intent.key in after.config.lockedAppKeys)
            }
            else -> {
                val transition = reduceParental(currentState, intent)
                setState { transition.state }
                when (val effect = transition.effect) {
                    is ParentalEffect.SavePin -> securitySettings.setPin(effect.pin)
                    ParentalEffect.ClearPin -> securitySettings.setPin(null)
                    is ParentalEffect.VerifyPin -> {
                        val verified = securitySettings.verifyPin(effect.pin)
                        dispatch(ParentalIntent.PinVerificationResult(verified))
                    }
                    null -> Unit
                }
            }
        }
    }

    private fun startWatching() {
        if (watching != null) return
        watching = viewModelScope.launch {
            combine(installedApps.observe(), securitySettings.observe()) { apps, config ->
                apps to config
            }.collect { (apps, config) ->
                setState { state -> state.copy(apps = apps, config = config, loading = false) }
            }
        }
    }

    private fun stopWatching() {
        watching?.cancel()
        watching = null
    }

    override fun onCleared() {
        watching?.cancel()
        watching = null
    }
}
