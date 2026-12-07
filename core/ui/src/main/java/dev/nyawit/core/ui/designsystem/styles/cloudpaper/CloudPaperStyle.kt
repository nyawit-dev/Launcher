package dev.nyawit.core.ui.designsystem.styles.cloudpaper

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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Cloud Paper (`DEFAULT_LIGHT`): crisp daylight surfaces with soft studio depth. */
object CloudPaperComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(20.dp)
    private val panelShape = RoundedCornerShape(20.dp)
    private val listBarShape = RoundedCornerShape(14.dp)

    @Composable
    override fun Backdrop(roles: ColorRoles, modifier: Modifier) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(roles.backdropStart), Color(roles.backdropMid), Color(roles.backdropEnd)),
                    ),
                ),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.70f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.18f),
                        radius = size.maxDimension * 0.50f,
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.18f),
                    radius = size.maxDimension * 0.50f,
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
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface)
        Box(
            modifier = modifier
                .drawBehind {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = if (focused) 0.14f else 0.05f),
                        topLeft = Offset(0f, 3.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                    )
                }
                .clip(resolved)
                .background(bg)
                .border(
                    width = if (focused || selected) 2.dp else 1.dp,
                    color = if (focused || selected) Color(roles.primary) else Color(roles.cardBorder),
                    shape = resolved,
                ),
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
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface)
        Box(
            modifier = modifier
                .drawBehind {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = if (focused) 0.16f else 0.06f),
                        topLeft = Offset(0f, 5.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx()),
                    )
                }
                .clip(cardShape)
                .background(bg)
                .border(
                    width = if (focused || selected) 2.5.dp else 1.dp,
                    color = if (focused || selected) Color(roles.primary) else Color(roles.cardBorder),
                    shape = cardShape,
                ),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }

    @Composable
    override fun PanelSurface(roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        Box(
            modifier = modifier
                .clip(panelShape)
                .background(Color(roles.surface).copy(alpha = 0.94f))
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
                .border(2.dp, Color(roles.primary), listBarShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
