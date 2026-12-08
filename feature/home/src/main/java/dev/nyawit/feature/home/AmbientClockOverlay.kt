package dev.nyawit.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nyawit.core.ui.designsystem.AppIcons
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.LocalColorRoles
import dev.nyawit.core.ui.designsystem.LocalThemeVisualSpec
import dev.nyawit.core.utils.text
import dev.nyawit.domain.appearance.ClockStyle
import dev.nyawit.domain.apps.AppCategory
import dev.nyawit.domain.apps.Category
import dev.nyawit.domain.apps.HomeApp
import dev.nyawit.domain.media.NowPlayingInfo
import dev.nyawit.domain.weather.WeatherCondition
import dev.nyawit.domain.weather.WeatherInfo
import kotlin.math.roundToInt

@Composable
internal fun MoveBanner(state: HomeState) {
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
internal fun BottomBar(state: HomeState, onIntent: (HomeIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Bottom-Left: Focused app name, description, and version
        FocusedAppDetails(
            app = state.focusedApp,
            moving = state.move != null,
            locked = state.focusedApp?.key in state.security.lockedAppKeys,
            nowMillis = state.clock?.epochMillis ?: 0L,
            modifier = Modifier.weight(1f).padding(end = 24.dp),
        )

        // Bottom-Center/Right: Now Playing, Weather, and Clock
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            state.nowPlaying?.let { nowPlaying ->
                NowPlayingPill(
                    nowPlaying = nowPlaying,
                    onIntent = onIntent,
                )
            }

            if (state.weatherConfig.enabled) {
                state.weather?.let { weather ->
                    WeatherPill(weather = weather)
                }
            }

            BottomClock(
                state = state,
            )
        }
    }
}

@Composable
private fun NowPlayingPill(
    nowPlaying: NowPlayingInfo,
    onIntent: (HomeIntent) -> Unit,
) {
    val spec = LocalThemeVisualSpec.current
    val roles = LocalColorRoles.current
    val pillShape = RoundedCornerShape(spec.chipCornerDp.dp)

    Row(
        modifier = Modifier
            .clip(pillShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .then(
                if (spec.unfocusedBorderWidthDp > 0) {
                    Modifier.border(
                        width = 1.dp,
                        color = roles?.cardBorder?.let(::Color) ?: MaterialTheme.colorScheme.outlineVariant,
                        shape = pillShape,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = AppIcons.Music,
            contentDescription = stringResource(R.string.home_media_icon_desc),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )

        Column(
            modifier = Modifier.widthIn(min = 72.dp, max = 170.dp),
        ) {
            Text(
                text = nowPlaying.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (nowPlaying.artist.isNotBlank()) {
                Text(
                    text = nowPlaying.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MediaControlButton(
                icon = MediaPrevIcon,
                contentDescription = stringResource(R.string.home_media_previous),
                shape = pillShape,
                onClick = { onIntent(HomeIntent.MediaPreviousClicked) },
            )
            MediaControlButton(
                icon = if (nowPlaying.isPlaying) MediaPauseIcon else MediaPlayIcon,
                contentDescription = stringResource(
                    if (nowPlaying.isPlaying) R.string.home_media_pause else R.string.home_media_play,
                ),
                shape = pillShape,
                onClick = { onIntent(HomeIntent.MediaPlayPauseClicked) },
            )
            MediaControlButton(
                icon = MediaNextIcon,
                contentDescription = stringResource(R.string.home_media_next),
                shape = pillShape,
                onClick = { onIntent(HomeIntent.MediaNextClicked) },
            )
        }
    }
}

@Composable
private fun MediaControlButton(
    icon: ImageVector,
    contentDescription: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    FocusableTile(
        onClick = onClick,
        modifier = Modifier.size(28.dp),
        shape = shape,
        cornerDp = LocalThemeVisualSpec.current.chipCornerDp.dp,
    ) { focused ->
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (focused) MaterialTheme.colorScheme.inverseOnSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun WeatherPill(weather: WeatherInfo) {
    val spec = LocalThemeVisualSpec.current
    val roles = LocalColorRoles.current
    val pillShape = RoundedCornerShape(spec.chipCornerDp.dp)

    Row(
        modifier = Modifier
            .clip(pillShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .then(
                if (spec.unfocusedBorderWidthDp > 0) {
                    Modifier.border(
                        width = 1.dp,
                        color = roles?.cardBorder?.let(::Color) ?: MaterialTheme.colorScheme.outlineVariant,
                        shape = pillShape,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = weather.condition.icon(),
            contentDescription = stringResource(R.string.home_weather_desc),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(R.string.home_weather_temp, weather.temperatureC.roundToInt()),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        if (weather.locationName.isNotBlank()) {
            Text(
                text = weather.locationName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 120.dp),
            )
        }
    }
}

@Composable
private fun FocusedAppDetails(
    app: HomeApp?,
    moving: Boolean,
    locked: Boolean,
    nowMillis: Long,
    modifier: Modifier = Modifier,
) {
    val spec = LocalThemeVisualSpec.current
    val badgeShape = RoundedCornerShape(minOf(spec.chipCornerDp, 8).dp)

    if (app == null) {
        Spacer(modifier)
        return
    }

    val isShortcut = app.app.shortcut != null
    val categoryLabel = stringResource(app.categoryBadgeResource())
    val versionText = when {
        isShortcut -> stringResource(R.string.home_badge_shortcut)
        app.versionName.isNotBlank() -> stringResource(R.string.home_version, app.versionName)
        else -> stringResource(R.string.home_version_unknown)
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
            if (locked) {
                MetaBadge(
                    text = stringResource(R.string.home_badge_locked),
                    container = MaterialTheme.colorScheme.errorContainer,
                    content = MaterialTheme.colorScheme.onErrorContainer,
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
internal fun AmbientClockOverlay(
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

        val slideshowActive = state.wallpaperConfig.slideshowUris.isNotEmpty() &&
            state.wallpaperConfig.slideshowIntervalMinutes > 0
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (slideshowActive) 0.58f else 0.88f)),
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
                    if (state.weatherConfig.enabled) {
                        state.weather?.let { weather ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(spec.chipCornerDp.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = weather.condition.icon(),
                                    contentDescription = stringResource(R.string.home_weather_desc),
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.home_weather_temp, weather.temperatureC.roundToInt()),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                if (weather.locationName.isNotBlank()) {
                                    Text(
                                        text = weather.locationName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 180.dp),
                                    )
                                }
                            }
                        }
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

private fun WeatherCondition.icon(): ImageVector = when (this) {
    WeatherCondition.CLEAR -> AppIcons.Sun
    WeatherCondition.CLOUDY,
    WeatherCondition.FOG,
    WeatherCondition.RAIN,
    WeatherCondition.STORM,
    WeatherCondition.SNOW -> AppIcons.Cloud
}

private val MediaPlayIcon: ImageVector by lazy {
    mediaStrokeIcon("MediaPlay") {
        moveTo(7f, 5f)
        lineTo(19f, 12f)
        lineTo(7f, 19f)
        close()
    }
}

private val MediaPauseIcon: ImageVector by lazy {
    mediaStrokeIcon("MediaPause") {
        moveTo(8f, 5f); verticalLineTo(19f)
        moveTo(16f, 5f); verticalLineTo(19f)
    }
}

private val MediaPrevIcon: ImageVector by lazy {
    mediaStrokeIcon("MediaPrev") {
        moveTo(6f, 6f); verticalLineTo(18f)
        moveTo(18f, 6f); lineTo(10f, 12f); lineTo(18f, 18f); close()
    }
}

private val MediaNextIcon: ImageVector by lazy {
    mediaStrokeIcon("MediaNext") {
        moveTo(6f, 6f); lineTo(14f, 12f); lineTo(6f, 18f); close()
        moveTo(18f, 6f); verticalLineTo(18f)
    }
}

private inline fun mediaStrokeIcon(
    name: String,
    block: PathBuilder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    )
}.build()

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
