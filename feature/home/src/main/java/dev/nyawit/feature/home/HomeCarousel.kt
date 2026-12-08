package dev.nyawit.feature.home

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.ui.designsystem.TvCenterCarousel
import dev.nyawit.domain.appearance.Appearance
import dev.nyawit.domain.appearance.TileStyle
import dev.nyawit.domain.apps.AppCustomization
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.shortcuts.ShortcutKind

@Immutable
internal data class AppArtworkCaches(
    val icons: SnapshotStateMap<String, ImageBitmap?>,
    val banners: SnapshotStateMap<String, ImageBitmap?>,
    val signatures: SnapshotStateMap<String, String>,
)

@Immutable
internal data class AppCardMetrics(
    val compactBadgeSize: Dp,
    val regularBadgeSize: Dp,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val spacing: Dp,
    val textStyle: TextStyle,
)

/** Preloads and caches app icons and TV banners for the currently displayed apps. */
@Composable
internal fun rememberAppArtworkCaches(
    apps: List<HomeApp>,
    customizations: Map<String, AppCustomization>,
    iconPackPackage: String?,
    tileStyle: TileStyle,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)? = null,
): AppArtworkCaches {
    val iconCache = remember { mutableStateMapOf<String, ImageBitmap?>() }
    val bannerCache = remember { mutableStateMapOf<String, ImageBitmap?>() }
    val signatures = remember { mutableStateMapOf<String, String>() }
    val caches = remember(iconCache, bannerCache, signatures) {
        AppArtworkCaches(iconCache, bannerCache, signatures)
    }

    LaunchedEffect(apps, customizations, iconPackPackage, tileStyle, loadAppArtwork) {
        apps.forEach { app ->
            val custom = customizations[app.key]
            caches.ensureLoaded(
                app = app,
                customIconPath = custom?.customIconPath,
                customBannerPath = custom?.customBannerPath,
                iconPackPackage = iconPackPackage,
                tileStyle = tileStyle,
                loadAppIcon = loadAppIcon,
                loadAppBanner = loadAppBanner,
                loadAppArtwork = loadAppArtwork,
            )
        }
    }

    return caches
}

internal suspend fun AppArtworkCaches.ensureLoaded(
    app: HomeApp,
    customIconPath: String?,
    customBannerPath: String?,
    iconPackPackage: String?,
    tileStyle: TileStyle,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)?,
) {
    val sig = "${customIconPath.orEmpty()}|${customBannerPath.orEmpty()}|${iconPackPackage.orEmpty()}"
    val needsReload = signatures[app.key] != sig
    if (!needsReload &&
        (tileStyle == TileStyle.MONOGRAM || icons.containsKey(app.key)) &&
        ((tileStyle != TileStyle.AUTO && tileStyle != TileStyle.ICON_CARD) || banners.containsKey(app.key))
    ) {
        return
    }
    if (loadAppArtwork != null) {
        if (tileStyle != TileStyle.MONOGRAM) {
            val (icon, banner) = loadAppArtwork(
                app.app.packageName,
                app.app.activityName,
                customIconPath,
                customBannerPath,
                iconPackPackage,
            )
            icons[app.key] = icon?.asImageBitmap()
            if (tileStyle == TileStyle.AUTO || tileStyle == TileStyle.ICON_CARD) {
                banners[app.key] = banner?.asImageBitmap()
            }
        }
    } else {
        if (tileStyle != TileStyle.MONOGRAM && (needsReload || !icons.containsKey(app.key))) {
            icons[app.key] = loadAppIcon(app.app.packageName, app.app.activityName)?.asImageBitmap()
        }
        if ((tileStyle == TileStyle.AUTO || tileStyle == TileStyle.ICON_CARD) && (needsReload || !banners.containsKey(app.key))) {
            banners[app.key] = loadAppBanner(app.app.packageName, app.app.activityName)?.asImageBitmap()
        }
    }
    signatures[app.key] = sig
}

/** Single-row 3D cylindrical horizontal carousel for [HomeLayout.CAROUSEL] (and move mode). */
@Composable
internal fun CenterAppsCarousel(
    state: HomeState,
    carouselFocus: FocusRequester,
    onIntent: (HomeIntent) -> Unit,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)? = null,
) {
    val apps = state.shownApps
    if (apps.isEmpty()) {
        EmptyAppsMessage(loading = state.loading)
        return
    }

    val (itemWidth, itemHeight) = carouselTileDimensions(
        tileSizeDp = state.appearance.tileSizeDp,
        tileStyle = state.appearance.tileStyle,
        showAppNames = state.appearance.showAppNames,
    )

    val moving = state.move != null
    val caches = rememberAppArtworkCaches(
        apps = apps,
        customizations = state.customizations,
        iconPackPackage = state.appearance.iconPackPackage,
        tileStyle = state.appearance.tileStyle,
        loadAppIcon = loadAppIcon,
        loadAppBanner = loadAppBanner,
        loadAppArtwork = loadAppArtwork,
    )

    val carouselMetrics = AppCardMetrics(
        compactBadgeSize = 58.dp,
        regularBadgeSize = 86.dp,
        horizontalPadding = 16.dp,
        verticalPadding = 14.dp,
        spacing = 12.dp,
        textStyle = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, lineHeight = 26.sp),
    )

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
        val custom = state.customizations[app.key]
        AppCardContent(
            app = app,
            isFocused = isFocused,
            isLocked = app.key in state.security.lockedAppKeys,
            showLabel = state.appearance.showAppNames || isCenter,
            tileStyle = state.appearance.tileStyle,
            metrics = carouselMetrics,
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

@Composable
internal fun EmptyAppsMessage(loading: Boolean, modifier: Modifier = Modifier) {
    if (!loading) {
        Text(
            text = stringResource(R.string.home_no_apps),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
    }
}

@Composable
internal fun AppCardContent(
    app: HomeApp,
    isFocused: Boolean,
    isLocked: Boolean,
    showLabel: Boolean,
    tileStyle: TileStyle,
    metrics: AppCardMetrics,
    caches: AppArtworkCaches,
    customIconPath: String?,
    customBannerPath: String?,
    iconPackPackage: String?,
    loadAppIcon: suspend (String, String) -> Bitmap?,
    loadAppBanner: suspend (String, String) -> Bitmap?,
    loadAppArtwork: (suspend (String, String, String?, String?, String?) -> Pair<Bitmap?, Bitmap?>)? = null,
) {
    val spec = LocalThemeVisualSpec.current
    val cachedIcon = caches.icons[app.key]
    val cachedBanner = caches.banners[app.key]
    val shortcut = app.app.shortcut

    LaunchedEffect(app.key, customIconPath, customBannerPath, iconPackPackage, tileStyle, loadAppArtwork) {
        caches.ensureLoaded(
            app = app,
            customIconPath = customIconPath,
            customBannerPath = customBannerPath,
            iconPackPackage = iconPackPackage,
            tileStyle = tileStyle,
            loadAppIcon = loadAppIcon,
            loadAppBanner = loadAppBanner,
            loadAppArtwork = loadAppArtwork,
        )
    }

    val textColor by animateColorAsState(
        targetValue = if (isFocused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurface,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "cardText",
    )

    val shortcutVector: ImageVector? = shortcut?.let {
        if (it.kind == ShortcutKind.TV_INPUT) AppIcons.TvInput else AppIcons.Link
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (tileStyle == TileStyle.COMPACT) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = metrics.horizontalPadding, vertical = metrics.verticalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(metrics.spacing),
            ) {
                CachedAppBadge(
                    label = app.name,
                    iconBitmap = cachedIcon,
                    shortcutIcon = shortcutVector,
                    focused = isFocused,
                    size = metrics.compactBadgeSize,
                )
                if (showLabel) {
                    Text(
                        text = app.name,
                        style = metrics.textStyle,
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
                    .padding(horizontal = metrics.horizontalPadding, vertical = metrics.verticalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val preferIconOverBanner = tileStyle == TileStyle.ICON_CARD ||
                    (!customIconPath.isNullOrBlank() && customBannerPath.isNullOrBlank())
                if (cachedBanner != null && tileStyle != TileStyle.MONOGRAM && !preferIconOverBanner) {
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
                        shortcutIcon = shortcutVector,
                        focused = isFocused,
                        size = metrics.regularBadgeSize,
                        forceMonogram = tileStyle == TileStyle.MONOGRAM,
                    )
                }

                if (showLabel) {
                    Spacer(Modifier.height(metrics.spacing))
                    Text(
                        text = app.name,
                        style = metrics.textStyle,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (shortcutVector != null) {
            CornerStatusBadge(
                icon = shortcutVector,
                contentDescription = stringResource(R.string.home_badge_shortcut),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
            )
        }

        if (isLocked) {
            CornerStatusBadge(
                icon = AppIcons.Lock,
                contentDescription = stringResource(R.string.home_badge_locked),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun CornerStatusBadge(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(13.dp),
        )
    }
}

@Composable
private fun CachedAppBadge(
    label: String,
    iconBitmap: ImageBitmap?,
    shortcutIcon: ImageVector?,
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
    } else if (!forceMonogram && shortcutIcon != null) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(badgeShape)
                .background(
                    if (focused) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = shortcutIcon,
                contentDescription = null,
                tint = if (focused) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                },
                modifier = Modifier.size(size * 0.48f),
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
