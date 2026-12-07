package dev.nyawit.core.ui.designsystem.styles.retroarcade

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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Retro CRT (`RETRO_ARCADE`): sharp terminal corners, CRT scanlines, and phosphor brackets. */
object RetroArcadeComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(3.dp)
    private val panelShape = RoundedCornerShape(4.dp)
    private val listBarShape = RoundedCornerShape(2.dp)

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
                val phosphor = Color(roles.homeAccent)
                var y = 0f
                while (y <= size.height) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.25f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f,
                    )
                    y += 8f
                }
                drawRect(
                    brush = Brush.radialGradient(
                        listOf(phosphor.copy(alpha = 0.12f), Color.Transparent),
                        center = center,
                        radius = size.maxDimension * 0.6f,
                    ),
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
        val resolved = cardShape
        val phosphor = Color(roles.homeAccent)
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface)
        Box(
            modifier = modifier
                .drawBehind {
                    val off = 3.dp.toPx()
                    drawRect(
                        color = if (focused) phosphor.copy(alpha = 0.65f) else Color(0xFF030805),
                        topLeft = Offset(off, off),
                        size = size,
                    )
                }
                .clip(resolved)
                .background(bg)
                .border(
                    width = if (focused || selected) 2.dp else 1.dp,
                    color = if (focused || selected) phosphor else Color(roles.cardBorder),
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
        val phosphor = Color(roles.homeAccent)
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface)
        Box(
            modifier = modifier
                .drawBehind {
                    val off = 4.dp.toPx()
                    drawRect(
                        color = if (focused) phosphor.copy(alpha = 0.70f) else Color(0xFF030805),
                        topLeft = Offset(off, off),
                        size = size,
                    )
                }
                .clip(cardShape)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    // Subtle scanline overlay on resting retro cards
                    if (!focused) {
                        var y = 0f
                        while (y < size.height) {
                            drawLine(Color.Black.copy(alpha = 0.14f), Offset(0f, y), Offset(size.width, y), 1.5f)
                            y += 6f
                        }
                    }
                }
                .border(
                    width = if (focused || selected) 2.dp else 1.dp,
                    color = if (focused || selected) phosphor else Color(roles.cardBorder),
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
                .background(Color(roles.surface).copy(alpha = 0.95f))
                .border(2.dp, Color(roles.cardBorder), panelShape),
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
                .border(2.dp, Color(roles.homeAccent), listBarShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
