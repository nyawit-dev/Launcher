package dev.nyawit.core.ui.designsystem

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.colorRoles
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Whether moving the selection by [delta] should slide the list instead of only moving the focus:
 * when the row beyond the next one isn't shown whole, the list slides a row so it is, the focused
 * row staying where it is meanwhile.
 */
fun needsSlide(selection: Int, firstIndex: Int, shown: Int, lastIndex: Int, delta: Int): Boolean {
    val lastVisible = firstIndex + shown - 1
    return if (delta > 0) {
        selection >= lastVisible && selection < lastIndex
    } else {
        selection <= firstIndex && selection > 0
    }
}

/**
 * Where the focus bar stays while the list slides a row: the slot the moved row will land in,
 * counted from the window's start once it has slid.
 */
fun barSlot(selection: Int, firstIndex: Int, slideDirection: Int, shown: Int, maxFirst: Int): Int {
    val targetFirst = (firstIndex + slideDirection).coerceIn(0, maxFirst)
    return (selection - targetFirst).coerceIn(0, shown - 1)
}

/**
 * A TV list whose window of whole rows slides under a focus bar rendered by the active
 * [ThemeStyleComponent.ListFocusBar].
 */
@Composable
fun <T> TvList(
    items: List<T>,
    modifier: Modifier = Modifier,
    rowHeight: Dp = 64.dp,
    gap: Dp = 10.dp,
    shape: Shape? = null,
    fadeColor: Color = Color.Transparent,
    initialIndex: Int = 0,
    requestFocusOnStart: Boolean = true,
    onSelectionChanged: (T) -> Unit = {},
    onFocusedChanged: (Boolean) -> Unit = {},
    onClick: (T) -> Unit = {},
    itemContent: @Composable (item: T, focused: Boolean) -> Unit,
) {
    if (items.isEmpty()) return

    val spec = LocalThemeVisualSpec.current
    val roles = LocalColorRoles.current ?: remember { colorRoles(ThemeAppearance.Default) }
    val styleComponent = LocalThemeStyleComponent.current
    val resolvedShape = shape ?: RoundedCornerShape(spec.cornerDp.dp)

    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val row = with(density) { rowHeight.roundToPx() }
        val space = with(density) { gap.roundToPx() }
        val content = items.size * row + (items.size - 1) * space
        val room = if (maxHeight == Dp.Infinity) content else with(density) { maxHeight.roundToPx() }

        val fit = remember(room, content, row, space) { fitRows(room, content, row, space) }
        val pitch = fit?.let { (it.window + space) / it.shown } ?: (row + space)
        val shownRow = (pitch - space).coerceAtLeast(1)
        val window = fit?.window ?: content
        val shown = fit?.shown ?: items.size
        val maxFirst = (items.size - shown).coerceAtLeast(0)

        val scope = rememberCoroutineScope()
        val focus = remember { FocusRequester() }

        var firstIndex by rememberSaveable { mutableStateOf(initialIndex.coerceIn(0, maxFirst)) }
        var selection by rememberSaveable { mutableStateOf(initialIndex.coerceIn(0, items.lastIndex)) }
        var hasFocus by remember { mutableStateOf(false) }
        var pressed by remember { mutableStateOf(false) }

        var slideDirection by remember { mutableIntStateOf(0) }
        var slideOffset by remember { mutableFloatStateOf(0f) }
        var slideJob by remember { mutableStateOf<Job?>(null) }

        fun endSlideAtOnce() {
            if (slideJob == null) return
            slideJob?.cancel()
            slideJob = null
            firstIndex = (firstIndex + slideDirection).coerceIn(0, maxFirst)
            slideDirection = 0
            slideOffset = 0f
        }

        fun startSlide(direction: Int) {
            slideJob?.cancel()
            slideDirection = direction
            slideOffset = 0f
            slideJob = scope.launch {
                animate(
                    initialValue = 0f,
                    targetValue = pitch.toFloat(),
                    animationSpec = tween(durationMillis = 150),
                ) { value, _ -> slideOffset = value }
                firstIndex = (firstIndex + direction).coerceIn(0, maxFirst)
                slideDirection = 0
                slideOffset = 0f
                slideJob = null
            }
        }

        fun move(delta: Int) {
            endSlideAtOnce()
            val next = selection + delta
            if (next !in items.indices) return
            selection = next
            onSelectionChanged(items[next])
            if (needsSlide(next, firstIndex, shown, items.lastIndex, delta)) startSlide(delta)
        }

        LaunchedEffect(items, shown) {
            endSlideAtOnce()
            selection = selection.coerceIn(0, items.lastIndex)
            firstIndex = firstIndex.coerceIn(0, maxFirst)
        }

        LaunchedEffect(requestFocusOnStart) {
            if (requestFocusOnStart) runCatching { focus.requestFocus() }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(with(density) { window.toDp() })
                .clip(resolvedShape)
                .focusRequester(focus)
                .onFocusChanged {
                    hasFocus = it.isFocused
                    onFocusedChanged(it.isFocused)
                    if (!it.isFocused) pressed = false
                }
                .onKeyEvent { event ->
                    if (!hasFocus) return@onKeyEvent false
                    when (event.type) {
                        KeyEventType.KeyDown -> when (event.key) {
                            Key.DirectionUp -> {
                                move(-1)
                                true
                            }
                            Key.DirectionDown -> {
                                move(1)
                                true
                            }
                            Key.DirectionCenter, Key.Enter -> {
                                endSlideAtOnce()
                                pressed = true
                                true
                            }
                            else -> false
                        }
                        KeyEventType.KeyUp -> when (event.key) {
                            Key.DirectionCenter, Key.Enter -> {
                                pressed = false
                                onClick(items[selection])
                                true
                            }
                            else -> false
                        }
                        else -> false
                    }
                }
                .focusable(),
        ) {
            val targetFirst = (firstIndex + slideDirection).coerceIn(0, maxFirst)
            val first = minOf(firstIndex, targetFirst)
            val last = (maxOf(firstIndex, targetFirst) + shown - 1).coerceAtMost(items.lastIndex)

            for (index in first..last) {
                Box(
                    modifier = Modifier
                        .offset {
                            // Read slideOffset in layout: per-frame slide invalidates layout
                            // of the rows only, not a full recomposition of the list.
                            IntOffset(
                                x = 0,
                                y = ((index - firstIndex) * pitch - slideDirection * slideOffset).toInt(),
                            )
                        }
                        .fillMaxWidth()
                        .height(with(density) { shownRow.toDp() }),
                    contentAlignment = Alignment.Center,
                ) {
                    itemContent(items[index], false)
                }
            }

            if (hasFocus) {
                val slot = barSlot(selection, firstIndex, slideDirection, shown, maxFirst)
                styleComponent.ListFocusBar(
                    pressed = pressed,
                    roles = roles,
                    modifier = Modifier
                        .offset { IntOffset(x = 0, y = slot * pitch) }
                        .fillMaxWidth()
                        .height(with(density) { shownRow.toDp() }),
                ) {
                    itemContent(items[selection], true)
                }
            }

            if (fadeColor != Color.Transparent) {
                val above = firstIndex > 0 || (slideDirection < 0 && slideOffset > 0f)
                val below = firstIndex + shown < items.size || (slideDirection > 0 && slideOffset > 0f)
                if (above) {
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(rowHeight)
                            .background(Brush.verticalGradient(listOf(fadeColor, Color.Transparent))),
                    )
                }
                if (below) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(rowHeight)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, fadeColor))),
                    )
                }
            }
        }
    }
}
