package dev.nyawit.feature.home

import dev.nyawit.domain.account.GoogleAccount
import dev.nyawit.domain.apps.AppCategory
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.domain.clock.ClockReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeReducerTest {

    private val alpha = InstalledApp(
        packageName = "com.alpha",
        activityName = "AlphaActivity",
        label = "Alpha",
        tvApp = true,
        versionName = "2.1.0",
        description = "Alpha TV app",
        appCategory = AppCategory.GAME,
    )
    private val beta = InstalledApp(
        packageName = "com.beta",
        activityName = "BetaActivity",
        label = "Beta",
        tvApp = false,
        versionName = "1.0",
        appCategory = AppCategory.MEDIA,
    )

    private fun started(vararg apps: InstalledApp): HomeState =
        reduceHome(HomeState(), HomeIntent.AppsChanged(apps.toList())).state

    @Test
    fun `apps changed fills the carousel with ALL apps and selects the first`() {
        val result = reduceHome(HomeState(), HomeIntent.AppsChanged(listOf(alpha, beta)))

        assertEquals(listOf(alpha, beta), result.state.apps.map { it.app })
        assertEquals(alpha.key, result.state.focusedAppKey)
        assertEquals(0, result.state.focusedIndex)
        assertFalse(result.state.loading)
    }

    @Test
    fun `the category tabs filter by tvApp and appCategory`() {
        val initial = started(alpha, beta)
        val tv = reduceHome(initial, HomeIntent.CategorySelected(Category.TV)).state
        val games = reduceHome(initial, HomeIntent.CategorySelected(Category.GAMES)).state
        val media = reduceHome(initial, HomeIntent.CategorySelected(Category.MEDIA)).state

        assertEquals(listOf(alpha), tv.apps.map { it.app })
        assertEquals(listOf(alpha), games.apps.map { it.app })
        assertEquals(listOf(beta), media.apps.map { it.app })
    }

    @Test
    fun `the user's order comes first`() {
        val ordered = reduceHome(started(alpha, beta), HomeIntent.OrderChanged(listOf(beta.key, alpha.key))).state

        assertEquals(listOf(beta.key, alpha.key), ordered.apps.map { it.key })
        val media = reduceHome(ordered, HomeIntent.CategorySelected(Category.MEDIA)).state
        assertEquals(listOf(beta.key), media.apps.map { it.key })
    }

    @Test
    fun `a hidden app leaves the carousel`() {
        val result = reduceHome(
            started(alpha),
            HomeIntent.CustomizationsChanged(mapOf(alpha.key to AppCustomization(hidden = true))),
        ).state

        assertTrue(result.apps.isEmpty())
    }

    @Test
    fun `a renamed app shows the user's name`() {
        val result = reduceHome(
            started(alpha),
            HomeIntent.CustomizationsChanged(mapOf(alpha.key to AppCustomization(name = "Mine"))),
        ).state

        assertEquals("Mine", result.apps.single().name)
    }

    @Test
    fun `clicking an app opens it`() {
        val result = reduceHome(started(alpha), HomeIntent.AppClicked(alpha.key))

        assertEquals(HomeEffect.OpenApp(alpha), result.effect)
    }

    @Test
    fun `clicking search and account request their effects`() {
        assertEquals(HomeEffect.OpenSearch, reduceHome(HomeState(), HomeIntent.SearchClicked).effect)
        assertEquals(HomeEffect.OpenAccountPicker, reduceHome(HomeState(), HomeIntent.AccountClicked).effect)
    }

    @Test
    fun `google account updates are stored in state`() {
        val account = GoogleAccount("tvuser@gmail.com")
        val result = reduceHome(HomeState(), HomeIntent.GoogleAccountChanged(account))

        assertEquals(account, result.state.googleAccount)
    }

    @Test
    fun `app info asks for the app's page`() {
        val state = HomeState(
            apps = listOf(HomeApp(alpha, alpha.label)),
            menu = TileMenuState(alpha.key, alpha.label),
        )

        val result = reduceHome(state, HomeIntent.MenuAction(TileAction.APP_INFO))

        assertEquals(HomeEffect.OpenAppInfo(alpha.packageName), result.effect)
    }

    @Test
    fun `a move swaps the moving app with its neighbor while keeping it centered`() {
        val state = HomeState(
            apps = listOf(HomeApp(alpha, alpha.label), HomeApp(beta, beta.label)),
            move = MoveState(listOf(alpha.key, beta.key), index = 0),
        )

        val result = reduceHome(state, HomeIntent.MoveRight).state

        assertEquals(listOf(beta.key, alpha.key), result.move?.keys)
        assertEquals(1, result.move?.index)
        assertEquals(1, result.focusedIndex)
    }

    @Test
    fun `a click during a move opens nothing`() {
        val state = HomeState(
            apps = listOf(HomeApp(alpha, alpha.label)),
            move = MoveState(listOf(alpha.key), index = 0),
        )

        val result = reduceHome(state, HomeIntent.AppClicked(alpha.key))

        assertNull(result.effect)
    }

    @Test
    fun `a new clock reading is kept`() {
        val reading = ClockReading(epochMillis = 0L, timeZone = "UTC", uses24Hour = true)

        val result = reduceHome(HomeState(), HomeIntent.ClockChanged(reading))

        assertEquals(reading, result.state.clock)
    }

    @Test
    fun `system status updates and quick shortcut effects work`() {
        val status = dev.nyawit.domain.system.SystemStatus(
            networkType = dev.nyawit.domain.system.NetworkType.WIFI,
            bluetoothEnabled = true,
            hasTvInputs = true,
        )
        val updated = reduceHome(HomeState(), HomeIntent.SystemStatusChanged(status)).state

        assertEquals(status, updated.systemStatus)
        assertEquals(HomeEffect.OpenNetworkSettings, reduceHome(updated, HomeIntent.NetworkClicked).effect)
        assertEquals(HomeEffect.OpenBluetoothSettings, reduceHome(updated, HomeIntent.BluetoothClicked).effect)
        assertEquals(HomeEffect.OpenSystemSettings, reduceHome(updated, HomeIntent.SystemSettingsClicked).effect)
        assertEquals(HomeEffect.OpenTvInputs, reduceHome(updated, HomeIntent.TvInputClicked).effect)
    }

    @Test
    fun `menu category and uninstall actions produce expected transitions`() {
        val state = HomeState(
            apps = listOf(HomeApp(alpha, alpha.label)),
            menu = TileMenuState(alpha.key, alpha.label),
        )

        val categoryOpen = reduceHome(state, HomeIntent.MenuAction(TileAction.CATEGORY)).state
        assertEquals(alpha.key, categoryOpen.categoryPicker?.appKey)

        val uninstalled = reduceHome(state, HomeIntent.MenuAction(TileAction.UNINSTALL))
        assertEquals(HomeEffect.UninstallApp(alpha.packageName), uninstalled.effect)
    }
}
