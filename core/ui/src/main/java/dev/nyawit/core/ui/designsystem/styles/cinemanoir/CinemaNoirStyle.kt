package dev.nyawit.core.ui.designsystem.styles.cinemanoir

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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Cinema Noir (`CINEMA_NOIR`): warm theater projector beam with gold marquee corner brackets. */
object CinemaNoirComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(14.dp)
    private val panelShape = RoundedCornerShape(16.dp)
    private val listBarShape = RoundedCornerShape(10.dp)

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
                val beam = Path().apply {
                    moveTo(size.width * 0.42f, 0f)
                    lineTo(size.width * 0.58f, 0f)
                    lineTo(size.width * 0.90f, size.height)
                    lineTo(size.width * 0.10f, size.height)
                    close()
                }
                drawPath(
                    path = beam,
                    brush = Brush.verticalGradient(
                        listOf(Color(roles.homeAccent).copy(alpha = 0.16f), Color.Transparent),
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
        val resolved = shape ?: cardShape
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface)
        val borderColor = when {
            focused -> Color(roles.homeAccent)
            selected -> Color(roles.primary).copy(alpha = 0.7f)
            else -> Color(roles.cardBorder)
        }
        Box(
            modifier = modifier
                .clip(resolved)
                .background(bg)
                .border(width = if (focused) 2.dp else 1.dp, color = borderColor, shape = resolved),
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
        val gold = Color(roles.homeAccent)
        Box(
            modifier = modifier
                .clip(cardShape)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    if (focused || selected) {
                        val len = 14.dp.toPx()
                        val pad = 7.dp.toPx()
                        val stroke = 2.5.dp.toPx()
                        // Gold marquee corner ticks
                        drawLine(gold, Offset(pad, pad), Offset(pad + len, pad), stroke)
                        drawLine(gold, Offset(pad, pad), Offset(pad, pad + len), stroke)
                        drawLine(gold, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), stroke)
                        drawLine(gold, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), stroke)
                    }
                }
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = if (focused) gold else Color(roles.cardBorder),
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
                .border(1.dp, Color(roles.homeAccent).copy(alpha = 0.35f), panelShape),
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
