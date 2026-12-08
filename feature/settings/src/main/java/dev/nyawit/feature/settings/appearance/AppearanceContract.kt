package dev.nyawit.feature.settings.appearance

import androidx.compose.runtime.Immutable
import dev.nyawit.core.ui.mvi.UiEffect
import dev.nyawit.core.ui.mvi.UiIntent
import dev.nyawit.core.ui.mvi.UiState
import dev.nyawit.domain.appearance.AppSortOrder
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.appearance.HomeLayout
import dev.nyawit.domain.appearance.ThemeStyle
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.domain.apps.IconPackInfo

@Immutable
data class AppearanceState(
    val appearance: Appearance = Appearance.Default,
    val iconPacks: List<IconPackInfo> = emptyList(),
) : UiState

sealed interface AppearanceIntent : UiIntent {
    data object Started : AppearanceIntent
    data object Stopped : AppearanceIntent
    data class StyleSelected(val style: ThemeStyle) : AppearanceIntent
    data object AutoThemeToggled : AppearanceIntent
    data object AppNamesToggled : AppearanceIntent
    data class TileSizeSelected(val sizeDp: Int) : AppearanceIntent
    data class TileStyleSelected(val tileStyle: TileStyle) : AppearanceIntent
    data class ClockStyleSelected(val clockStyle: ClockStyle) : AppearanceIntent
    data class HomeLayoutSelected(val layout: HomeLayout) : AppearanceIntent
    data class SortOrderSelected(val sortOrder: AppSortOrder) : AppearanceIntent
    data class IconPackSelected(val packageName: String?) : AppearanceIntent
}

sealed interface AppearanceEffect : UiEffect
