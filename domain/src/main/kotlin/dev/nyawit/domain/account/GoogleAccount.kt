package dev.nyawit.domain.account

import kotlinx.coroutines.flow.Flow

/** The signed-in Google account surfaced in the home header. */
data class GoogleAccount(
    val email: String,
    val displayName: String = email.substringBefore('@').ifBlank { email },
)

/** Port for observing and updating the active Google account without extra manifest permissions. */
interface GoogleAccountStore {
    fun observe(): Flow<GoogleAccount?>
    fun setAccount(email: String?)
    fun refresh()
}
