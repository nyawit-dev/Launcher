package dev.nyawit.core.ui.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.colorRoles
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 3D cylindrical horizontal TV carousel:
 * - Holds a single [focusable] target on the carousel container so D-pad focus never jumps onto
 *   individual cards or leaves the carousel when pressing OK.
 * - Uses pointer-only tap/long-press on cards for touch/mouse interaction without injecting
 *   competing focus nodes into the D-pad focus tree.
 */
@Composable
fun <T> TvCenterCarousel(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    itemWidth: Dp,
    itemHeight: Dp,
    modifier: Modifier = Modifier,
    itemKey: (T) -> Any = { it as Any },
    focusRequester: FocusRequester = remember { FocusRequester() },
    selectedOverrideIndex: Int? = null,
    interceptLeftRight: Boolean = false,
    onInterceptLeft: () -> Unit = {},
    onInterceptRight: () -> Unit = {},
    onFocusedChanged: (Boolean) -> Unit = {},
    onCenterClick: (T) -> Unit = {},
    onCenterLongClick: ((T) -> Unit)? = null,
    itemContent: @Composable BoxScope.(item: T, isCenter: Boolean, isFocused: Boolean) -> Unit,
) {
    if (items.isEmpty()) return

    val count = items.size
    val circular = count >= 5 && !interceptLeftRight
    val safeIndex = selectedIndex.coerceIn(0, count - 1)
    val spec = LocalThemeVisualSpec.current
    val roles = LocalColorRoles.current ?: remember { colorRoles(ThemeAppearance.Default) }
    val styleComponent = LocalThemeStyleComponent.current
    val scope = rememberCoroutineScope()

    val ringPosition = remember { Animatable(safeIndex.toFloat()) }
    var logicalTarget by remember { mutableFloatStateOf(safeIndex.toFloat()) }
    var previousCount by remember { mutableIntStateOf(count) }
    var wasIntercepting by remember { mutableStateOf(interceptLeftRight) }

    LaunchedEffect(safeIndex, count, circular, interceptLeftRight) {
        if (count != previousCount || interceptLeftRight || wasIntercepting != interceptLeftRight) {
            previousCount = count
            wasIntercepting = interceptLeftRight
            logicalTarget = safeIndex.toFloat()
            ringPosition.snapTo(logicalTarget)
        } else {
            val currentModulo = ((logicalTarget % count) + count) % count
            val step = if (circular) {
                shortestCircularDelta(currentModulo, safeIndex.toFloat(), count)
            } else {
                safeIndex.toFloat() - currentModulo
            }
            if (step != 0f) {
                logicalTarget += step
                ringPosition.animateTo(
                    targetValue = logicalTarget,
                    animationSpec = spring(
                        dampingRatio = 0.90f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    var hasFocus by remember { mutableStateOf(false) }
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    var longPressFired by remember { mutableStateOf(false) }

    val stageHeight = itemHeight * spec.focusScale + 36.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(stageHeight)
            .focusRequester(focusRequester)
            .onFocusChanged {
                hasFocus = it.isFocused
                onFocusedChanged(it.isFocused)
                if (!it.isFocused) {
                    longPressJob?.cancel()
                    longPressJob = null
                    longPressFired = false
                }
            }
            .onKeyEvent { event ->
                if (!hasFocus) return@onKeyEvent false
                when (event.type) {
                    KeyEventType.KeyDown -> when (event.key) {
                        Key.DirectionLeft -> {
                            if (interceptLeftRight) {
                                onInterceptLeft()
                            } else {
                                val next = if (circular) {
                                    (safeIndex - 1 + count) % count
                                } else {
                                    (safeIndex - 1).coerceAtLeast(0)
                                }
                                if (next != safeIndex) onSelectedIndexChange(next)
                            }
                            true
                        }
                        Key.DirectionRight -> {
                            if (interceptLeftRight) {
                                onInterceptRight()
                            } else {
                                val next = if (circular) {
                                    (safeIndex + 1) % count
                                } else {
                                    (safeIndex + 1).coerceAtMost(count - 1)
                                }
                                if (next != safeIndex) onSelectedIndexChange(next)
                            }
                            true
                        }
                        Key.DirectionCenter, Key.Enter -> {
                            if (longPressJob == null && onCenterLongClick != null) {
                                longPressFired = false
                                longPressJob = scope.launch {
                                    delay(480L)
                                    longPressFired = true
                                    onCenterLongClick(items[safeIndex])
                                }
                            }
                            true
                        }
                        else -> false
                    }

                    KeyEventType.KeyUp -> when (event.key) {
                        Key.DirectionCenter, Key.Enter -> {
                            longPressJob?.cancel()
                            longPressJob = null
                            if (!longPressFired) {
                                onCenterClick(items[safeIndex])
                            }
                            longPressFired = false
                            true
                        }
                        Key.Menu -> {
                            onCenterLongClick?.invoke(items[safeIndex])
                            onCenterLongClick != null
                        }
                        else -> false
                    }

                    else -> false
                }
            }
            .focusable(),
        contentAlignment = Alignment.TopStart,
    ) {
        val density = LocalDensity.current
        val viewportWidthPx = with(density) { maxWidth.toPx() }
        val itemWidthPx = with(density) { itemWidth.toPx() }
        val itemHeightPx = with(density) { itemHeight.toPx() }
        val centerX = (viewportWidthPx - itemWidthPx) / 2f
        val centerY = ((with(density) { stageHeight.toPx() } - itemHeightPx) / 2f).roundToInt()

        val ringRadiusX = minOf(viewportWidthPx * 0.37f, itemWidthPx * 1.18f)
        val stepAngleRad = (68.0 * PI / 180.0).toFloat()
        val perspectiveCameraDist = 18f * density.density

        val glowColor = Color(roles.focusEffectColor)
        val glowBrush = remember(glowColor, spec.glowAlpha) {
            if (spec.glowAlpha > 0f) {
                Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = spec.glowAlpha * 0.65f), Color.Transparent),
                )
            } else {
                null
            }
        }

        val anchorIndex by remember(count) {
            derivedStateOf {
                val raw = ringPosition.value.roundToInt()
                if (circular) ((raw % count) + count) % count else raw.coerceIn(0, count - 1)
            }
        }

        val visibleIndices = remember(anchorIndex, count, circular) {
            if (circular) {
                (-3..3).map { offset -> ((anchorIndex + offset) % count + count) % count }.distinct()
            } else {
                val minI = (anchorIndex - 3).coerceAtLeast(0)
                val maxI = (anchorIndex + 3).coerceAtMost(count - 1)
                (minI..maxI).toList()
            }
        }

        if (hasFocus && glowBrush != null) {
            Box(
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val p = measurable.measure(constraints)
                        layout(p.width, p.height) {
                            p.placeRelative(
                                x = (centerX - (p.width - itemWidthPx) / 2f).roundToInt(),
                                y = (centerY - (p.height - itemHeightPx) / 2f).roundToInt(),
                            )
                        }
                    }
                    .size(width = itemWidth * 1.45f, height = itemHeight * 1.45f)
                    .background(glowBrush),
            )
        }

        for (index in visibleIndices) {
            val item = items[index]
            val isCenter = index == safeIndex
            val itemFocused = isCenter && hasFocus
            val isMovingItem = selectedOverrideIndex == index

            key(itemKey(item)) {
                val currentItem by rememberUpdatedState(item)
                val currentIsCenter by rememberUpdatedState(isCenter)
                val currentIndex by rememberUpdatedState(index)
                val currentOnCenterClick by rememberUpdatedState(onCenterClick)
                val currentOnCenterLongClick by rememberUpdatedState(onCenterLongClick)
                val currentOnSelectedIndexChange by rememberUpdatedState(onSelectedIndexChange)

                val placedModifier = Modifier
                    .size(width = itemWidth, height = itemHeight)
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        layout(placeable.width, placeable.height) {
                            val currentPos = ringPosition.value
                            val delta = if (circular) {
                                shortestCircularDelta(currentPos, index.toFloat(), count)
                            } else {
                                index.toFloat() - currentPos
                            }
                            val absDelta = abs(delta)
                            val theta = delta * stepAngleRad
                            val depthCos = cos(theta)
                            val x = centerX + sin(theta) * ringRadiusX
                            val tiltY = -sin(theta) * 26f
                            val baseScale = (0.76f + 0.24f * depthCos).coerceIn(0.46f, 1.0f)
                            val focusBoost = 1f + (spec.focusScale - 1f) * (1f - absDelta).coerceIn(0f, 1f)
                            val cardScale = if (hasFocus) baseScale * focusBoost else baseScale
                            val cardAlpha = when {
                                absDelta <= 1.15f -> 1f
                                absDelta <= 2.15f -> (1f - (absDelta - 1.15f) * 0.34f).coerceIn(0.62f, 1f)
                                else -> (0.66f - (absDelta - 2.15f) * 0.9f).coerceIn(0f, 0.66f)
                            }
                            val layerZ = depthCos + if (absDelta < 0.5f) 2f else 0f

                            placeable.placeWithLayer(
                                x = x.roundToInt(),
                                y = centerY,
                                zIndex = layerZ,
                            ) {
                                scaleX = cardScale
                                scaleY = cardScale
                                rotationY = tiltY
                                cameraDistance = perspectiveCameraDist
                                alpha = cardAlpha
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                runCatching { focusRequester.requestFocus() }
                                if (currentIsCenter) {
                                    currentOnCenterClick(currentItem)
                                } else {
                                    currentOnSelectedIndexChange(currentIndex)
                                }
                            },
                            onLongPress = {
                                if (currentIsCenter) {
                                    currentOnCenterLongClick?.invoke(currentItem)
                                }
                            },
                        )
                    }

                styleComponent.CarouselCard(
                    focused = itemFocused,
                    selected = isMovingItem,
                    roles = roles,
                    modifier = placedModifier,
                ) {
                    itemContent(item, isCenter, itemFocused)
                }
            }
        }
    }
}

private fun shortestCircularDelta(from: Float, to: Float, count: Int): Float {
    if (count <= 0) return 0f
    var delta = (to - from) % count
    if (delta > count / 2f) delta -= count
    if (delta < -count / 2f) delta += count
    return delta
}
