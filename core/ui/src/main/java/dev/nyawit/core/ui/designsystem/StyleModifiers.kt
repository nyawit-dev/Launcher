package dev.nyawit.core.ui.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.colorRoles

/**
 * Container panel whose visual surface is drawn by the active [ThemeStyleComponent.PanelSurface]
 * as a sibling background layer so switching [ThemeStyle] never unmounts [content] or drops focus.
 */
@Composable
fun StyledPanel(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val roles = LocalColorRoles.current ?: remember { colorRoles(ThemeAppearance.Default) }
    val styleComponent = LocalThemeStyleComponent.current

    Box(
        modifier = modifier,
        propagateMinConstraints = true,
    ) {
        styleComponent.PanelSurface(
            roles = roles,
            modifier = Modifier.matchParentSize(),
            content = {},
        )
        Box(
            modifier = Modifier,
            propagateMinConstraints = true,
            content = content,
        )
    }
}
