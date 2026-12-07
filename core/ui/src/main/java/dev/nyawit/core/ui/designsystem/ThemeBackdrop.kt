package dev.nyawit.core.ui.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.colorRoles

/**
 * Renders the active (or given) [ThemeStyle]'s dedicated backdrop component layered with its
 * curated CC0/Public Domain default background image and color-harmonized atmospheric wash.
 */
@Composable
fun ThemeBackdrop(
    modifier: Modifier = Modifier,
    appearance: ThemeAppearance? = null,
    thumbnail: Boolean = false,
    blurDp: Int = 0,
) {
    val activeStyle = appearance?.style ?: LocalThemeStyle.current
    val roles = if (appearance != null) {
        remember(appearance) { colorRoles(appearance) }
    } else {
        LocalColorRoles.current ?: remember { colorRoles(ThemeAppearance.Default) }
    }
    val component = if (appearance != null) {
        remember(appearance.style) { styleComponentOf(appearance.style) }
    } else {
        LocalThemeStyleComponent.current
    }
    val imageBitmap = rememberStyleBackdropBitmap(
        style = activeStyle,
        thumbnail = thumbnail,
        blurDp = blurDp,
    )

    Box(modifier = modifier.fillMaxSize()) {
        component.Backdrop(roles = roles, modifier = Modifier.fillMaxSize())

        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(roles.backdropStart).copy(alpha = 0.44f),
                                Color(roles.backdropMid).copy(alpha = 0.24f),
                                Color(roles.backdropEnd).copy(alpha = 0.58f),
                            ),
                        ),
                    ),
            )
        }
    }
}
