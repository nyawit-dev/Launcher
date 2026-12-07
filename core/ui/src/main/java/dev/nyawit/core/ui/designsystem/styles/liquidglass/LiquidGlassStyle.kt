package dev.nyawit.core.ui.designsystem.styles.liquidglass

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

/** Liquid Glass (`GLASS_DARK`): frosted translucent glass surfaces with specular bevel sheen. */
object LiquidGlassComponent : ThemeStyleComponent {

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
                        listOf(Color(roles.homeAccent).copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.80f, size.height * 0.18f),
                        radius = size.maxDimension * 0.55f,
                    ),
                    center = Offset(size.width * 0.80f, size.height * 0.18f),
                    radius = size.maxDimension * 0.55f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF7C4DFF).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.82f),
                        radius = size.maxDimension * 0.45f,
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.82f),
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
        val bg = if (focused) Color(roles.inverseSurface).copy(alpha = 0.94f) else Color(roles.surface).copy(alpha = 0.58f)
        val borderBrush = Brush.linearGradient(
            if (focused) {
                listOf(Color(roles.homeAccent), Color.White.copy(alpha = 0.85f))
            } else {
                listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.10f))
            },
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
                                listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                                start = Offset.Zero,
                                end = Offset(size.width * 0.6f, size.height * 0.7f),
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
        val bg = if (focused) Color(roles.inverseSurface).copy(alpha = 0.95f) else Color(roles.surface).copy(alpha = 0.62f)
        val rimBrush = Brush.linearGradient(
            if (focused) {
                listOf(Color(roles.homeAccent), Color.White.copy(alpha = 0.90f))
            } else {
                listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.12f))
            },
        )
        Box(
            modifier = modifier
                .clip(cardShape)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = if (focused) 0.10f else 0.20f), Color.Transparent),
                            start = Offset.Zero,
                            end = Offset(size.width * 0.65f, size.height * 0.75f),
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
                .background(Color(roles.surface).copy(alpha = 0.62f))
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
                            start = Offset.Zero,
                            end = Offset(size.width * 0.5f, size.height * 0.6f),
                        ),
                    )
                }
                .border(
                    1.dp,
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.10f))),
                    panelShape,
                ),
            content = content,
        )
    }

    @Composable
    override fun ListFocusBar(pressed: Boolean, roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        val bg = if (pressed) Color(roles.inverseSurfacePressed) else Color(roles.inverseSurface).copy(alpha = 0.94f)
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
