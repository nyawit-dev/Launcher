package dev.nyawit.platform.account

import android.accounts.AccountManager
import android.content.Context
import dev.nyawit.domain.account.GoogleAccount
import dev.nyawit.domain.account.GoogleAccountStore
import dev.nyawit.platform.preferences.changes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn

/**
 * Reads the device's signed-in Google account when visible to the app via [AccountManager],
 * and remembers an account picked through the system account chooser (no `GET_ACCOUNTS` needed).
 */
class AndroidGoogleAccountStore(context: Context) : GoogleAccountStore {

    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val accountManager = AccountManager.get(appContext)
    private val refreshTick = MutableStateFlow(0)

    override fun observe(): Flow<GoogleAccount?> =
        combine(preferences.changes(), refreshTick) { _, _ -> readAccount() }
            .distinctUntilChanged()
            // AccountManager is a binder call; keep it off the collector's (main) thread.
            .flowOn(Dispatchers.IO)

    override fun setAccount(email: String?) {
        val cleaned = email?.trim()?.takeIf { it.isNotEmpty() }
        preferences.edit().putString(KEY_SELECTED_EMAIL, cleaned).apply()
        refresh()
    }

    override fun refresh() {
        refreshTick.value = refreshTick.value + 1
    }

    private fun readAccount(): GoogleAccount? {
        val visibleAccounts = runCatching {
            accountManager.getAccountsByType(GOOGLE_ACCOUNT_TYPE).map { it.name }
        }.getOrDefault(emptyList())

        val saved = preferences.getString(KEY_SELECTED_EMAIL, null)
            ?.takeIf { email -> visibleAccounts.isEmpty() || email in visibleAccounts }

        val email = saved ?: visibleAccounts.firstOrNull()
        return email?.let { GoogleAccount(email = it) }
    }

    private companion object {
        const val FILE = "google_account"
        const val KEY_SELECTED_EMAIL = "selected_email"
        const val GOOGLE_ACCOUNT_TYPE = "com.google"
    }
}
