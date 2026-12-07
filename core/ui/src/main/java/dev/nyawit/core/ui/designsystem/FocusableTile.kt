package dev.nyawit.core.ui.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.colorRoles

/**
 * One focusable tile of the TV UI: keeps both the [FocusTargetNode] and [content] outside
 * [ThemeStyleComponent.TileSurface] so switching [ThemeStyle] never drops focus.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FocusableTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onFocused: (Boolean) -> Unit = {},
    selected: Boolean = false,
    zooms: Boolean = true,
    shape: Shape? = null,
    cornerDp: Dp? = null,
    content: @Composable BoxScope.(focused: Boolean) -> Unit,
) {
    val roles = LocalColorRoles.current ?: remember { colorRoles(ThemeAppearance.Default) }
    val spec = LocalThemeVisualSpec.current
    val styleComponent = LocalThemeStyleComponent.current

    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (focused && zooms) spec.focusScale else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "tileScale",
    )

    val interactive = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .defaultMinSize(minHeight = 28.dp)
        .onFocusChanged {
            focused = it.isFocused
            onFocused(it.isFocused)
        }
        .let { base ->
            if (onLongClick != null) {
                base.combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onLongClick = onLongClick,
                    onClick = onClick,
                )
            } else {
                base.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
            }
        }

    Box(
        modifier = interactive,
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        styleComponent.TileSurface(
            focused = focused,
            selected = selected,
            roles = roles,
            shape = shape,
            modifier = Modifier.matchParentSize(),
            content = {},
        )
        Box(contentAlignment = Alignment.Center) {
            content(focused)
        }
    }
}
