package dev.nyawit.feature.home

import dev.nyawit.core.ui.mvi.Transition
import dev.nyawit.domain.apps.AppCategory
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.domain.apps.homeApps
import dev.nyawit.domain.shortcuts.ShortcutTile

/**
 * The home screen's decisions, as one pure function: the same state and intent always give the
 * same result, and nothing here touches Android, a coroutine or a port. Tested on the JVM.
 */
fun reduceHome(state: HomeState, intent: HomeIntent): Transition<HomeState, HomeEffect> =
    when (intent) {
        HomeIntent.Started -> Transition(state.copy(loading = true))

        HomeIntent.Stopped -> Transition(
            state.copy(
                loading = true,
                menu = null,
                move = null,
                rename = null,
                categoryPicker = null,
                pinPrompt = null,
            ),
        )

        is HomeIntent.AppFocused -> Transition(state.copy(focusedAppKey = intent.key))

        is HomeIntent.AppClicked -> {
            val app = state.apps.firstOrNull { it.key == intent.key }
            when {
                app == null ||
                    state.move != null ||
                    state.menu != null ||
                    state.rename != null ||
                    state.categoryPicker != null ||
                    state.pinPrompt != null ->
                    Transition(state)

                state.security.hasPin && app.key in state.security.lockedAppKeys ->
                    Transition(state.copy(pinPrompt = PinPrompt.OpenApp(app.app)))

                else -> Transition(state, HomeEffect.OpenApp(app.app))
            }
        }

        is HomeIntent.AppLongClicked -> {
            val app = state.apps.firstOrNull { it.key == intent.key }
            if (app == null || state.move != null || state.pinPrompt != null) {
                Transition(state)
            } else {
                Transition(state.copy(menu = TileMenuState(app.key, app.name)))
            }
        }

        is HomeIntent.CategorySelected ->
            Transition(state.copy(category = intent.category, focusedAppKey = null).recomputed())

        HomeIntent.SearchClicked -> Transition(state, HomeEffect.OpenSearch)

        HomeIntent.SettingsClicked ->
            if (state.security.hasPin && state.security.lockSettings) {
                Transition(state.copy(pinPrompt = PinPrompt.OpenSettings))
            } else {
                Transition(state, HomeEffect.OpenSettings)
            }

        HomeIntent.AccountClicked -> Transition(state, HomeEffect.OpenAccountPicker)

        HomeIntent.NetworkClicked -> Transition(state, HomeEffect.OpenNetworkSettings)

        HomeIntent.BluetoothClicked -> Transition(state, HomeEffect.OpenBluetoothSettings)

        HomeIntent.SystemSettingsClicked -> Transition(state, HomeEffect.OpenSystemSettings)

        HomeIntent.TvInputClicked -> Transition(state, HomeEffect.OpenTvInputs)

        HomeIntent.ToggleKidModeClicked ->
            if (state.security.kidMode && state.security.hasPin) {
                Transition(state.copy(pinPrompt = PinPrompt.ToggleKidMode))
            } else {
                val nextKidMode = !state.security.kidMode
                Transition(
                    state.copy(security = state.security.copy(kidMode = nextKidMode)).recomputed(),
                    HomeEffect.ToggleKidMode(nextKidMode),
                )
            }

        is HomeIntent.AppsChanged ->
            Transition(state.copy(installed = intent.installed, loading = false).recomputed())

        is HomeIntent.ShortcutsChanged ->
            Transition(state.copy(shortcuts = intent.shortcuts).recomputed())

        is HomeIntent.OrderChanged -> Transition(state.copy(order = intent.order).recomputed())

        is HomeIntent.CustomizationsChanged ->
            Transition(state.copy(customizations = intent.customizations).recomputed())

        is HomeIntent.AppearanceChanged ->
            Transition(state.copy(appearance = intent.appearance).recomputed())

        is HomeIntent.WallpaperChanged -> {
            val nextConfig = state.wallpaperConfig.copy(uri = intent.uri)
            val active = activeWallpaperFor(nextConfig)
            Transition(
                state.copy(
                    wallpaperUri = intent.uri,
                    wallpaperConfig = nextConfig,
                    activeWallpaperUri = active,
                ),
            )
        }

        is HomeIntent.WallpaperConfigChanged -> Transition(
            state.copy(
                wallpaperConfig = intent.config,
                wallpaperUri = intent.config.uri,
                activeWallpaperUri = activeWallpaperFor(intent.config),
            ),
        )

        is HomeIntent.ClockChanged -> Transition(state.copy(clock = intent.reading))

        is HomeIntent.GoogleAccountChanged -> Transition(state.copy(googleAccount = intent.account))

        is HomeIntent.SystemStatusChanged -> Transition(state.copy(systemStatus = intent.status))

        is HomeIntent.SecurityChanged ->
            Transition(state.copy(security = intent.security).recomputed())

        is HomeIntent.WeatherConfigChanged ->
            Transition(state.copy(weatherConfig = intent.config))

        is HomeIntent.WeatherChanged ->
            Transition(state.copy(weather = intent.weather))

        is HomeIntent.NowPlayingChanged ->
            Transition(state.copy(nowPlaying = intent.nowPlaying))

        HomeIntent.MediaPlayPauseClicked,
        HomeIntent.MediaNextClicked,
        HomeIntent.MediaPreviousClicked -> Transition(state)

        HomeIntent.MenuDismissed -> Transition(state.copy(menu = null))

        is HomeIntent.MenuAction -> menuAction(state, intent.action)

        HomeIntent.MoveLeft -> state.move?.let { Transition(state.copy(move = it.swapped(-1))) } ?: Transition(state)

        HomeIntent.MoveRight -> state.move?.let { Transition(state.copy(move = it.swapped(1))) } ?: Transition(state)

        HomeIntent.MoveConfirm, HomeIntent.MoveCancel -> Transition(state.copy(move = null))

        is HomeIntent.RenameSubmitted, HomeIntent.RenameDismissed -> Transition(state.copy(rename = null))

        is HomeIntent.CategoryAssigned, HomeIntent.CategoryPickerDismissed ->
            Transition(state.copy(categoryPicker = null))

        HomeIntent.PinVerified -> when (val prompt = state.pinPrompt) {
            is PinPrompt.OpenApp -> Transition(state.copy(pinPrompt = null), HomeEffect.OpenApp(prompt.app))
            PinPrompt.OpenSettings -> Transition(state.copy(pinPrompt = null), HomeEffect.OpenSettings)
            PinPrompt.ToggleKidMode -> {
                val nextKidMode = !state.security.kidMode
                Transition(
                    state.copy(
                        pinPrompt = null,
                        security = state.security.copy(kidMode = nextKidMode),
                    ).recomputed(),
                    HomeEffect.ToggleKidMode(nextKidMode),
                )
            }
            null -> Transition(state)
        }

        HomeIntent.PinDismissed -> Transition(state.copy(pinPrompt = null))

        is HomeIntent.SetCustomArtwork -> {
            val current = state.customizations[intent.key] ?: AppCustomization()
            val updated = if (intent.isBanner) {
                current.copy(customBannerPath = intent.path)
            } else {
                current.copy(customIconPath = intent.path)
            }
            Transition(
                state.copy(customizations = state.customizations + (intent.key to updated)).recomputed(),
            )
        }

        is HomeIntent.ClearCustomArtwork -> {
            val current = state.customizations[intent.key]
            val updated = if (current != null) {
                state.customizations + (intent.key to current.copy(customIconPath = null, customBannerPath = null))
            } else {
                state.customizations
            }
            Transition(state.copy(customizations = updated).recomputed())
        }

        is HomeIntent.ToggleLockApp -> Transition(toggleAppLock(state, intent.key))
    }

private fun HomeState.recomputed(): HomeState {
    val combined = installed + shortcuts.map { it.toInstalledApp() }
    val shown = homeApps(
        installed = combined,
        order = order,
        customizations = customizations,
        category = category,
        sortOrder = appearance.sortOrder,
        kidMode = security.kidMode,
        lockedAppKeys = security.lockedAppKeys,
    )
    return copy(
        apps = shown,
        focusedAppKey = focusedAppKey?.takeIf { key -> shown.any { it.key == key } } ?: shown.firstOrNull()?.key,
    )
}

private fun ShortcutTile.toInstalledApp(): InstalledApp = InstalledApp(
    packageName = "shortcut://$id",
    activityName = kind.name,
    label = label,
    tvApp = category == Category.TV,
    versionName = kind.name,
    description = target,
    appCategory = when (category) {
        Category.GAMES -> AppCategory.GAME
        Category.MEDIA -> AppCategory.MEDIA
        else -> AppCategory.OTHER
    },
    shortcut = this,
)

private fun activeWallpaperFor(config: dev.nyawit.domain.pictures.WallpaperConfig): String? =
    if (config.slideshowUris.isNotEmpty() && config.slideshowIntervalMinutes > 0) {
        config.slideshowUris.first()
    } else {
        config.uri
    }

private fun toggleAppLock(state: HomeState, key: String): HomeState {
    val nextLocked = if (key in state.security.lockedAppKeys) {
        state.security.lockedAppKeys - key
    } else {
        state.security.lockedAppKeys + key
    }
    return state.copy(security = state.security.copy(lockedAppKeys = nextLocked)).recomputed()
}

private fun menuAction(state: HomeState, action: TileAction): Transition<HomeState, HomeEffect> {
    val menu = state.menu ?: return Transition(state)
    val app = state.apps.firstOrNull { it.key == menu.appKey }
        ?: return Transition(state.copy(menu = null))

    return when (action) {
        TileAction.OPEN ->
            if (state.security.hasPin && app.key in state.security.lockedAppKeys) {
                Transition(state.copy(menu = null, pinPrompt = PinPrompt.OpenApp(app.app)))
            } else {
                Transition(state.copy(menu = null), HomeEffect.OpenApp(app.app))
            }

        TileAction.PIN -> Transition(state.copy(menu = null))

        TileAction.APP_INFO ->
            if (app.app.shortcut != null) {
                Transition(state.copy(menu = null))
            } else {
                Transition(state.copy(menu = null), HomeEffect.OpenAppInfo(app.app.packageName))
            }

        TileAction.UNINSTALL ->
            if (app.app.shortcut != null) {
                val shortcutId = app.app.shortcut?.id
                Transition(
                    state.copy(
                        menu = null,
                        shortcuts = state.shortcuts.filterNot { it.id == shortcutId },
                    ).recomputed(),
                )
            } else {
                Transition(state.copy(menu = null), HomeEffect.UninstallApp(app.app.packageName))
            }

        TileAction.MOVE -> {
            val keys = state.shownApps.map { it.key }
            val index = keys.indexOf(app.key).coerceAtLeast(0)
            Transition(state.copy(menu = null, move = MoveState(keys, index)))
        }

        TileAction.CATEGORY -> Transition(
            state.copy(
                menu = null,
                categoryPicker = CategoryPickerState(app.key, app.name, app.categoryOverride),
            ),
        )

        TileAction.HIDE -> Transition(state.copy(menu = null))

        TileAction.RENAME -> Transition(state.copy(menu = null, rename = RenameState(app.key, app.name)))

        TileAction.SET_CUSTOM_ICON -> Transition(
            state.copy(menu = null),
            HomeEffect.PickCustomArtwork(
                app = app.app,
                isBanner = false,
                oldPath = state.customizations[app.key]?.customIconPath,
            ),
        )

        TileAction.SET_CUSTOM_BANNER -> Transition(
            state.copy(menu = null),
            HomeEffect.PickCustomArtwork(
                app = app.app,
                isBanner = true,
                oldPath = state.customizations[app.key]?.customBannerPath,
            ),
        )

        TileAction.CLEAR_CUSTOM_ARTWORK -> {
            val custom = state.customizations[app.key]
            val updated = if (custom != null) {
                state.customizations + (app.key to custom.copy(customIconPath = null, customBannerPath = null))
            } else {
                state.customizations
            }
            Transition(
                state.copy(menu = null, customizations = updated).recomputed(),
                HomeEffect.ClearCustomArtwork(
                    app = app.app,
                    iconPath = custom?.customIconPath,
                    bannerPath = custom?.customBannerPath,
                ),
            )
        }

        TileAction.TOGGLE_LOCK -> Transition(toggleAppLock(state.copy(menu = null), app.key))
    }
}

private fun MoveState.swapped(delta: Int): MoveState {
    val target = index + delta
    if (target !in keys.indices) return this
    val reordered = keys.toMutableList().apply { add(target, removeAt(index)) }
    return copy(keys = reordered, index = target)
}
