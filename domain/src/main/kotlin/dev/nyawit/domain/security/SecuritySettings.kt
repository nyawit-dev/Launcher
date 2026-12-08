package dev.nyawit.domain.security

import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

/** Device-level parental control and Kid Mode configuration. */
data class ParentalControlConfig(
    val pinHash: String? = null,
    val kidMode: Boolean = false,
    val lockSettings: Boolean = false,
    val lockedAppKeys: Set<String> = emptySet(),
) {
    val hasPin: Boolean get() = !pinHash.isNullOrBlank()
}

/** Port: manages PIN lock, Settings protection, per-app lock, and Kid Mode. */
interface SecuritySettings {

    fun observe(): Flow<ParentalControlConfig>

    /** Sets a new 4-digit PIN (or clears the PIN and locks when null/blank). */
    fun setPin(pin: String?)

    fun verifyPin(pin: String): Boolean

    fun setKidMode(enabled: Boolean)

    fun setLockSettings(locked: Boolean)

    fun setAppLocked(key: String, locked: Boolean)
}

/** Pure SHA-256 digest helper for 4-digit launcher PINs. */
fun hashLauncherPin(pin: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest("nyawit-pin:$pin".toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}
