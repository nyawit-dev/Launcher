package dev.nyawit.feature.home

import dev.nyawit.domain.account.GoogleAccount
import dev.nyawit.domain.apps.AppCategory
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.domain.clock.ClockReading
import dev.nyawit.domain.media.NowPlayingInfo
import dev.nyawit.domain.pictures.WallpaperConfig
import dev.nyawit.domain.security.ParentalControlConfig
import dev.nyawit.domain.shortcuts.ShortcutKind
import dev.nyawit.domain.shortcuts.ShortcutTile
import dev.nyawit.domain.weather.WeatherInfo
import dev.nyawit.domain.weather.WeatherSettingsConfig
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

    @Test
    fun `buildHomeSections groups pinned and category rows when ALL is selected`() {
        val gamma = InstalledApp(
            packageName = "com.gamma",
            activityName = "GammaActivity",
            label = "Gamma",
            tvApp = false,
            appCategory = AppCategory.OTHER,
        )
        val apps = listOf(
            HomeApp(alpha, alpha.label, pinned = true),
            HomeApp(beta, beta.label, pinned = false),
            HomeApp(gamma, gamma.label, pinned = false),
        )

        val sections = buildHomeSections(apps, Category.ALL)

        assertEquals(
            listOf(
                HomeRowKey.Pinned,
                HomeRowKey.CategoryRow(Category.TV),
                HomeRowKey.CategoryRow(Category.GAMES),
                HomeRowKey.CategoryRow(Category.MEDIA),
                HomeRowKey.CategoryRow(Category.OTHER),
            ),
            sections.map { it.key },
        )
        assertEquals(listOf(alpha.key), sections.first().apps.map { it.key })
    }

    @Test
    fun `buildHomeSections returns single row when filtered by a specific category`() {
        val apps = listOf(HomeApp(beta, beta.label, pinned = true))

        val sections = buildHomeSections(apps, Category.MEDIA)

        assertEquals(1, sections.size)
        assertEquals(HomeRowKey.CategoryRow(Category.MEDIA), sections.single().key)
        assertEquals(listOf(beta.key), sections.single().apps.map { it.key })
    }

    @Test
    fun `formatStorageSize formats megabytes, whole gigabytes, and tenths`() {
        assertEquals("512 MB", formatStorageSize(512L * 1024L * 1024L))
        assertEquals("12 GB", formatStorageSize(12L * 1024L * 1024L * 1024L))
        assertEquals("1.8 GB", formatStorageSize((1.8 * 1024 * 1024 * 1024).toLong()))
    }

    @Test
    fun `shortcuts are projected as virtual apps, filtered by category, and removed without system uninstall`() {
        val webTile = ShortcutTile(
            id = "yt-web",
            label = "YouTube Web",
            kind = ShortcutKind.URL,
            target = "https://youtube.com",
            category = Category.MEDIA,
        )
        val hdmiTile = ShortcutTile(
            id = "hdmi1",
            label = "HDMI 1",
            kind = ShortcutKind.TV_INPUT,
            target = "content://tv/hdmi1",
            category = Category.TV,
        )

        val withShortcuts = reduceHome(
            started(alpha),
            HomeIntent.ShortcutsChanged(listOf(webTile, hdmiTile)),
        ).state

        assertEquals(listOf(alpha.key, "shortcut/yt-web", "shortcut/hdmi1"), withShortcuts.apps.map { it.key })
        val projectedWeb = withShortcuts.apps.first { it.key == "shortcut/yt-web" }.app
        assertEquals("shortcut://yt-web", projectedWeb.packageName)
        assertEquals("URL", projectedWeb.activityName)
        assertEquals("https://youtube.com", projectedWeb.description)
        assertEquals(AppCategory.MEDIA, projectedWeb.appCategory)
        assertEquals(webTile, projectedWeb.shortcut)

        val tvOnly = reduceHome(withShortcuts, HomeIntent.CategorySelected(Category.TV)).state
        assertEquals(listOf(alpha.key, "shortcut/hdmi1"), tvOnly.apps.map { it.key })

        val menuOpen = reduceHome(withShortcuts, HomeIntent.AppLongClicked("shortcut/yt-web")).state
        val appInfoResult = reduceHome(menuOpen, HomeIntent.MenuAction(TileAction.APP_INFO))
        assertNull(appInfoResult.effect)

        val menuAgain = reduceHome(withShortcuts, HomeIntent.AppLongClicked("shortcut/yt-web")).state
        val removeResult = reduceHome(menuAgain, HomeIntent.MenuAction(TileAction.UNINSTALL))
        assertNull(removeResult.effect)
        assertEquals(listOf(alpha.key, "shortcut/hdmi1"), removeResult.state.apps.map { it.key })
    }

    @Test
    fun `kid mode filters locked apps and toggling kid mode off requires pin when pin is set`() {
        val security = ParentalControlConfig(
            pinHash = "hash123",
            kidMode = true,
            lockedAppKeys = setOf(alpha.key),
        )
        val initial = reduceHome(started(alpha, beta), HomeIntent.SecurityChanged(security)).state

        assertEquals(listOf(beta.key), initial.apps.map { it.key })

        val promptTransition = reduceHome(initial, HomeIntent.ToggleKidModeClicked)
        assertEquals(PinPrompt.ToggleKidMode, promptTransition.state.pinPrompt)
        assertNull(promptTransition.effect)

        val verified = reduceHome(promptTransition.state, HomeIntent.PinVerified)
        assertNull(verified.state.pinPrompt)
        assertFalse(verified.state.security.kidMode)
        assertEquals(HomeEffect.ToggleKidMode(false), verified.effect)
        assertEquals(listOf(alpha.key, beta.key), verified.state.apps.map { it.key })
    }

    @Test
    fun `pin gates locked apps and locked settings until pin is verified`() {
        val security = ParentalControlConfig(
            pinHash = "hash123",
            kidMode = false,
            lockSettings = true,
            lockedAppKeys = setOf(alpha.key),
        )
        val state = reduceHome(started(alpha, beta), HomeIntent.SecurityChanged(security)).state

        val settingsBlocked = reduceHome(state, HomeIntent.SettingsClicked)
        assertEquals(PinPrompt.OpenSettings, settingsBlocked.state.pinPrompt)
        assertNull(settingsBlocked.effect)

        val settingsVerified = reduceHome(settingsBlocked.state, HomeIntent.PinVerified)
        assertNull(settingsVerified.state.pinPrompt)
        assertEquals(HomeEffect.OpenSettings, settingsVerified.effect)

        val appBlocked = reduceHome(state, HomeIntent.AppClicked(alpha.key))
        assertEquals(PinPrompt.OpenApp(alpha), appBlocked.state.pinPrompt)
        assertNull(appBlocked.effect)

        val dismissed = reduceHome(appBlocked.state, HomeIntent.PinDismissed)
        assertNull(dismissed.state.pinPrompt)
        assertNull(dismissed.effect)

        val menuState = reduceHome(state, HomeIntent.AppLongClicked(alpha.key)).state
        val menuOpenBlocked = reduceHome(menuState, HomeIntent.MenuAction(TileAction.OPEN))
        assertEquals(PinPrompt.OpenApp(alpha), menuOpenBlocked.state.pinPrompt)
        assertNull(menuOpenBlocked.effect)

        val appVerified = reduceHome(menuOpenBlocked.state, HomeIntent.PinVerified)
        assertNull(appVerified.state.pinPrompt)
        assertEquals(HomeEffect.OpenApp(alpha), appVerified.effect)

        val unlockedClick = reduceHome(state, HomeIntent.AppClicked(beta.key))
        assertNull(unlockedClick.state.pinPrompt)
        assertEquals(HomeEffect.OpenApp(beta), unlockedClick.effect)
    }

    @Test
    fun `custom artwork, app lock toggle, and wallpaper config intents update state`() {
        val base = started(alpha)
        val withIcon = reduceHome(
            base,
            HomeIntent.SetCustomArtwork(alpha.key, "/data/icon.png", isBanner = false),
        ).state
        assertEquals("/data/icon.png", withIcon.customizations[alpha.key]?.customIconPath)

        val cleared = reduceHome(withIcon, HomeIntent.ClearCustomArtwork(alpha.key)).state
        assertNull(cleared.customizations[alpha.key]?.customIconPath)
        assertNull(cleared.customizations[alpha.key]?.customBannerPath)

        val locked = reduceHome(cleared, HomeIntent.ToggleLockApp(alpha.key)).state
        assertTrue(alpha.key in locked.security.lockedAppKeys)

        val config = WallpaperConfig(
            uri = "preset://aurora",
            slideshowUris = listOf("content://wall/1", "content://wall/2"),
            slideshowIntervalMinutes = 5,
        )
        val wallState = reduceHome(locked, HomeIntent.WallpaperConfigChanged(config)).state
        assertEquals(config, wallState.wallpaperConfig)
        assertEquals("content://wall/1", wallState.activeWallpaperUri)
    }

    @Test
    fun `weather config and weather updates are stored in state`() {
        val config = WeatherSettingsConfig(
            enabled = true,
            cityName = "Jakarta",
            latitude = -6.2,
            longitude = 106.8,
        )
        val weather = WeatherInfo(
            temperatureC = 28.4,
            weatherCode = 2,
            locationName = "Jakarta",
            updatedAtMillis = 123456L,
        )

        val configured = reduceHome(HomeState(), HomeIntent.WeatherConfigChanged(config))
        assertEquals(config, configured.state.weatherConfig)
        assertNull(configured.effect)

        val updated = reduceHome(configured.state, HomeIntent.WeatherChanged(weather))
        assertEquals(weather, updated.state.weather)
        assertNull(updated.effect)

        val cleared = reduceHome(updated.state, HomeIntent.WeatherChanged(null))
        assertNull(cleared.state.weather)
    }

    @Test
    fun `now playing updates are stored in state and media clicks leave state unchanged`() {
        val playing = NowPlayingInfo(
            title = "Midnight City",
            artist = "M83",
            packageName = "com.spotify.tv.android",
            isPlaying = true,
        )

        val updated = reduceHome(HomeState(), HomeIntent.NowPlayingChanged(playing))
        assertEquals(playing, updated.state.nowPlaying)
        assertNull(updated.effect)

        val afterPlayPause = reduceHome(updated.state, HomeIntent.MediaPlayPauseClicked)
        assertEquals(updated.state, afterPlayPause.state)
        assertNull(afterPlayPause.effect)

        val afterNext = reduceHome(updated.state, HomeIntent.MediaNextClicked)
        assertEquals(updated.state, afterNext.state)
        assertNull(afterNext.effect)

        val afterPrev = reduceHome(updated.state, HomeIntent.MediaPreviousClicked)
        assertEquals(updated.state, afterPrev.state)
        assertNull(afterPrev.effect)

        val cleared = reduceHome(updated.state, HomeIntent.NowPlayingChanged(null))
        assertNull(cleared.state.nowPlaying)
    }
}
