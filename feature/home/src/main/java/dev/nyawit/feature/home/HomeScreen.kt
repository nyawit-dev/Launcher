package dev.nyawit.feature.home

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeBackdrop
import dev.nyawit.domain.appearance.HomeLayout
import kotlinx.coroutines.delay

/**
 * The home screen:
 * - Top-Left: Search, Settings, and signed-in Google Account.
 * - Top-Center: Quick system status & storage/RAM indicator.
 * - Top-Right: Category filter chips.
 * - Center: Apps arranged according to [HomeLayout] (Carousel, Grid, or Grouped Rows).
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
    loadAppArtwork: (suspend (packageName: String, activityName: String, customIconPath: String?, customBannerPath: String?, iconPackPackage: String?) -> Pair<Bitmap?, Bitmap?>)? = null,
    verifyPin: (String) -> Boolean = { false },
) {
    val moving = state.move != null
    val contentFocus = remember { FocusRequester() }
    var initialFocusSet by remember { mutableStateOf(false) }
    var lastLayout by remember { mutableStateOf(state.appearance.homeLayout) }
    val overlayOrMoveOpen = state.menu != null ||
        state.rename != null ||
        state.categoryPicker != null ||
        state.pinPrompt != null ||
        moving
    var wasOverlayOrMoveOpen by remember { mutableStateOf(overlayOrMoveOpen) }

    var ambientVisible by remember { mutableStateOf(false) }
    var wasAmbientVisible by remember { mutableStateOf(false) }
    var idleTick by remember { mutableStateOf(0) }
    var swallowWakeKeyUp by remember { mutableStateOf(false) }

    val slideshowUris = state.wallpaperConfig.slideshowUris
    val slideshowInterval = state.wallpaperConfig.slideshowIntervalMinutes
    var slideshowIndex by remember(slideshowUris, slideshowInterval) { mutableStateOf(0) }

    LaunchedEffect(slideshowUris, slideshowInterval) {
        if (slideshowUris.size > 1 && slideshowInterval > 0) {
            while (true) {
                delay(slideshowInterval * 60_000L)
                slideshowIndex = (slideshowIndex + 1) % slideshowUris.size
            }
        }
    }

    val effectiveWallpaperUri = if (slideshowUris.isNotEmpty() && slideshowInterval > 0) {
        slideshowUris[slideshowIndex.coerceIn(slideshowUris.indices)]
    } else {
        state.activeWallpaperUri ?: state.wallpaperUri
    }

    LaunchedEffect(state.shownApps.isNotEmpty()) {
        if (state.shownApps.isNotEmpty() && !initialFocusSet) {
            initialFocusSet = true
            runCatching { contentFocus.requestFocus() }
        }
    }

    LaunchedEffect(state.appearance.homeLayout) {
        if (lastLayout != state.appearance.homeLayout) {
            lastLayout = state.appearance.homeLayout
            if (!overlayOrMoveOpen && !ambientVisible && state.shownApps.isNotEmpty()) {
                runCatching { contentFocus.requestFocus() }
            }
        }
    }

    LaunchedEffect(moving, overlayOrMoveOpen) {
        if (moving) {
            runCatching { contentFocus.requestFocus() }
        } else if (wasOverlayOrMoveOpen && !overlayOrMoveOpen && state.shownApps.isNotEmpty()) {
            runCatching { contentFocus.requestFocus() }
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
            runCatching { contentFocus.requestFocus() }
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
        Wallpaper(
            wallpaperUri = effectiveWallpaperUri,
            blurDp = state.appearance.wallpaperBlurDp,
            loadWallpaper = loadWallpaper,
        )

        val dimAlpha = if (effectiveWallpaperUri != null) {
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when (state.appearance.homeLayout) {
                    HomeLayout.CAROUSEL -> {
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
                                carouselFocus = contentFocus,
                                onIntent = onIntent,
                                loadAppIcon = loadAppIcon,
                                loadAppBanner = loadAppBanner,
                                loadAppArtwork = loadAppArtwork,
                            )
                        }
                    }

                    HomeLayout.GRID -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (moving) {
                                Spacer(Modifier.height(8.dp))
                                MoveBanner(state)
                                Spacer(Modifier.height(10.dp))
                            }
                            HomeGrid(
                                state = state,
                                contentFocus = contentFocus,
                                onIntent = onIntent,
                                loadAppIcon = loadAppIcon,
                                loadAppBanner = loadAppBanner,
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                loadAppArtwork = loadAppArtwork,
                            )
                        }
                    }

                    HomeLayout.SPOTLIGHT_GRID -> {
                        if (moving) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                MoveBanner(state)
                                Spacer(Modifier.height(14.dp))
                                CenterAppsCarousel(
                                    state = state,
                                    carouselFocus = contentFocus,
                                    onIntent = onIntent,
                                    loadAppIcon = loadAppIcon,
                                    loadAppBanner = loadAppBanner,
                                    loadAppArtwork = loadAppArtwork,
                                )
                            }
                        } else {
                            HomeGroupedRows(
                                state = state,
                                contentFocus = contentFocus,
                                onIntent = onIntent,
                                loadAppIcon = loadAppIcon,
                                loadAppBanner = loadAppBanner,
                                modifier = Modifier.fillMaxSize(),
                                loadAppArtwork = loadAppArtwork,
                            )
                        }
                    }
                }
            }

            BottomBar(state = state, onIntent = onIntent)
        }

        BackHandler(enabled = moving) { onIntent(HomeIntent.MoveCancel) }

        state.menu?.let { menu ->
            val menuApp = state.apps.firstOrNull { it.key == menu.appKey }
            TileMenuDialog(
                menu = menu,
                app = menuApp,
                customization = state.customizations[menu.appKey],
                security = state.security,
                iconPackPackage = state.appearance.iconPackPackage,
                loadAppIcon = loadAppIcon,
                loadAppArtwork = loadAppArtwork,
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

        state.pinPrompt?.let { prompt ->
            PinPromptDialog(
                prompt = prompt,
                verifyPin = verifyPin,
                onVerified = { onIntent(HomeIntent.PinVerified) },
                onDismiss = { onIntent(HomeIntent.PinDismissed) },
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
private fun Wallpaper(
    wallpaperUri: String?,
    blurDp: Int,
    loadWallpaper: suspend (String, Int) -> Bitmap?,
) {
    Box(Modifier.fillMaxSize()) {
        ThemeBackdrop(blurDp = blurDp)
        val picture by produceState<ImageBitmap?>(
            initialValue = null,
            wallpaperUri,
            blurDp,
        ) {
            value = wallpaperUri?.let { uri ->
                loadWallpaper(uri, blurDp)?.asImageBitmap()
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
