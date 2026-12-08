package dev.nyawit.feature.settings.appearance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalThemeStyleComponent
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.NyawitTheme
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.core.ui.designsystem.ThemeBackdrop
import dev.nyawit.core.ui.designsystem.styleComponentOf
import dev.nyawit.domain.appearance.AppSortOrder
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.appearance.HomeLayout
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.ThemeStyle
import dev.nyawit.domain.appearance.ThemeStyleCategory
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.domain.appearance.category
import dev.nyawit.domain.appearance.colorRoles
import dev.nyawit.domain.appearance.visualSpecOf
import dev.nyawit.feature.settings.R

/** One lazy-list row of the Appearance editor's left column. */
private sealed interface AppearanceListItem {
    data class Header(val category: ThemeStyleCategory, val styles: List<ThemeStyle>) : AppearanceListItem
    data class RowCards(val styles: List<ThemeStyle>) : AppearanceListItem
}

/**
 * Two-column TV Appearance Studio:
 * - Left: Dark / Light ThemeStyle selector where each card renders using THAT style's own
 *   dedicated [ThemeStyleComponent] (no shared custom style widget) + tile & clock controls.
 * - Right: Pinned live preview using [NyawitTheme] + active style trait badges.
 */
@Composable
fun AppearanceScreen(
    state: AppearanceState,
    onIntent: (AppearanceIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val appearance = state.appearance
    val currentOnIntent by rememberUpdatedState(onIntent)
    val onStyleSelected: (ThemeStyle) -> Unit = remember {
        { style -> currentOnIntent(AppearanceIntent.StyleSelected(style)) }
    }
    var selectedCategory by rememberSaveable {
        mutableStateOf<ThemeStyleCategory?>(null)
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val visibleCategories = remember(selectedCategory) {
            selectedCategory?.let(::listOf) ?: ThemeStyleCategory.entries
        }
        val categoryItems = remember(visibleCategories) {
            visibleCategories.flatMap { category ->
                val styles = ThemeStyle.entries.filter { it.category == category }
                listOf<AppearanceListItem>(AppearanceListItem.Header(category, styles)) +
                    styles.chunked(3).map { AppearanceListItem.RowCards(it) }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1.45f)
                .fillMaxHeight()
                .padding(end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "appearance-title") {
                Text(
                    text = stringResource(R.string.appearance_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            item(key = "style-chips") {
                Section(stringResource(R.string.appearance_style)) {
                    FlowRowGroup {
                        OptionChip(
                            label = "${stringResource(R.string.style_cat_all)} (${ThemeStyle.entries.size})",
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                        )
                        ThemeStyleCategory.entries.forEach { category ->
                            val count = remember(category) {
                                ThemeStyle.entries.count { it.category == category }
                            }
                            OptionChip(
                                label = "${stringResource(category.labelResource())} ($count)",
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                            )
                        }
                    }
                }
            }

            items(
                categoryItems,
                key = { item ->
                    when (item) {
                        is AppearanceListItem.Header -> "header-${item.category.name}"
                        is AppearanceListItem.RowCards -> "row-${item.styles.first().name}"
                    }
                },
            ) { item ->
                when (item) {
                    is AppearanceListItem.Header -> Text(
                        text = "${stringResource(item.category.labelResource())} (${item.styles.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    is AppearanceListItem.RowCards -> Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        item.styles.forEach { style ->
                            key(style) {
                                ThemeStyleCard(
                                    style = style,
                                    selected = appearance.theme.style == style,
                                    onStyleSelected = onStyleSelected,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "auto-theme") {
                Section(stringResource(R.string.appearance_auto_theme)) {
                FlowRowGroup {
                    OptionChip(
                        label = stringResource(
                            if (appearance.autoTheme.enabled) {
                                R.string.appearance_auto_theme_on
                            } else {
                                R.string.appearance_auto_theme_off
                            },
                        ),
                        selected = appearance.autoTheme.enabled,
                        onClick = { onIntent(AppearanceIntent.AutoThemeToggled) },
                    )
                    if (appearance.autoTheme.enabled) {
                        TraitBadge(
                            text = stringResource(
                                R.string.appearance_auto_day_badge,
                                stringResource(appearance.autoTheme.dayStyle.labelResource()),
                            ),
                            shape = RoundedCornerShape(LocalThemeVisualSpec.current.chipCornerDp.dp),
                        )
                        TraitBadge(
                            text = stringResource(
                                R.string.appearance_auto_night_badge,
                                stringResource(appearance.autoTheme.nightStyle.labelResource()),
                            ),
                            shape = RoundedCornerShape(LocalThemeVisualSpec.current.chipCornerDp.dp),
                        )
                    }
                }
                }
            }

            item(key = "home-layout") {
                Section(stringResource(R.string.appearance_home_layout)) {
                    FlowRowGroup {
                        HomeLayout.entries.forEach { layout ->
                            OptionChip(
                                label = stringResource(layout.labelResource()),
                                selected = appearance.homeLayout == layout,
                                onClick = { onIntent(AppearanceIntent.HomeLayoutSelected(layout)) },
                            )
                        }
                    }
                }
            }

            item(key = "sort-order") {
                Section(stringResource(R.string.appearance_sort_order)) {
                FlowRowGroup {
                    OptionChip(
                        label = stringResource(R.string.appearance_sort_custom),
                        selected = appearance.sortOrder == AppSortOrder.CUSTOM,
                        onClick = { onIntent(AppearanceIntent.SortOrderSelected(AppSortOrder.CUSTOM)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_sort_recent),
                        selected = appearance.sortOrder == AppSortOrder.RECENT,
                        onClick = { onIntent(AppearanceIntent.SortOrderSelected(AppSortOrder.RECENT)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_sort_name),
                        selected = appearance.sortOrder == AppSortOrder.NAME,
                        onClick = { onIntent(AppearanceIntent.SortOrderSelected(AppSortOrder.NAME)) },
                    )
                }
                }
            }

            item(key = "tile-style") {
                Section(stringResource(R.string.appearance_tile_style)) {
                FlowRowGroup {
                    OptionChip(
                        label = stringResource(R.string.appearance_tile_auto),
                        selected = appearance.tileStyle == TileStyle.AUTO,
                        onClick = { onIntent(AppearanceIntent.TileStyleSelected(TileStyle.AUTO)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_tile_icon),
                        selected = appearance.tileStyle == TileStyle.ICON_CARD,
                        onClick = { onIntent(AppearanceIntent.TileStyleSelected(TileStyle.ICON_CARD)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_tile_monogram),
                        selected = appearance.tileStyle == TileStyle.MONOGRAM,
                        onClick = { onIntent(AppearanceIntent.TileStyleSelected(TileStyle.MONOGRAM)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_tile_compact),
                        selected = appearance.tileStyle == TileStyle.COMPACT,
                        onClick = { onIntent(AppearanceIntent.TileStyleSelected(TileStyle.COMPACT)) },
                    )
                }
                }
            }

            item(key = "tile-size") {
                Section(stringResource(R.string.appearance_tile_size)) {
                FlowRowGroup {
                    TileSizeOption(Appearance.SmallTile, R.string.appearance_tile_small, appearance, onIntent)
                    TileSizeOption(Appearance.MediumTile, R.string.appearance_tile_medium, appearance, onIntent)
                    TileSizeOption(Appearance.LargeTile, R.string.appearance_tile_large, appearance, onIntent)
                }
                }
            }

            item(key = "app-names") {
                Section(stringResource(R.string.appearance_app_names)) {
                OptionChip(
                    label = stringResource(
                        if (appearance.showAppNames) R.string.appearance_app_names_on else R.string.appearance_app_names_off,
                    ),
                    selected = appearance.showAppNames,
                    onClick = { onIntent(AppearanceIntent.AppNamesToggled) },
                )
                }
            }

            item(key = "clock-style") {
                Section(stringResource(R.string.appearance_clock_style)) {
                FlowRowGroup {
                    OptionChip(
                        label = stringResource(R.string.appearance_clock_compact),
                        selected = appearance.clockStyle == ClockStyle.COMPACT,
                        onClick = { onIntent(AppearanceIntent.ClockStyleSelected(ClockStyle.COMPACT)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_clock_editorial),
                        selected = appearance.clockStyle == ClockStyle.EDITORIAL,
                        onClick = { onIntent(AppearanceIntent.ClockStyleSelected(ClockStyle.EDITORIAL)) },
                    )
                    OptionChip(
                        label = stringResource(R.string.appearance_clock_hidden),
                        selected = appearance.clockStyle == ClockStyle.HIDDEN,
                        onClick = { onIntent(AppearanceIntent.ClockStyleSelected(ClockStyle.HIDDEN)) },
                    )
                }
            }
            }

            item(key = "icon-pack") {
                Section(stringResource(R.string.appearance_icon_pack)) {
                    FlowRowGroup {
                        OptionChip(
                            label = stringResource(R.string.appearance_icon_pack_default),
                            selected = appearance.iconPackPackage == null,
                            onClick = { onIntent(AppearanceIntent.IconPackSelected(null)) },
                        )
                        state.iconPacks.forEach { pack ->
                            key(pack.packageName) {
                                OptionChip(
                                    label = pack.label,
                                    selected = appearance.iconPackPackage == pack.packageName,
                                    onClick = { onIntent(AppearanceIntent.IconPackSelected(pack.packageName)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.85f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.appearance_preview),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AppearancePreview(
                appearance = appearance,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            )
            ActiveStyleTraitsRow(appearance.theme.style)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveStyleTraitsRow(style: ThemeStyle) {
    val activeSpec = LocalThemeVisualSpec.current
    val chipShape = RoundedCornerShape(activeSpec.chipCornerDp.dp)

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TraitBadge(stringResource(style.category.labelResource()), chipShape)
        TraitBadge(stringResource(activeSpec.surfaceFinish.labelResource()), chipShape)
        TraitBadge(stringResource(activeSpec.typographyTone.labelResource()), chipShape)
        TraitBadge(stringResource(R.string.trait_corner, activeSpec.cornerDp), chipShape)
    }
}

@Composable
private fun TraitBadge(text: String, shape: RoundedCornerShape) {
    Box(
        modifier = Modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp, lineHeight = 13.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * Self-previewing card rendered using THAT [style]'s own dedicated [ThemeStyleComponent]
 * (`Backdrop` + `CarouselCard`) so every card showcases its own unique component design.
 */
@Composable
private fun ThemeStyleCard(
    style: ThemeStyle,
    selected: Boolean,
    onStyleSelected: (ThemeStyle) -> Unit,
) {
    val cardRoles = remember(style) { colorRoles(ThemeAppearance(style = style)) }
    val cardSpec = remember(style) { visualSpecOf(style) }
    val cardComponent = remember(style) { styleComponentOf(style) }

    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.05f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "styleCardScale",
    )

    Box(
        modifier = Modifier
            .width(124.dp)
            .height(60.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { focused = it.isFocused }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onStyleSelected(style) },
            ),
        propagateMinConstraints = true,
    ) {
        cardComponent.CarouselCard(
            focused = focused,
            selected = selected,
            roles = cardRoles,
            modifier = Modifier,
        ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ThemeBackdrop(
                appearance = ThemeAppearance(style = style),
                thumbnail = true,
                modifier = Modifier.fillMaxSize(),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(minOf(cardSpec.cornerDp, 5).dp))
                            .background(Color(cardRoles.surface).copy(alpha = 0.90f))
                            .border(1.dp, Color(cardRoles.cardBorder), RoundedCornerShape(minOf(cardSpec.cornerDp, 5).dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(cardRoles.homeAccent)),
                            )
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(cardRoles.onSurface).copy(alpha = 0.7f)),
                            )
                        }
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(cardRoles.homeAccent)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = null,
                                tint = Color(cardRoles.onPrimary),
                                modifier = Modifier.size(9.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(minOf(cardSpec.cornerDp, 5).dp))
                        .background(Color(cardRoles.surface).copy(alpha = 0.85f))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = stringResource(style.labelResource()),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, lineHeight = 13.sp),
                        color = Color(cardRoles.onSurface),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(cardSpec.surfaceFinish.labelResource()),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 9.sp, lineHeight = 11.sp),
                        color = Color(cardRoles.onSurfaceVariant),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun TileSizeOption(
    sizeDp: Int,
    label: Int,
    appearance: Appearance,
    onIntent: (AppearanceIntent) -> Unit,
) {
    OptionChip(
        label = stringResource(label),
        selected = appearance.tileSizeDp == sizeDp,
        onClick = { onIntent(AppearanceIntent.TileSizeSelected(sizeDp)) },
    )
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowGroup(
    modifier: Modifier = Modifier,
    content: @Composable FlowRowScope.() -> Unit,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        content = content,
    )
}

private typealias FlowRowScope = androidx.compose.foundation.layout.FlowRowScope

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = selected,
        modifier = modifier.height(28.dp),
        shape = RoundedCornerShape(spec.chipCornerDp.dp),
        cornerDp = spec.chipCornerDp.dp,
    ) { focused ->
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                focused -> MaterialTheme.colorScheme.inverseOnSurface
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }
}

/** Live miniature Home screen rendered using the selected style's own [ThemeStyleComponent]. */
@Composable
private fun AppearancePreview(
    appearance: Appearance,
    modifier: Modifier = Modifier,
) {
    NyawitTheme(appearance = appearance.theme) {
        val roles = remember(appearance.theme) { colorRoles(appearance.theme) }
        val spec = LocalThemeVisualSpec.current
        val styleComponent = LocalThemeStyleComponent.current
        val clockFont = if (spec.prefersMonospaceClock) FontFamily.Monospace else FontFamily.Default

        StyledPanel(modifier = modifier) {
            ThemeBackdrop(
                appearance = appearance.theme,
                thumbnail = true,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf("Search", "Set").forEach { item ->
                            PreviewMiniPill(
                                label = item,
                                selected = false,
                                roles = roles,
                                chipCornerDp = spec.chipCornerDp,
                                styleComponent = styleComponent,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf("All", "TV", "Games").forEachIndexed { i, tab ->
                            PreviewMiniPill(
                                label = tab,
                                selected = i == 0,
                                roles = roles,
                                chipCornerDp = spec.chipCornerDp,
                                styleComponent = styleComponent,
                            )
                        }
                    }
                }

                val previewTileHeight = when (appearance.tileSizeDp) {
                    Appearance.SmallTile -> 38.dp
                    Appearance.LargeTile -> 50.dp
                    else -> 44.dp
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf("Play", "Video", "Music").forEachIndexed { index, name ->
                        val isCarousel = appearance.homeLayout == HomeLayout.CAROUSEL
                        val focused = index == 1
                        val tilt = if (isCarousel) {
                            when (index) {
                                0 -> 24f
                                2 -> -24f
                                else -> 0f
                            }
                        } else {
                            0f
                        }
                        val cardWeight = if (isCarousel && focused) 1.25f else if (isCarousel) 0.88f else 1f
                        val cardHeight = if (isCarousel) {
                            previewTileHeight + if (focused) 10.dp else -4.dp
                        } else {
                            previewTileHeight
                        }
                        styleComponent.CarouselCard(
                            focused = focused,
                            selected = focused,
                            roles = roles,
                            modifier = Modifier
                                .weight(cardWeight)
                                .height(cardHeight)
                                .graphicsLayer {
                                    rotationY = tilt
                                    cameraDistance = 16f * density
                                },
                        ) {
                            Column(
                                modifier = Modifier.padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (focused) 18.dp else 14.dp)
                                        .clip(if (spec.cornerDp <= 10) RoundedCornerShape(4.dp) else CircleShape)
                                        .background(
                                            if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                        ),
                                )
                                if (appearance.showAppNames || focused) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 9.sp, lineHeight = 11.sp),
                                        color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Video",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = "v2.4",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 9.sp, lineHeight = 11.sp),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = stringResource(appearance.theme.style.labelResource()),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 9.sp, lineHeight = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (appearance.clockStyle != ClockStyle.HIDDEN) {
                        val clockStyle = if (appearance.clockStyle == ClockStyle.EDITORIAL) {
                            MaterialTheme.typography.headlineMedium.copy(fontSize = 14.sp, lineHeight = 16.sp)
                        } else {
                            MaterialTheme.typography.titleLarge.copy(fontSize = 12.sp, lineHeight = 14.sp)
                        }
                        Text(
                            text = "20:26",
                            style = if (spec.prefersMonospaceClock) clockStyle.copy(fontFamily = clockFont) else clockStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewMiniPill(
    label: String,
    selected: Boolean,
    roles: dev.nyawit.domain.appearance.ColorRoles,
    chipCornerDp: Int,
    styleComponent: dev.nyawit.core.ui.designsystem.ThemeStyleComponent,
) {
    styleComponent.TileSurface(
        focused = false,
        selected = selected,
        roles = roles,
        shape = RoundedCornerShape(chipCornerDp.dp),
        modifier = Modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 8.sp, lineHeight = 10.sp),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
    }
}
