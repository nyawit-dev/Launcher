package dev.nyawit.core.ui.designsystem.styles.antariksa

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Antariksa (`ANTARIKSA`): deep cosmic starfield, nebula wash, and orbital ring highlights. */
object AntariksaComponent : ThemeStyleComponent {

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
                val starColor = Color(roles.onSurface)
                val accent = Color(roles.homeAccent)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.20f),
                        radius = size.maxDimension * 0.48f,
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.20f),
                    radius = size.maxDimension * 0.48f,
                )
                drawCircle(
                    color = accent.copy(alpha = 0.12f),
                    radius = size.minDimension * 0.44f,
                    center = Offset(size.width * 0.78f, size.height * 0.20f),
                    style = Stroke(width = 1.5f),
                )
                for (i in 0 until 48) {
                    val rx = ((i * 73 + 19) % 100) / 100f
                    val ry = ((i * 41 + 37) % 100) / 100f
                    val r = if (i % 6 == 0) 2.4f else 1.2f
                    val alpha = if (i % 4 == 0) 0.55f else 0.22f
                    drawCircle(
                        color = starColor.copy(alpha = alpha),
                        radius = r,
                        center = Offset(size.width * rx, size.height * ry),
                    )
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
        val resolved = shape ?: cardShape
        val cosmic = Color(roles.homeAccent)
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface).copy(alpha = 0.90f)
        Box(
            modifier = modifier
                .drawBehind {
                    if (focused) {
                        val r = size.maxDimension * 0.85f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(cosmic.copy(alpha = 0.40f), Color.Transparent),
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
                .border(
                    width = if (focused || selected) 2.dp else 1.dp,
                    color = if (focused || selected) cosmic else Color(roles.cardBorder),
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
        val cosmic = Color(roles.homeAccent)
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface).copy(alpha = 0.92f)
        Box(
            modifier = modifier
                .clip(cardShape)
                .background(bg)
                .border(
                    width = if (focused || selected) 2.dp else 1.dp,
                    color = if (focused || selected) cosmic else Color(roles.cardBorder),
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
                .background(Color(roles.surface).copy(alpha = 0.86f))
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
                .border(2.dp, Color(roles.homeAccent), listBarShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
