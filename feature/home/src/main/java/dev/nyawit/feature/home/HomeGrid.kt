package dev.nyawit.feature.home

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.domain.apps.AppCategory
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp

internal sealed interface HomeRowKey {
    data object Pinned : HomeRowKey
    data class CategoryRow(val category: Category) : HomeRowKey
}

internal data class HomeAppSection(
    val key: HomeRowKey,
    val apps: List<HomeApp>,
)

/** Multi-column adaptive grid layout for [HomeLayout.GRID]. */
@Composable
internal fun HomeGrid(
    state: HomeState,
    contentFocus: FocusRequester,
    onIntent: (HomeIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
    modifier: Modifier = Modifier,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)? = null,
) {
    val apps = state.shownApps
    if (apps.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyAppsMessage(loading = state.loading)
        }
        return
    }

    val spec = LocalThemeVisualSpec.current
    val move = state.move
    val moving = move != null
    val focusKey = state.focusedApp?.key ?: apps.firstOrNull()?.key
    val gridState = rememberLazyGridState()
    val (tileWidth, tileHeight) = gridTileDimensions(
        tileSizeDp = state.appearance.tileSizeDp,
        tileStyle = state.appearance.tileStyle,
        showAppNames = state.appearance.showAppNames,
    )
    val metrics = gridCardMetrics(state.appearance.tileSizeDp)
    val caches = rememberAppArtworkCaches(
        apps = apps,
        customizations = state.customizations,
        iconPackPackage = state.appearance.iconPackPackage,
        tileStyle = state.appearance.tileStyle,
        loadAppIcon = loadAppIcon,
        loadAppBanner = loadAppBanner,
        loadAppArtwork = loadAppArtwork,
    )

    LaunchedEffect(move?.index, move != null) {
        if (move != null) {
            val idx = move.index
            if (idx in apps.indices) {
                gridState.animateScrollToItem(idx)
            }
            runCatching { contentFocus.requestFocus() }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = tileWidth),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(apps, key = { it.key }) { app ->
            val isFocusTarget = app.key == focusKey
            val isMovingTile = move?.movingKey == app.key
            val tileModifier = Modifier
                .animateItem()
                .fillMaxWidth()
                .height(tileHeight)
                .let { base -> if (isFocusTarget) base.focusRequester(contentFocus) else base }
                .let { base ->
                    if (isMovingTile) {
                        base.onPreviewKeyEvent { event ->
                            when (event.key) {
                                Key.DirectionLeft -> {
                                    if (event.type == KeyEventType.KeyDown) onIntent(HomeIntent.MoveLeft)
                                    true
                                }
                                Key.DirectionRight -> {
                                    if (event.type == KeyEventType.KeyDown) onIntent(HomeIntent.MoveRight)
                                    true
                                }
                                Key.DirectionUp, Key.DirectionDown -> true
                                else -> false
                            }
                        }
                    } else {
                        base
                    }
                }

            FocusableTile(
                onClick = {
                    if (moving) {
                        onIntent(HomeIntent.MoveConfirm)
                    } else {
                        onIntent(HomeIntent.AppClicked(app.key))
                    }
                },
                onLongClick = if (moving) {
                    null
                } else {
                    { onIntent(HomeIntent.AppLongClicked(app.key)) }
                },
                onFocused = { focused ->
                    if (focused && !moving) {
                        onIntent(HomeIntent.AppFocused(app.key))
                    }
                },
                selected = isMovingTile,
                modifier = tileModifier,
                shape = RoundedCornerShape(spec.cornerDp.dp),
            ) { focused ->
                val custom = state.customizations[app.key]
                AppCardContent(
                    app = app,
                    isFocused = focused,
                    isLocked = app.key in state.security.lockedAppKeys,
                    showLabel = state.appearance.showAppNames,
                    tileStyle = state.appearance.tileStyle,
                    metrics = metrics,
                    caches = caches,
                    customIconPath = custom?.customIconPath,
                    customBannerPath = custom?.customBannerPath,
                    iconPackPackage = state.appearance.iconPackPackage,
                    loadAppIcon = loadAppIcon,
                    loadAppBanner = loadAppBanner,
                    loadAppArtwork = loadAppArtwork,
                )
            }
        }
    }
}

/** Grouped category rows layout for [HomeLayout.SPOTLIGHT_GRID]. */
@Composable
internal fun HomeGroupedRows(
    state: HomeState,
    contentFocus: FocusRequester,
    onIntent: (HomeIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
    modifier: Modifier = Modifier,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)? = null,
) {
    val apps = state.shownApps
    if (apps.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyAppsMessage(loading = state.loading)
        }
        return
    }

    val spec = LocalThemeVisualSpec.current
    val sections = remember(apps, state.category) {
        buildHomeSections(apps, state.category)
    }
    val focusKey = state.focusedApp?.key ?: apps.firstOrNull()?.key
    val focusSectionKey = remember(sections, focusKey) {
        sections.firstOrNull { section -> section.apps.any { it.key == focusKey } }?.key
            ?: sections.firstOrNull()?.key
    }
    val (tileWidth, tileHeight) = gridTileDimensions(
        tileSizeDp = state.appearance.tileSizeDp,
        tileStyle = state.appearance.tileStyle,
        showAppNames = state.appearance.showAppNames,
    )
    val metrics = gridCardMetrics(state.appearance.tileSizeDp)
    val caches = rememberAppArtworkCaches(
        apps = apps,
        customizations = state.customizations,
        iconPackPackage = state.appearance.iconPackPackage,
        tileStyle = state.appearance.tileStyle,
        loadAppIcon = loadAppIcon,
        loadAppBanner = loadAppBanner,
        loadAppArtwork = loadAppArtwork,
    )
    val columnState = rememberLazyListState()

    LazyColumn(
        state = columnState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(sections, key = { it.key.stableId() }) { section ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(section.key.labelResource()),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(section.apps, key = { "${section.key.stableId()}_${it.key}" }) { app ->
                        val isFocusTarget = section.key == focusSectionKey && app.key == focusKey
                        val tileModifier = Modifier
                            .size(width = tileWidth, height = tileHeight)
                            .let { base -> if (isFocusTarget) base.focusRequester(contentFocus) else base }

                        FocusableTile(
                            onClick = { onIntent(HomeIntent.AppClicked(app.key)) },
                            onLongClick = { onIntent(HomeIntent.AppLongClicked(app.key)) },
                            onFocused = { focused ->
                                if (focused) {
                                    onIntent(HomeIntent.AppFocused(app.key))
                                }
                            },
                            modifier = tileModifier,
                            shape = RoundedCornerShape(spec.cornerDp.dp),
                        ) { focused ->
                            val custom = state.customizations[app.key]
                            AppCardContent(
                                app = app,
                                isFocused = focused,
                                isLocked = app.key in state.security.lockedAppKeys,
                                showLabel = state.appearance.showAppNames,
                                tileStyle = state.appearance.tileStyle,
                                metrics = metrics,
                                caches = caches,
                                customIconPath = custom?.customIconPath,
                                customBannerPath = custom?.customBannerPath,
                                iconPackPackage = state.appearance.iconPackPackage,
                                loadAppIcon = loadAppIcon,
                                loadAppBanner = loadAppBanner,
                                loadAppArtwork = loadAppArtwork,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Builds grouped app sections: Pinned + TV / Games / Media / Other for ALL, or one row when filtered. */
internal fun buildHomeSections(
    apps: List<HomeApp>,
    selectedCategory: Category,
): List<HomeAppSection> {
    if (apps.isEmpty()) return emptyList()
    if (selectedCategory != Category.ALL) {
        return listOf(HomeAppSection(HomeRowKey.CategoryRow(selectedCategory), apps))
    }

    val sections = mutableListOf<HomeAppSection>()
    val pinned = apps.filter { it.pinned }
    if (pinned.isNotEmpty()) {
        sections += HomeAppSection(HomeRowKey.Pinned, pinned)
    }

    listOf(Category.TV, Category.GAMES, Category.MEDIA, Category.OTHER).forEach { cat ->
        val matching = apps.filter { it.matchesHomeCategory(cat) }
        if (matching.isNotEmpty()) {
            sections += HomeAppSection(HomeRowKey.CategoryRow(cat), matching)
        }
    }
    return sections
}

internal fun HomeApp.matchesHomeCategory(category: Category): Boolean {
    val override = (categoryOverride ?: app.shortcut?.category)?.takeIf { it != Category.ALL }
    return when (category) {
        Category.ALL -> true
        Category.TV -> if (override != null) override == Category.TV else tvApp
        Category.GAMES -> if (override != null) override == Category.GAMES else appCategory == AppCategory.GAME
        Category.MEDIA -> if (override != null) override == Category.MEDIA else appCategory == AppCategory.MEDIA
        Category.OTHER -> if (override != null) override == Category.OTHER else appCategory == AppCategory.OTHER
    }
}

private fun HomeRowKey.stableId(): String = when (this) {
    HomeRowKey.Pinned -> "pinned"
    is HomeRowKey.CategoryRow -> "cat_${category.name}"
}

private fun HomeRowKey.labelResource(): Int = when (this) {
    HomeRowKey.Pinned -> R.string.home_section_pinned
    is HomeRowKey.CategoryRow -> when (category) {
        Category.ALL -> R.string.home_all
        Category.TV -> R.string.home_section_tv
        Category.GAMES -> R.string.home_section_games
        Category.MEDIA -> R.string.home_section_media
        Category.OTHER -> R.string.home_section_other
    }
}

private fun gridTileDimensions(
    tileSizeDp: Int,
    tileStyle: TileStyle,
    showAppNames: Boolean,
): Pair<Dp, Dp> {
    val width = tileSizeDp.dp
    val height = when (tileStyle) {
        TileStyle.COMPACT -> when (tileSizeDp) {
            Appearance.SmallTile -> 72.dp
            Appearance.LargeTile -> 92.dp
            else -> 82.dp
        }
        else -> when (tileSizeDp) {
            Appearance.SmallTile -> if (showAppNames) 104.dp else 92.dp
            Appearance.LargeTile -> if (showAppNames) 144.dp else 126.dp
            else -> if (showAppNames) 122.dp else 108.dp
        }
    }
    return width to height
}

@Composable
private fun gridCardMetrics(tileSizeDp: Int): AppCardMetrics = when (tileSizeDp) {
    Appearance.SmallTile -> AppCardMetrics(
        compactBadgeSize = 36.dp,
        regularBadgeSize = 44.dp,
        horizontalPadding = 10.dp,
        verticalPadding = 8.dp,
        spacing = 6.dp,
        textStyle = MaterialTheme.typography.titleMedium,
    )
    Appearance.LargeTile -> AppCardMetrics(
        compactBadgeSize = 48.dp,
        regularBadgeSize = 62.dp,
        horizontalPadding = 14.dp,
        verticalPadding = 12.dp,
        spacing = 8.dp,
        textStyle = MaterialTheme.typography.titleLarge,
    )
    else -> AppCardMetrics(
        compactBadgeSize = 42.dp,
        regularBadgeSize = 52.dp,
        horizontalPadding = 12.dp,
        verticalPadding = 10.dp,
        spacing = 8.dp,
        textStyle = MaterialTheme.typography.titleMedium,
    )
}
