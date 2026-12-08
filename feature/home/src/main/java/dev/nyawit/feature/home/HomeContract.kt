package dev.nyawit.feature.home

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState
import dev.nyawit.domain.account.GoogleAccount
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.apps.InstalledApp
import dev.nyawit.domain.clock.ClockReading
import dev.nyawit.domain.media.NowPlayingInfo
import dev.nyawit.domain.pictures.WallpaperConfig
import dev.nyawit.domain.security.ParentalControlConfig
import dev.nyawit.domain.shortcuts.ShortcutTile
import dev.nyawit.domain.system.SystemStatus
import dev.nyawit.domain.weather.WeatherInfo
import dev.nyawit.domain.weather.WeatherSettingsConfig

/** Everything the home screen shows, at one moment. */
@Immutable
data class HomeState(
    val installed: List<InstalledApp> = emptyList(),
    val shortcuts: List<ShortcutTile> = emptyList(),
    val order: List<String> = emptyList(),
    val customizations: Map<String, AppCustomization> = emptyMap(),
    val appearance: Appearance = Appearance.Default,
    val category: Category = Category.ALL,
    val apps: List<HomeApp> = emptyList(),
    /** The app whose tile has the focus, by [HomeApp.key]; null defaults to the first item. */
    val focusedAppKey: String? = null,
    val clock: ClockReading? = null,
    val googleAccount: GoogleAccount? = null,
    val systemStatus: SystemStatus = SystemStatus(),
    val security: ParentalControlConfig = ParentalControlConfig(),
    val wallpaperConfig: WallpaperConfig = WallpaperConfig(),
    val activeWallpaperUri: String? = null,
    val weatherConfig: WeatherSettingsConfig = WeatherSettingsConfig(),
    val weather: WeatherInfo? = null,
    val nowPlaying: NowPlayingInfo? = null,
    val menu: TileMenuState? = null,
    val move: MoveState? = null,
    val rename: RenameState? = null,
    val categoryPicker: CategoryPickerState? = null,
    val pinPrompt: PinPrompt? = null,
    val wallpaperUri: String? = null,
    val loading: Boolean = true,
) : UiState {

    /** The apps as the carousel shows them: the user's move, while one is going on, else the order. */
    val shownApps: List<HomeApp>
        get() = move?.let { moving -> moving.keys.mapNotNull { key -> apps.firstOrNull { it.key == key } } } ?: apps

    val focusedIndex: Int
        get() = when {
            move != null -> move.index.coerceIn(0, (shownApps.size - 1).coerceAtLeast(0))
            focusedAppKey != null -> shownApps.indexOfFirst { it.key == focusedAppKey }.takeIf { it >= 0 } ?: 0
            else -> 0
        }

    val focusedApp: HomeApp?
        get() = shownApps.getOrNull(focusedIndex)
}

/** The app a tile's menu is open for. */
@Immutable
data class TileMenuState(val appKey: String, val appName: String)

/** The app being renamed, with the name it has now. */
@Immutable
data class RenameState(val appKey: String, val name: String)

/** The app whose Home category override is being picked. */
@Immutable
data class CategoryPickerState(
    val appKey: String,
    val appName: String,
    val current: Category?,
)

/** A move in progress: the shown apps' order, and where the moved app is in it. */
@Immutable
data class MoveState(val keys: List<String>, val index: Int) {
    val movingKey: String get() = keys[index]
}

/** Action gated behind the parental-control PIN prompt. */
@Immutable
sealed interface PinPrompt {
    data class OpenApp(val app: InstalledApp) : PinPrompt
    data object OpenSettings : PinPrompt
    data object ToggleKidMode : PinPrompt
}

/** What a tile's menu offers. */
enum class TileAction {
    OPEN,
    PIN,
    MOVE,
    CATEGORY,
    RENAME,
    SET_CUSTOM_ICON,
    SET_CUSTOM_BANNER,
    CLEAR_CUSTOM_ARTWORK,
    TOGGLE_LOCK,
    HIDE,
    APP_INFO,
    UNINSTALL,
}

/** What the user (or the device) wants from the home screen. */
sealed interface HomeIntent : UiIntent {
    data object Started : HomeIntent
    data object Stopped : HomeIntent
    data class AppFocused(val key: String) : HomeIntent
    data class AppClicked(val key: String) : HomeIntent
    data class AppLongClicked(val key: String) : HomeIntent
    data class CategorySelected(val category: Category) : HomeIntent
    data object SearchClicked : HomeIntent
    data object SettingsClicked : HomeIntent
    data object AccountClicked : HomeIntent
    data object NetworkClicked : HomeIntent
    data object BluetoothClicked : HomeIntent
    data object SystemSettingsClicked : HomeIntent
    data object TvInputClicked : HomeIntent
    data object ToggleKidModeClicked : HomeIntent
    data class AppsChanged(val installed: List<InstalledApp>) : HomeIntent
    data class ShortcutsChanged(val shortcuts: List<ShortcutTile>) : HomeIntent
    data class OrderChanged(val order: List<String>) : HomeIntent
    data class CustomizationsChanged(val customizations: Map<String, AppCustomization>) : HomeIntent
    data class AppearanceChanged(val appearance: Appearance) : HomeIntent
    data class WallpaperChanged(val uri: String?) : HomeIntent
    data class WallpaperConfigChanged(val config: WallpaperConfig) : HomeIntent
    data class ClockChanged(val reading: ClockReading) : HomeIntent
    data class GoogleAccountChanged(val account: GoogleAccount?) : HomeIntent
    data class SystemStatusChanged(val status: SystemStatus) : HomeIntent
    data class SecurityChanged(val security: ParentalControlConfig) : HomeIntent
    data class WeatherConfigChanged(val config: WeatherSettingsConfig) : HomeIntent
    data class WeatherChanged(val weather: WeatherInfo?) : HomeIntent
    data class NowPlayingChanged(val nowPlaying: NowPlayingInfo?) : HomeIntent
    data object MediaPlayPauseClicked : HomeIntent
    data object MediaNextClicked : HomeIntent
    data object MediaPreviousClicked : HomeIntent
    data class MenuAction(val action: TileAction) : HomeIntent
    data object MenuDismissed : HomeIntent
    data object MoveLeft : HomeIntent
    data object MoveRight : HomeIntent
    data object MoveConfirm : HomeIntent
    data object MoveCancel : HomeIntent
    data class RenameSubmitted(val name: String) : HomeIntent
    data object RenameDismissed : HomeIntent
    data class CategoryAssigned(val category: Category?) : HomeIntent
    data object CategoryPickerDismissed : HomeIntent
    data object PinVerified : HomeIntent
    data object PinDismissed : HomeIntent
    data class SetCustomArtwork(val key: String, val path: String, val isBanner: Boolean) : HomeIntent
    data class ClearCustomArtwork(val key: String) : HomeIntent
    data class ToggleLockApp(val key: String) : HomeIntent
}

/** What happens once, outside the state. */
sealed interface HomeEffect : UiEffect {
    data class OpenApp(val app: InstalledApp) : HomeEffect
    data object OpenSearch : HomeEffect
    data object OpenSettings : HomeEffect
    data object OpenAccountPicker : HomeEffect
    data class OpenAppInfo(val packageName: String) : HomeEffect
    data class UninstallApp(val packageName: String) : HomeEffect
    data object OpenNetworkSettings : HomeEffect
    data object OpenBluetoothSettings : HomeEffect
    data object OpenSystemSettings : HomeEffect
    data object OpenTvInputs : HomeEffect
    data class ToggleKidMode(val enabled: Boolean) : HomeEffect
    data class PickCustomArtwork(
        val app: InstalledApp,
        val isBanner: Boolean,
        val oldPath: String? = null,
    ) : HomeEffect
    data class ClearCustomArtwork(
        val app: InstalledApp,
        val iconPath: String?,
        val bannerPath: String?,
    ) : HomeEffect
}
