package dev.nyawit.feature.home

import dev.nyawit.core.ui.mvi.Transition
import dev.nyawit.domain.apps.homeApps

/**
 * The home screen's decisions, as one pure function: the same state and intent always give the
 * same result, and nothing here touches Android, a coroutine or a port. Tested on the JVM.
 */
fun reduceHome(state: HomeState, intent: HomeIntent): Transition<HomeState, HomeEffect> =
    when (intent) {
        HomeIntent.Started -> Transition(state.copy(loading = true))

        HomeIntent.Stopped -> Transition(
            state.copy(loading = true, menu = null, move = null, rename = null, categoryPicker = null),
        )

        is HomeIntent.AppFocused -> Transition(state.copy(focusedAppKey = intent.key))

        is HomeIntent.AppClicked -> {
            val app = state.apps.firstOrNull { it.key == intent.key }
            when {
                app == null || state.move != null || state.menu != null || state.rename != null || state.categoryPicker != null ->
                    Transition(state)

                else -> Transition(state, HomeEffect.OpenApp(app.app))
            }
        }

        is HomeIntent.AppLongClicked -> {
            val app = state.apps.firstOrNull { it.key == intent.key }
            if (app == null || state.move != null) {
                Transition(state)
            } else {
                Transition(state.copy(menu = TileMenuState(app.key, app.name)))
            }
        }

        is HomeIntent.CategorySelected ->
            Transition(state.copy(category = intent.category, focusedAppKey = null).recomputed())

        HomeIntent.SearchClicked -> Transition(state, HomeEffect.OpenSearch)

        HomeIntent.SettingsClicked -> Transition(state, HomeEffect.OpenSettings)

        HomeIntent.AccountClicked -> Transition(state, HomeEffect.OpenAccountPicker)

        HomeIntent.NetworkClicked -> Transition(state, HomeEffect.OpenNetworkSettings)

        HomeIntent.BluetoothClicked -> Transition(state, HomeEffect.OpenBluetoothSettings)

        HomeIntent.SystemSettingsClicked -> Transition(state, HomeEffect.OpenSystemSettings)

        HomeIntent.TvInputClicked -> Transition(state, HomeEffect.OpenTvInputs)

        is HomeIntent.AppsChanged ->
            Transition(state.copy(installed = intent.installed, loading = false).recomputed())

        is HomeIntent.OrderChanged -> Transition(state.copy(order = intent.order).recomputed())

        is HomeIntent.CustomizationsChanged ->
            Transition(state.copy(customizations = intent.customizations).recomputed())

        is HomeIntent.AppearanceChanged ->
            Transition(state.copy(appearance = intent.appearance).recomputed())

        is HomeIntent.WallpaperChanged -> Transition(state.copy(wallpaperUri = intent.uri))

        is HomeIntent.ClockChanged -> Transition(state.copy(clock = intent.reading))

        is HomeIntent.GoogleAccountChanged -> Transition(state.copy(googleAccount = intent.account))

        is HomeIntent.SystemStatusChanged -> Transition(state.copy(systemStatus = intent.status))

        HomeIntent.MenuDismissed -> Transition(state.copy(menu = null))

        is HomeIntent.MenuAction -> menuAction(state, intent.action)

        HomeIntent.MoveLeft -> state.move?.let { Transition(state.copy(move = it.swapped(-1))) } ?: Transition(state)

        HomeIntent.MoveRight -> state.move?.let { Transition(state.copy(move = it.swapped(1))) } ?: Transition(state)

        HomeIntent.MoveConfirm, HomeIntent.MoveCancel -> Transition(state.copy(move = null))

        is HomeIntent.RenameSubmitted, HomeIntent.RenameDismissed -> Transition(state.copy(rename = null))

        is HomeIntent.CategoryAssigned, HomeIntent.CategoryPickerDismissed ->
            Transition(state.copy(categoryPicker = null))
    }

private fun HomeState.recomputed(): HomeState {
    val shown = homeApps(installed, order, customizations, category, appearance.sortOrder)
    return copy(
        apps = shown,
        focusedAppKey = focusedAppKey?.takeIf { key -> shown.any { it.key == key } } ?: shown.firstOrNull()?.key,
    )
}

private fun menuAction(state: HomeState, action: TileAction): Transition<HomeState, HomeEffect> {
    val menu = state.menu ?: return Transition(state)
    val app = state.apps.firstOrNull { it.key == menu.appKey }
        ?: return Transition(state.copy(menu = null))

    return when (action) {
        TileAction.OPEN -> Transition(state.copy(menu = null), HomeEffect.OpenApp(app.app))
        TileAction.PIN -> Transition(state.copy(menu = null))
        TileAction.APP_INFO -> Transition(state.copy(menu = null), HomeEffect.OpenAppInfo(app.app.packageName))
        TileAction.UNINSTALL -> Transition(state.copy(menu = null), HomeEffect.UninstallApp(app.app.packageName))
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
    }
}

private fun MoveState.swapped(delta: Int): MoveState {
    val target = index + delta
    if (target !in keys.indices) return this
    val reordered = keys.toMutableList().apply { add(target, removeAt(index)) }
    return copy(keys = reordered, index = target)
}
