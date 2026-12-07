package dev.nyawit.core.ui.designsystem.styles.sawitestate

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

/** Sawit Signature (`SAWIT_ESTATE`): emerald canopy gradient with warm amber ember highlights. */
object SawitEstateComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(18.dp)
    private val panelShape = RoundedCornerShape(20.dp)
    private val listBarShape = RoundedCornerShape(14.dp)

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
                val ember = Color(roles.homeAccent)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(ember.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.2f, size.height * 0.85f),
                        radius = size.maxDimension * 0.45f,
                    ),
                    center = Offset(size.width * 0.2f, size.height * 0.85f),
                    radius = size.maxDimension * 0.45f,
                )
                for (i in 0 until 14) {
                    val rx = ((i * 67 + 11) % 94 + 3) / 100f
                    val ry = ((i * 39 + 29) % 70 + 25) / 100f
                    drawCircle(
                        color = ember.copy(alpha = if (i % 3 == 0) 0.35f else 0.16f),
                        radius = if (i % 2 == 0) 3.2f else 2f,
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
                .border(
                    width = if (focused || selected) 2.dp else 1.dp,
                    color = if (focused || selected) Color(roles.homeAccent) else Color(roles.cardBorder),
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
        val ember = Color(roles.homeAccent)
        val bg = if (focused) Color(roles.inverseSurface) else Color(roles.surface)
        Box(
            modifier = modifier
                .clip(cardShape)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, ember.copy(alpha = if (focused) 0.9f else 0.3f), Color.Transparent)),
                        start = Offset(0f, size.height - 3.dp.toPx()),
                        end = Offset(size.width, size.height - 3.dp.toPx()),
                        strokeWidth = 3.dp.toPx(),
                    )
                }
                .border(
                    width = if (focused || selected) 2.dp else 1.dp,
                    color = if (focused || selected) ember else Color(roles.cardBorder),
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
