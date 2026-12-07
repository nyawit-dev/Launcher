package dev.nyawit.core.ui.designsystem.styles.cyberneon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Cyber Neon (`CYBER_NEON`): chamfered CutCornerShape cards, glowing neon rim, and laser grid. */
object CyberNeonComponent : ThemeStyleComponent {

    private val cardShape = CutCornerShape(14.dp)
    private val panelShape = CutCornerShape(16.dp)
    private val listBarShape = CutCornerShape(8.dp)
    private val neonMagenta = Color(0xFFFF2A85)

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
                val accent = Color(roles.homeAccent)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(neonMagenta.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.12f),
                        radius = size.maxDimension * 0.50f,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.12f),
                    radius = size.maxDimension * 0.50f,
                )
                val step = 54f
                var x = 0f
                while (x <= size.width) {
                    drawLine(accent.copy(alpha = 0.11f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(accent.copy(alpha = 0.11f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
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
        val resolved = if (shape == null) cardShape else CutCornerShape(8.dp)
        val neon = Color(roles.homeAccent)
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface).copy(alpha = 0.90f)
        val borderBrush = Brush.linearGradient(
            if (focused || selected) listOf(neon, neonMagenta) else listOf(neon.copy(alpha = 0.4f), neonMagenta.copy(alpha = 0.25f)),
        )
        Box(
            modifier = modifier
                .drawBehind {
                    if (focused) {
                        val r = size.maxDimension * 0.85f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(neon.copy(alpha = 0.45f), Color.Transparent),
                                center = center,
                                radius = r,
                            ),
                            radius = r,
                            center = center,
                        )
                    }
                }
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
        val neon = Color(roles.homeAccent)
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface).copy(alpha = 0.90f)
        val rimBrush = Brush.linearGradient(
            if (focused || selected) listOf(neon, neonMagenta) else listOf(neon.copy(alpha = 0.45f), neonMagenta.copy(alpha = 0.30f)),
        )
        Box(
            modifier = modifier
                .clip(cardShape)
                .background(bg)
                .border(width = if (focused || selected) 2.5.dp else 1.2.dp, brush = rimBrush, shape = cardShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }

    @Composable
    override fun PanelSurface(roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        val neon = Color(roles.homeAccent)
        Box(
            modifier = modifier
                .clip(panelShape)
                .background(Color(roles.surface).copy(alpha = 0.88f))
                .border(
                    1.5.dp,
                    Brush.linearGradient(listOf(neon.copy(alpha = 0.65f), neonMagenta.copy(alpha = 0.45f))),
                    panelShape,
                ),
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
                .border(2.dp, Brush.horizontalGradient(listOf(Color(roles.homeAccent), neonMagenta)), listBarShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
