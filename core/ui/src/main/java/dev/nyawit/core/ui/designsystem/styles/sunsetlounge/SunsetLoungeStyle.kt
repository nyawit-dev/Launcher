package dev.nyawit.core.ui.designsystem.styles.sunsetlounge

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Dusk Horizon (`SUNSET_LOUNGE`): warm twilight horizon sun glow with sunset gradient rims. */
object SunsetLoungeComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(22.dp)
    private val panelShape = RoundedCornerShape(22.dp)
    private val listBarShape = RoundedCornerShape(14.dp)
    private val coral = Color(0xFFFF6E6C)

    @Composable
    override fun Backdrop(roles: ColorRoles, modifier: Modifier) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(roles.backdropStart), Color(roles.backdropMid), Color(roles.backdropEnd)),
                    ),
                ),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(roles.homeAccent).copy(alpha = 0.28f), coral.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.88f),
                        radius = size.maxDimension * 0.52f,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.88f),
                    radius = size.maxDimension * 0.52f,
                )
            }
        }
    }

    @Composable
    override fun TileSurface(
        focused: Boolean,
        selected: Boolean,
        roles: ColorRoles,
        shape: Shape?,
        modifier: Modifier,
        content: @Composable BoxScope.() -> Unit,
    ) {
        val resolved = shape ?: cardShape
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface).copy(alpha = 0.90f)
        val borderBrush = Brush.horizontalGradient(
            if (focused || selected) listOf(Color(roles.homeAccent), coral) else listOf(Color(roles.cardBorder), Color(roles.cardBorder)),
        )
        Box(
            modifier = modifier
                .clip(resolved)
                .background(bg)
                .border(width = if (focused || selected) 2.dp else 1.dp, brush = borderBrush, shape = resolved),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }

    @Composable
    override fun CarouselCard(
        focused: Boolean,
        selected: Boolean,
        roles: ColorRoles,
        modifier: Modifier,
        content: @Composable BoxScope.() -> Unit,
    ) {
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface).copy(alpha = 0.92f)
        val rimBrush = Brush.linearGradient(
            if (focused || selected) listOf(Color(roles.homeAccent), coral) else listOf(Color(roles.cardBorder), Color(roles.cardBorder)),
        )
        Box(
            modifier = modifier
                .clip(cardShape)
                .background(bg)
                .border(width = if (focused || selected) 2.5.dp else 1.dp, brush = rimBrush, shape = cardShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }

    @Composable
    override fun PanelSurface(roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        Box(
            modifier = modifier
                .clip(panelShape)
                .background(Color(roles.surface).copy(alpha = 0.88f))
                .border(1.dp, Color(roles.cardBorder), panelShape),
            content = content,
        )
    }

    @Composable
    override fun ListFocusBar(pressed: Boolean, roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        val bg = if (pressed) Color(roles.inverseSurfacePressed) else Color(roles.inverseSurface)
        Box(
            modifier = modifier
                .clip(listBarShape)
                .background(bg)
                .border(2.dp, Brush.horizontalGradient(listOf(Color(roles.homeAccent), coral)), listBarShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
