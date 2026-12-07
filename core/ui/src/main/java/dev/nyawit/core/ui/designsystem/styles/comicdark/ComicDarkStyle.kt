package dev.nyawit.core.ui.designsystem.styles.comicdark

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

/** Comic Ink Dark (`COMIC_DARK`): halftone backdrop, thick ink outlines, and solid offset shadows. */
object ComicDarkComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(10.dp)
    private val panelShape = RoundedCornerShape(12.dp)
    private val listBarShape = RoundedCornerShape(10.dp)
    private val inkShadow = Color(0xFF0A050A)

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
                val step = 32f
                val cols = (size.width / step).toInt().coerceAtMost(60)
                val rows = (size.height / step).toInt().coerceAtMost(36)
                for (r in 0..rows) {
                    val t = r.toFloat() / rows.coerceAtLeast(1)
                    val radius = 1.6f + t * 2.4f
                    val alpha = 0.05f + t * 0.07f
                    for (c in 0..cols) {
                        val xShift = if (r % 2 == 0) 0f else step * 0.5f
                        drawCircle(
                            color = Color(roles.onSurface).copy(alpha = alpha),
                            radius = radius,
                            center = Offset(c * step + xShift, r * step),
                        )
                    }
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
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface)
        val borderColor = if (focused || selected) Color(roles.homeAccent) else Color(roles.cardBorder)
        Box(
            modifier = modifier
                .drawBehind {
                    val off = 4.dp.toPx()
                    val rad = 10.dp.toPx()
                    drawRoundRect(
                        color = if (focused) Color(roles.homeAccent) else inkShadow,
                        topLeft = Offset(off, off),
                        size = size,
                        cornerRadius = CornerRadius(rad, rad),
                    )
                }
                .clip(resolved)
                .background(bg)
                .border(width = 3.dp, color = borderColor, shape = resolved),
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
        val borderColor = if (focused || selected) Color(roles.homeAccent) else Color(roles.cardBorder)
        Box(
            modifier = modifier
                .drawBehind {
                    val off = 6.dp.toPx()
                    val rad = 10.dp.toPx()
                    drawRoundRect(
                        color = if (focused) Color(roles.homeAccent) else inkShadow,
                        topLeft = Offset(off, off),
                        size = size,
                        cornerRadius = CornerRadius(rad, rad),
                    )
                }
                .clip(cardShape)
                .background(bg)
                .border(width = 3.dp, color = borderColor, shape = cardShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }

    @Composable
    override fun PanelSurface(roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        Box(
            modifier = modifier
                .drawBehind {
                    val off = 6.dp.toPx()
                    val rad = 12.dp.toPx()
                    drawRoundRect(
                        color = inkShadow,
                        topLeft = Offset(off, off),
                        size = size,
                        cornerRadius = CornerRadius(rad, rad),
                    )
                }
                .clip(panelShape)
                .background(Color(roles.surface))
                .border(3.dp, Color(roles.cardBorder), panelShape),
            content = content,
        )
    }

    @Composable
    override fun ListFocusBar(pressed: Boolean, roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        val bg = if (pressed) Color(roles.inverseSurfacePressed) else Color(roles.inverseSurface)
        Box(
            modifier = modifier
                .drawBehind {
                    val off = 4.dp.toPx()
                    val rad = 10.dp.toPx()
                    drawRoundRect(
                        color = Color(roles.homeAccent),
                        topLeft = Offset(off, off),
                        size = size,
                        cornerRadius = CornerRadius(rad, rad),
                    )
                }
                .clip(listBarShape)
                .background(bg)
                .border(3.dp, inkShadow, listBarShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
