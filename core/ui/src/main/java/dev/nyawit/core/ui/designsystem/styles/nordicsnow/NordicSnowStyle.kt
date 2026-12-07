package dev.nyawit.core.ui.designsystem.styles.nordicsnow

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

/** Nordic Snow (`NORDIC_SNOW`): crisp arctic sky light theme with cool teal top accent bars. */
object NordicSnowComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(22.dp)
    private val panelShape = RoundedCornerShape(22.dp)
    private val listBarShape = RoundedCornerShape(16.dp)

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
                for (i in 0 until 24) {
                    val rx = ((i * 61 + 13) % 100) / 100f
                    val ry = ((i * 37 + 23) % 100) / 100f
                    drawCircle(
                        color = Color.White.copy(alpha = if (i % 3 == 0) 0.55f else 0.30f),
                        radius = if (i % 4 == 0) 6f else 3f,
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
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface)
        Box(
            modifier = modifier
                .clip(resolved)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    if (focused || selected) {
                        val barW = size.width * 0.36f
                        drawLine(
                            color = Color(roles.homeAccent),
                            start = Offset((size.width - barW) / 2f, 3.dp.toPx()),
                            end = Offset((size.width + barW) / 2f, 3.dp.toPx()),
                            strokeWidth = 3.dp.toPx(),
                        )
                    }
                }
                .border(1.dp, Color(roles.cardBorder), resolved),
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
                .clip(cardShape)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    if (focused || selected) {
                        val barW = size.width * 0.42f
                        drawLine(
                            color = Color(roles.homeAccent),
                            start = Offset((size.width - barW) / 2f, 4.dp.toPx()),
                            end = Offset((size.width + barW) / 2f, 4.dp.toPx()),
                            strokeWidth = 4.dp.toPx(),
                        )
                    }
                }
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = if (focused) Color(roles.primary) else Color(roles.cardBorder),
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
                .background(Color(roles.surface).copy(alpha = 0.92f))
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
