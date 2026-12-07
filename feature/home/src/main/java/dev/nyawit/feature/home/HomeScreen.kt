package dev.nyawit.feature.home

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.nyawit.core.ui.designsystem.AppIconBadge
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalColorRoles
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.StyledPanel
import dev.nyawit.core.ui.designsystem.ThemeBackdrop
import dev.nyawit.core.ui.designsystem.TvCenterCarousel
import dev.nyawit.core.utils.text
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.domain.apps.AppCategory
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.system.NetworkType
import kotlinx.coroutines.delay

/**
 * The home screen:
 * - Top-Left: Search, Settings, and signed-in Google Account.
 * - Top-Right: Category filter chips.
 * - Center: Single-row horizontal carousel with focus fixed on the center slot.
 * - Bottom-Left: Focused app name, description, and version.
 * - Bottom-Right: Clock and date.
 */
@Composable
fun HomeScreen(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    loadWallpaper: suspend (String, Int) -> Bitmap?,
    loadAppIcon: suspend (String, String) -> Bitmap? = { _, _ -> null },
    loadAppBanner: suspend (String, String) -> Bitmap? = { _, _ -> null },
    modifier: Modifier = Modifier,
) {
    val moving = state.move != null
    val carouselFocus = remember { FocusRequester() }
    var initialFocusSet by remember { mutableStateOf(false) }
    val overlayOrMoveOpen = state.menu != null || state.rename != null || state.categoryPicker != null || moving
    var wasOverlayOrMoveOpen by remember { mutableStateOf(overlayOrMoveOpen) }

    var ambientVisible by remember { mutableStateOf(false) }
    var wasAmbientVisible by remember { mutableStateOf(false) }
    var idleTick by remember { mutableStateOf(0) }
    var swallowWakeKeyUp by remember { mutableStateOf(false) }

    LaunchedEffect(state.shownApps.isNotEmpty()) {
        if (state.shownApps.isNotEmpty() && !initialFocusSet) {
            initialFocusSet = true
            runCatching { carouselFocus.requestFocus() }
        }
    }

    LaunchedEffect(moving, overlayOrMoveOpen) {
        if (moving) {
            runCatching { carouselFocus.requestFocus() }
        } else if (wasOverlayOrMoveOpen && !overlayOrMoveOpen && state.shownApps.isNotEmpty()) {
            runCatching { carouselFocus.requestFocus() }
        }
        wasOverlayOrMoveOpen = overlayOrMoveOpen
    }

    LaunchedEffect(state.appearance.ambientAfterMinutes, idleTick, overlayOrMoveOpen) {
        val minutes = state.appearance.ambientAfterMinutes
        if (minutes <= 0 || overlayOrMoveOpen) {
            ambientVisible = false
            return@LaunchedEffect
        }
        delay(minutes * 60_000L)
        ambientVisible = true
    }

    LaunchedEffect(ambientVisible) {
        if (wasAmbientVisible && !ambientVisible && state.shownApps.isNotEmpty()) {
            runCatching { carouselFocus.requestFocus() }
        }
        wasAmbientVisible = ambientVisible
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                idleTick++
                if (ambientVisible) {
                    if (event.type == KeyEventType.KeyDown) {
                        swallowWakeKeyUp = true
                        ambientVisible = false
                    }
                    true
                } else if (swallowWakeKeyUp && event.type == KeyEventType.KeyUp) {
                    swallowWakeKeyUp = false
                    true
                } else {
                    false
                }
            },
    ) {
        Wallpaper(state, loadWallpaper)

        val dimAlpha = if (state.wallpaperUri != null) {
            state.appearance.backgroundDim.coerceIn(0, 100) / 100f
        } else {
            state.appearance.backgroundDim.coerceIn(0, 100) / 250f
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimAlpha)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 36.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            TopBar(state = state, onIntent = onIntent)

            // Center single-row horizontal carousel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (moving) {
                        MoveBanner(state)
                        Spacer(Modifier.height(14.dp))
                    }

                    CenterAppsCarousel(
                        state = state,
                        carouselFocus = carouselFocus,
                        onIntent = onIntent,
                        loadAppIcon = loadAppIcon,
                        loadAppBanner = loadAppBanner,
                    )
                }
            }

            BottomBar(state = state)
        }

        BackHandler(enabled = moving) { onIntent(HomeIntent.MoveCancel) }

        state.menu?.let { menu ->
            val menuApp = state.apps.firstOrNull { it.key == menu.appKey }
            TileMenuDialog(
                menu = menu,
                app = menuApp,
                loadAppIcon = loadAppIcon,
                onAction = { action -> onIntent(HomeIntent.MenuAction(action)) },
                onDismiss = { onIntent(HomeIntent.MenuDismissed) },
            )
        }

        state.rename?.let { rename ->
            RenameDialog(
                rename = rename,
                onSubmit = { name -> onIntent(HomeIntent.RenameSubmitted(name)) },
                onDismiss = { onIntent(HomeIntent.RenameDismissed) },
            )
        }

        state.categoryPicker?.let { picker ->
            CategoryPickerDialog(
                picker = picker,
                onSelect = { category -> onIntent(HomeIntent.CategoryAssigned(category)) },
                onDismiss = { onIntent(HomeIntent.CategoryPickerDismissed) },
            )
        }

        AmbientClockOverlay(
            visible = ambientVisible,
            state = state,
            onWake = {
                idleTick++
                ambientVisible = false
            },
        )
    }
}

@Composable
private fun Wallpaper(state: HomeState, loadWallpaper: suspend (String, Int) -> Bitmap?) {
    Box(Modifier.fillMaxSize()) {
        ThemeBackdrop(blurDp = state.appearance.wallpaperBlurDp)
        val picture by produceState<ImageBitmap?>(
            initialValue = null,
            state.wallpaperUri,
            state.appearance.wallpaperBlurDp,
        ) {
            value = state.wallpaperUri?.let { uri ->
                loadWallpaper(uri, state.appearance.wallpaperBlurDp)?.asImageBitmap()
            }
        }
        picture?.let { image ->
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun TopBar(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    val spec = LocalThemeVisualSpec.current
    val chipShape = RoundedCornerShape(spec.chipCornerDp.dp)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top-Left: Search, Settings, Google Account
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TopActionButton(
                icon = AppIcons.Search,
                label = stringResource(R.string.home_search),
                shape = chipShape,
                onClick = { onIntent(HomeIntent.SearchClicked) },
            )
            TopActionButton(
                icon = AppIcons.Settings,
                label = stringResource(R.string.home_settings),
                shape = chipShape,
                onClick = { onIntent(HomeIntent.SettingsClicked) },
            )
            AccountButton(
                email = state.googleAccount?.email,
                shape = chipShape,
                onClick = { onIntent(HomeIntent.AccountClicked) },
            )
        }

        // Quick System Status & Shortcuts
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val networkIcon = when (state.systemStatus.networkType) {
                NetworkType.ETHERNET -> AppIcons.Ethernet
                NetworkType.WIFI, NetworkType.OTHER -> AppIcons.Wifi
                NetworkType.NONE -> AppIcons.WifiOff
            }
            TopIconStatusButton(
                icon = networkIcon,
                contentDescription = stringResource(R.string.home_status_network),
                active = state.systemStatus.networkType != NetworkType.NONE,
                warning = state.systemStatus.networkType == NetworkType.NONE,
                shape = chipShape,
                onClick = { onIntent(HomeIntent.NetworkClicked) },
            )
            TopIconStatusButton(
                icon = AppIcons.Bluetooth,
                contentDescription = stringResource(R.string.home_status_bluetooth),
                active = state.systemStatus.bluetoothEnabled,
                warning = false,
                shape = chipShape,
                onClick = { onIntent(HomeIntent.BluetoothClicked) },
            )
            if (state.systemStatus.hasTvInputs) {
                TopIconStatusButton(
                    icon = AppIcons.TvInput,
                    contentDescription = stringResource(R.string.home_status_tv_input),
                    active = false,
                    warning = false,
                    shape = chipShape,
                    onClick = { onIntent(HomeIntent.TvInputClicked) },
                )
            }
            TopIconStatusButton(
                icon = AppIcons.Sliders,
                contentDescription = stringResource(R.string.home_status_system_settings),
                active = false,
                warning = false,
                shape = chipShape,
                onClick = { onIntent(HomeIntent.SystemSettingsClicked) },
            )
        }

        // Top-Right: Category filters
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Category.entries.forEach { category ->
                CategoryTab(
                    label = stringResource(category.labelResource()),
                    selected = state.category == category,
                    onClick = { onIntent(HomeIntent.CategorySelected(category)) },
                )
            }
        }
    }
}

@Composable
private fun TopIconStatusButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    warning: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        modifier = Modifier.size(32.dp),
        shape = shape,
        cornerDp = LocalThemeVisualSpec.current.chipCornerDp.dp,
    ) { focused ->
        val tint = when {
            focused -> MaterialTheme.colorScheme.inverseOnSurface
            warning -> MaterialTheme.colorScheme.error
            active -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
    }
}

@Composable
private fun TopActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        modifier = Modifier.height(34.dp),
        shape = shape,
        cornerDp = LocalThemeVisualSpec.current.chipCornerDp.dp,
    ) { focused ->
        val tint = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
            )
        }
    }
}

@Composable
private fun AccountButton(
    email: String?,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        modifier = Modifier
            .height(34.dp)
            .widthIn(max = 200.dp),
        shape = shape,
        cornerDp = LocalThemeVisualSpec.current.chipCornerDp.dp,
    ) { focused ->
        val textColor = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (email != null) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = email.first().uppercase(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            } else {
                Icon(
                    imageVector = AppIcons.Account,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = email ?: stringResource(R.string.home_account_sign_in),
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CategoryTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val spec = LocalThemeVisualSpec.current
    FocusableTile(
        onClick = onClick,
        selected = selected,
        modifier = Modifier.height(32.dp),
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
            modifier = Modifier.padding(horizontal = 11.dp),
        )
    }
}

@Composable
private fun MoveBanner(state: HomeState) {
    val moving = state.apps.firstOrNull { it.key == state.move?.movingKey }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.home_move_title, moving?.name.orEmpty()),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.home_move_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CenterAppsCarousel(
    state: HomeState,
    carouselFocus: FocusRequester,
    onIntent: (HomeIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
) {
    val apps = state.shownApps
    if (apps.isEmpty()) {
        if (!state.loading) {
            Text(
                text = stringResource(R.string.home_no_apps),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val (itemWidth, itemHeight) = carouselTileDimensions(
        tileSizeDp = state.appearance.tileSizeDp,
        tileStyle = state.appearance.tileStyle,
        showAppNames = state.appearance.showAppNames,
    )

    val moving = state.move != null
    val iconCache = remember { mutableStateMapOf<String, ImageBitmap?>() }
    val bannerCache = remember { mutableStateMapOf<String, ImageBitmap?>() }

    LaunchedEffect(state.shownApps, state.appearance.tileStyle) {
        val tileStyle = state.appearance.tileStyle
        state.shownApps.forEach { app ->
            if (tileStyle != TileStyle.MONOGRAM && !iconCache.containsKey(app.key)) {
                iconCache[app.key] = loadAppIcon(app.app.packageName, app.app.activityName)?.asImageBitmap()
            }
            if ((tileStyle == TileStyle.AUTO || tileStyle == TileStyle.ICON_CARD) && !bannerCache.containsKey(app.key)) {
                bannerCache[app.key] = loadAppBanner(app.app.packageName, app.app.activityName)?.asImageBitmap()
            }
        }
    }

    TvCenterCarousel(
        items = apps,
        selectedIndex = state.focusedIndex,
        onSelectedIndexChange = { nextIndex ->
            apps.getOrNull(nextIndex)?.let { app ->
                onIntent(HomeIntent.AppFocused(app.key))
            }
        },
        itemWidth = itemWidth,
        itemHeight = itemHeight,
        itemKey = { it.key },
        focusRequester = carouselFocus,
        selectedOverrideIndex = state.move?.index,
        interceptLeftRight = moving,
        onInterceptLeft = { onIntent(HomeIntent.MoveLeft) },
        onInterceptRight = { onIntent(HomeIntent.MoveRight) },
        onCenterClick = { app ->
            if (moving) {
                onIntent(HomeIntent.MoveConfirm)
            } else {
                onIntent(HomeIntent.AppClicked(app.key))
            }
        },
        onCenterLongClick = if (moving) {
            null
        } else {
            { app -> onIntent(HomeIntent.AppLongClicked(app.key)) }
        },
    ) { app, isCenter, isFocused ->
        CarouselAppCard(
            app = app,
            isCenter = isCenter,
            isFocused = isFocused,
            showName = state.appearance.showAppNames,
            tileStyle = state.appearance.tileStyle,
            iconCache = iconCache,
            bannerCache = bannerCache,
            loadAppIcon = loadAppIcon,
            loadAppBanner = loadAppBanner,
        )
    }
}

@Composable
private fun CarouselAppCard(
    app: HomeApp,
    isCenter: Boolean,
    isFocused: Boolean,
    showName: Boolean,
    tileStyle: TileStyle,
    iconCache: SnapshotStateMap<String, ImageBitmap?>,
    bannerCache: SnapshotStateMap<String, ImageBitmap?>,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
) {
    val spec = LocalThemeVisualSpec.current
    val cachedIcon = iconCache[app.key]
    val cachedBanner = bannerCache[app.key]

    LaunchedEffect(app.key, tileStyle) {
        if (tileStyle != TileStyle.MONOGRAM && !iconCache.containsKey(app.key)) {
            iconCache[app.key] = loadAppIcon(app.app.packageName, app.app.activityName)?.asImageBitmap()
        }
        if ((tileStyle == TileStyle.AUTO || tileStyle == TileStyle.ICON_CARD) && !bannerCache.containsKey(app.key)) {
            bannerCache[app.key] = loadAppBanner(app.app.packageName, app.app.activityName)?.asImageBitmap()
        }
    }

    val textColor by animateColorAsState(
        targetValue = if (isFocused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "cardText",
    )

    if (tileStyle == TileStyle.COMPACT) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CachedAppBadge(
                label = app.name,
                iconBitmap = cachedIcon,
                focused = isFocused,
                size = 58.dp,
            )
            if (showName || isCenter) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, lineHeight = 26.sp),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (cachedBanner != null && tileStyle != TileStyle.MONOGRAM) {
                Image(
                    bitmap = cachedBanner,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(minOf(spec.cornerDp, 14).dp)),
                    contentScale = ContentScale.Crop,
                )
            } else {
                CachedAppBadge(
                    label = app.name,
                    iconBitmap = cachedIcon,
                    focused = isFocused,
                    size = 86.dp,
                    forceMonogram = tileStyle == TileStyle.MONOGRAM,
                )
            }

            if (showName || isCenter) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, lineHeight = 26.sp),
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CachedAppBadge(
    label: String,
    iconBitmap: ImageBitmap?,
    focused: Boolean,
    size: Dp,
    forceMonogram: Boolean = false,
) {
    val spec = LocalThemeVisualSpec.current
    val badgeShape = if (spec.cornerDp <= 10) {
        RoundedCornerShape(spec.cornerDp.dp)
    } else {
        CircleShape
    }

    if (!forceMonogram && iconBitmap != null) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(minOf(spec.cornerDp, 14).dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = iconBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(badgeShape)
                .background(
                    if (focused) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleLarge,
                color = if (focused) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
            )
        }
    }
}

@Composable
private fun BottomBar(state: HomeState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Bottom-Left: Focused app name, description, and version
        FocusedAppDetails(
            app = state.focusedApp,
            moving = state.move != null,
            nowMillis = state.clock?.epochMillis ?: 0L,
            modifier = Modifier.weight(1f).padding(end = 32.dp),
        )

        // Bottom-Right: Clock and date
        BottomClock(
            state = state,
        )
    }
}

@Composable
private fun FocusedAppDetails(
    app: HomeApp?,
    moving: Boolean,
    nowMillis: Long,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    val badgeShape = RoundedCornerShape(minOf(spec.chipCornerDp, 8).dp)

    if (app == null) {
        Spacer(modifier)
        return
    }

    val categoryLabel = stringResource(app.categoryBadgeResource())
    val versionText = if (app.versionName.isNotBlank()) {
        stringResource(R.string.home_version, app.versionName)
    } else {
        stringResource(R.string.home_version_unknown)
    }
    val descriptionText = app.description?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_desc_fallback, categoryLabel, app.app.packageName)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = app.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 420.dp),
            )
            if (app.pinned) {
                MetaBadge(
                    text = stringResource(R.string.home_badge_pinned),
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    content = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = badgeShape,
                )
            }
            if (nowMillis > 0L && app.isNew(nowMillis)) {
                MetaBadge(
                    text = stringResource(R.string.home_badge_new),
                    container = MaterialTheme.colorScheme.tertiaryContainer,
                    content = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = badgeShape,
                )
            }
            MetaBadge(
                text = versionText,
                container = MaterialTheme.colorScheme.primaryContainer,
                content = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = badgeShape,
            )
            MetaBadge(
                text = categoryLabel,
                container = MaterialTheme.colorScheme.surfaceVariant,
                content = MaterialTheme.colorScheme.onSurfaceVariant,
                shape = badgeShape,
            )
        }

        Text(
            text = descriptionText,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = stringResource(if (moving) R.string.home_move_hint else R.string.home_hint_bar),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun MetaBadge(
    text: String,
    container: Color,
    content: Color,
    shape: RoundedCornerShape,
) {
    val spec = LocalThemeVisualSpec.current
    val roles = LocalColorRoles.current
    Box(
        modifier = Modifier
            .clip(shape)
            .background(container)
            .then(
                if (spec.unfocusedBorderWidthDp > 0) {
                    Modifier.border(
                        width = 1.dp,
                        color = roles?.cardBorder?.let(::Color) ?: MaterialTheme.colorScheme.outlineVariant,
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = content,
            maxLines = 1,
        )
    }
}

@Composable
private fun BottomClock(state: HomeState) {
    val clock = state.clock ?: return
    if (state.appearance.clockStyle == ClockStyle.HIDDEN) return

    val spec = LocalThemeVisualSpec.current
    val text = remember(clock) { clock.text() }
    val baseStyle = if (state.appearance.clockStyle == ClockStyle.EDITORIAL) {
        MaterialTheme.typography.displayLarge
    } else {
        MaterialTheme.typography.displayMedium
    }
    val clockStyle = if (spec.prefersMonospaceClock) {
        baseStyle.copy(fontFamily = FontFamily.Monospace)
    } else {
        baseStyle
    }

    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = text.time,
            style = clockStyle,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = text.date,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TileMenuDialog(
    menu: TileMenuState,
    app: HomeApp?,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    onAction: (TileAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val roles = LocalColorRoles.current
    val icon by produceState<Bitmap?>(initialValue = null, menu.appKey) {
        value = app?.let { loadAppIcon(it.app.packageName, it.app.activityName) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val first = remember { FocusRequester() }
        LaunchedEffect(menu) { runCatching { first.requestFocus() } }

        StyledPanel(modifier = Modifier.width(300.dp)) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 4.dp),
                ) {
                    AppIconBadge(
                        label = menu.appName,
                        iconBitmap = icon,
                        focused = true,
                        size = 30.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = menu.appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (app != null) {
                            Text(
                                text = app.app.packageName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                TileAction.entries.forEachIndexed { index, action ->
                    val labelRes = if (action == TileAction.PIN && app?.pinned == true) {
                        R.string.tile_menu_unpin
                    } else {
                        action.label()
                    }
                    FocusableTile(
                        onClick = { onAction(action) },
                        modifier = if (index == 0) {
                            Modifier.fillMaxWidth().height(34.dp).focusRequester(first)
                        } else {
                            Modifier.fillMaxWidth().height(34.dp)
                        },
                        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
                    ) { focused ->
                        val tint = when {
                            focused -> MaterialTheme.colorScheme.inverseOnSurface
                            action == TileAction.UNINSTALL -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = action.icon(),
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.bodyLarge,
                                color = tint,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenameDialog(
    rename: RenameState,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val roles = LocalColorRoles.current

    Dialog(onDismissRequest = onDismiss) {
        var name by remember(rename) { mutableStateOf(rename.name) }
        val field = remember { FocusRequester() }
        LaunchedEffect(rename) { runCatching { field.requestFocus() } }

        StyledPanel(modifier = Modifier.width(380.dp)) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.rename_title, rename.name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().focusRequester(field),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                ) {
                    FocusableTile(
                        onClick = onDismiss,
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(spec.chipCornerDp.dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.action_cancel),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        )
                    }
                    FocusableTile(
                        onClick = { onSubmit(name) },
                        selected = true,
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(spec.chipCornerDp.dp),
                    ) { focused ->
                        Text(
                            text = stringResource(R.string.action_save),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun carouselTileDimensions(
    tileSizeDp: Int,
    tileStyle: TileStyle,
    showAppNames: Boolean,
): Pair<Dp, Dp> {
    val width = when (tileSizeDp) {
        Appearance.SmallTile -> 280.dp
        Appearance.LargeTile -> 384.dp
        else -> 336.dp
    }
    val height = when (tileStyle) {
        TileStyle.COMPACT -> if (showAppNames) 152.dp else 132.dp
        else -> when (tileSizeDp) {
            Appearance.SmallTile -> if (showAppNames) 196.dp else 172.dp
            Appearance.LargeTile -> if (showAppNames) 264.dp else 234.dp
            else -> if (showAppNames) 232.dp else 206.dp
        }
    }
    return width to height
}

private fun Category.labelResource(): Int = when (this) {
    Category.ALL -> R.string.home_all
    Category.TV -> R.string.home_tv
    Category.GAMES -> R.string.home_games
    Category.MEDIA -> R.string.home_media
    Category.OTHER -> R.string.home_other
}

private fun HomeApp.categoryBadgeResource(): Int = when (categoryOverride) {
    Category.TV -> R.string.home_badge_tv
    Category.GAMES -> R.string.home_badge_game
    Category.MEDIA -> R.string.home_badge_media
    Category.OTHER -> R.string.home_badge_app
    null, Category.ALL -> when {
        appCategory == AppCategory.GAME -> R.string.home_badge_game
        appCategory == AppCategory.MEDIA -> R.string.home_badge_media
        tvApp -> R.string.home_badge_tv
        else -> R.string.home_badge_app
    }
}

private fun TileAction.label(): Int = when (this) {
    TileAction.OPEN -> R.string.tile_menu_open
    TileAction.PIN -> R.string.tile_menu_pin
    TileAction.MOVE -> R.string.tile_menu_move
    TileAction.CATEGORY -> R.string.tile_menu_category
    TileAction.RENAME -> R.string.tile_menu_rename
    TileAction.HIDE -> R.string.tile_menu_hide
    TileAction.APP_INFO -> R.string.tile_menu_app_info
    TileAction.UNINSTALL -> R.string.tile_menu_uninstall
}

private fun TileAction.icon() = when (this) {
    TileAction.OPEN -> AppIcons.Open
    TileAction.PIN -> AppIcons.Pin
    TileAction.MOVE -> AppIcons.Move
    TileAction.CATEGORY -> AppIcons.Tag
    TileAction.RENAME -> AppIcons.Edit
    TileAction.HIDE -> AppIcons.EyeOff
    TileAction.APP_INFO -> AppIcons.Info
    TileAction.UNINSTALL -> AppIcons.Trash
}

@Composable
private fun CategoryPickerDialog(
    picker: CategoryPickerState,
    onSelect: (Category?) -> Unit,
    onDismiss: () -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val options: List<Pair<Category?, Int>> = listOf(
        null to R.string.category_auto,
        Category.TV to R.string.home_tv,
        Category.GAMES to R.string.home_games,
        Category.MEDIA to R.string.home_media,
        Category.OTHER to R.string.home_other,
    )

    Dialog(onDismissRequest = onDismiss) {
        val first = remember { FocusRequester() }
        LaunchedEffect(picker) { runCatching { first.requestFocus() } }

        StyledPanel(modifier = Modifier.width(300.dp)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.category_picker_title, picker.appName),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                options.forEachIndexed { index, (cat, labelRes) ->
                    val selected = picker.current == cat
                    FocusableTile(
                        onClick = { onSelect(cat) },
                        selected = selected,
                        modifier = if (index == 0) {
                            Modifier.fillMaxWidth().height(36.dp).focusRequester(first)
                        } else {
                            Modifier.fillMaxWidth().height(36.dp)
                        },
                        shape = RoundedCornerShape(minOf(spec.cornerDp, 10).dp),
                    ) { focused ->
                        val tint = when {
                            focused -> MaterialTheme.colorScheme.inverseOnSurface
                            selected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.bodyLarge,
                                color = tint,
                            )
                            if (selected) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AmbientClockOverlay(
    visible: Boolean,
    state: HomeState,
    onWake: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        val overlayFocus = remember { FocusRequester() }
        LaunchedEffect(visible) {
            if (visible) runCatching { overlayFocus.requestFocus() }
        }
        val spec = LocalThemeVisualSpec.current
        val clock = state.clock
        val reading = remember(clock) { clock?.text() }
        val font = if (spec.prefersMonospaceClock) FontFamily.Monospace else FontFamily.Default

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f)),
            contentAlignment = Alignment.Center,
        ) {
            FocusableTile(
                onClick = onWake,
                zooms = false,
                modifier = Modifier.padding(24.dp).focusRequester(overlayFocus),
                shape = RoundedCornerShape(spec.cornerDp.dp),
            ) { _ ->
                Column(
                    modifier = Modifier.padding(horizontal = 36.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (reading != null) {
                        Text(
                            text = reading.time,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 64.sp,
                                lineHeight = 70.sp,
                                fontFamily = font,
                            ),
                            color = Color.White,
                        )
                        Text(
                            text = reading.date,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.home_ambient_wake),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.52f),
                    )
                }
            }
        }
    }
}
