package dev.nyawit.platform.security

import android.content.Context
import dev.nyawit.domain.security.ParentalControlConfig
import dev.nyawit.domain.security.SecuritySettings
import dev.nyawit.domain.security.hashLauncherPin
import dev.nyawit.platform.preferences.changes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * [SecuritySettings] stored in SharedPreferences (`security`), hashing launcher PINs via
 * [hashLauncherPin].
 */
class PreferencesSecuritySettings(context: Context) : SecuritySettings {

    private val preferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    override fun observe(): Flow<ParentalControlConfig> =
        preferences.changes().map { read() }.distinctUntilChanged()

    override fun setPin(pin: String?) {
        preferences.edit().apply {
            if (pin.isNullOrBlank()) {
                remove(KEY_PIN_HASH)
                remove(KEY_KID_MODE)
                remove(KEY_LOCK_SETTINGS)
                remove(KEY_LOCKED_APPS)
            } else {
                putString(KEY_PIN_HASH, hashLauncherPin(pin))
            }
        }.apply()
    }

    override fun verifyPin(pin: String): Boolean {
        val storedHash = preferences.getString(KEY_PIN_HASH, null)?.takeIf { it.isNotBlank() }
            ?: return false
        return storedHash == hashLauncherPin(pin)
    }

    override fun setKidMode(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_KID_MODE, enabled).apply()
    }

    override fun setLockSettings(locked: Boolean) {
        preferences.edit().putBoolean(KEY_LOCK_SETTINGS, locked).apply()
    }

    override fun setAppLocked(key: String, locked: Boolean) {
        val lockedApps = preferences.getStringSet(KEY_LOCKED_APPS, emptySet()).orEmpty().toMutableSet()
        if (locked) lockedApps += key else lockedApps -= key
        preferences.edit().putStringSet(KEY_LOCKED_APPS, lockedApps).apply()
    }

    private fun read(): ParentalControlConfig =
        ParentalControlConfig(
            pinHash = preferences.getString(KEY_PIN_HASH, null)?.takeIf { it.isNotBlank() },
            kidMode = preferences.getBoolean(KEY_KID_MODE, false),
            lockSettings = preferences.getBoolean(KEY_LOCK_SETTINGS, false),
            lockedAppKeys = preferences.getStringSet(KEY_LOCKED_APPS, emptySet()).orEmpty().toSet(),
        )

    private companion object {
        const val FILE = "security"
        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_KID_MODE = "kid_mode"
        const val KEY_LOCK_SETTINGS = "lock_settings"
        const val KEY_LOCKED_APPS = "locked_apps"
    }
}
