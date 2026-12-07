package dev.nyawit.core.ui.designsystem.styles.frostedday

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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Frosted Day (`GLASS_LIGHT`): bright crystal translucent cards with white specular sheen. */
object FrostedDayComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(24.dp)
    private val panelShape = RoundedCornerShape(24.dp)
    private val listBarShape = RoundedCornerShape(16.dp)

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
                        listOf(Color(roles.homeAccent).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.16f),
                        radius = size.maxDimension * 0.50f,
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.16f),
                    radius = size.maxDimension * 0.50f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF4CC9F0).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.80f),
                        radius = size.maxDimension * 0.45f,
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.80f),
                    radius = size.maxDimension * 0.45f,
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
        val bg = if (focused) Color(roles.inverseSurface).copy(alpha = 0.94f) else Color.White.copy(alpha = 0.68f)
        val borderBrush = Brush.linearGradient(
            if (focused || selected) listOf(Color(roles.primary), Color.White) else listOf(Color.White, Color.White.copy(alpha = 0.35f)),
        )
        Box(
            modifier = modifier
                .clip(resolved)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    if (!focused) {
                        drawRect(
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                                start = Offset.Zero,
                                end = Offset(size.width * 0.5f, size.height * 0.6f),
                            ),
                        )
                    }
                }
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
        val bg = if (focused) Color(roles.inverseSurface).copy(alpha = 0.95f) else Color.White.copy(alpha = 0.72f)
        val rimBrush = Brush.linearGradient(
            if (focused || selected) listOf(Color(roles.primary), Color.White) else listOf(Color.White, Color.White.copy(alpha = 0.40f)),
        )
        Box(
            modifier = modifier
                .clip(cardShape)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = if (focused) 0.14f else 0.38f), Color.Transparent),
                            start = Offset.Zero,
                            end = Offset(size.width * 0.6f, size.height * 0.7f),
                        ),
                    )
                }
                .border(width = if (focused || selected) 2.dp else 1.2.dp, brush = rimBrush, shape = cardShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }

    @Composable
    override fun PanelSurface(roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        Box(
            modifier = modifier
                .clip(panelShape)
                .background(Color.White.copy(alpha = 0.72f))
                .border(1.5.dp, Color.White.copy(alpha = 0.85f), panelShape),
            content = content,
        )
    }

    @Composable
    override fun ListFocusBar(pressed: Boolean, roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        val bg = if (pressed) Color(roles.inverseSurfacePressed) else Color(roles.inverseSurface).copy(alpha = 0.95f)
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
