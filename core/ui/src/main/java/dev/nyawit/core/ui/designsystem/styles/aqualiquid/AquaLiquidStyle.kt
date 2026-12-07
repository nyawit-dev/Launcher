package dev.nyawit.core.ui.designsystem.styles.aqualiquid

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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Aqua Liquid (`AQUA_LIQUID`): deep oceanic refractive liquid glass with curved caustics and top lip glint. */
object AquaLiquidComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(28.dp)
    private val panelShape = RoundedCornerShape(28.dp)
    private val listBarShape = RoundedCornerShape(18.dp)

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
                val wave = Path().apply {
                    moveTo(0f, size.height * 0.68f)
                    cubicTo(
                        size.width * 0.28f,
                        size.height * 0.42f,
                        size.width * 0.62f,
                        size.height * 0.88f,
                        size.width,
                        size.height * 0.50f,
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(
                    path = wave,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF00E5FF).copy(alpha = 0.14f), Color(roles.homeAccent).copy(alpha = 0.08f)),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(roles.homeAccent).copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.20f, size.height * 0.24f),
                        radius = size.maxDimension * 0.42f,
                    ),
                    center = Offset(size.width * 0.20f, size.height * 0.24f),
                    radius = size.maxDimension * 0.42f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color.Transparent),
                        center = Offset(size.width * 0.84f, size.height * 0.78f),
                        radius = size.maxDimension * 0.48f,
                    ),
                    center = Offset(size.width * 0.84f, size.height * 0.78f),
                    radius = size.maxDimension * 0.48f,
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
        val bg = if (focused) Color(roles.inverseSurface).copy(alpha = 0.94f) else Color(roles.surface).copy(alpha = 0.48f)
        val borderBrush = Brush.linearGradient(
            if (focused) {
                listOf(Color.White, Color(roles.homeAccent), Color(0xFF38BDF8))
            } else {
                listOf(Color.White.copy(alpha = 0.52f), Color(roles.homeAccent).copy(alpha = 0.25f))
            },
        )
        Box(
            modifier = modifier
                .clip(resolved)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    if (!focused) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.45f,
                            ),
                            cornerRadius = CornerRadius(size.minDimension * 0.35f),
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
        val bg = if (focused) Color(roles.inverseSurface).copy(alpha = 0.94f) else Color(roles.surface).copy(alpha = 0.48f)
        val rimBrush = Brush.sweepGradient(
            if (focused) {
                listOf(Color(roles.homeAccent), Color.White, Color(0xFF38BDF8), Color(roles.homeAccent))
            } else {
                listOf(Color.White.copy(alpha = 0.56f), Color(0xFF38BDF8).copy(alpha = 0.24f), Color.White.copy(alpha = 0.44f))
            },
        )
        Box(
            modifier = modifier
                .clip(cardShape)
                .background(bg)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (focused) 0.14f else 0.24f),
                                Color.Transparent,
                                Color(roles.homeAccent).copy(alpha = if (focused) 0.06f else 0.10f),
                            ),
                        ),
                    )
                    // Specular upper glass crescent glint
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (focused) 0.28f else 0.36f),
                        topLeft = Offset(size.width * 0.08f, 3.dp.toPx()),
                        size = Size(size.width * 0.84f, 4.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                    )
                }
                .border(width = if (focused || selected) 2.2.dp else 1.2.dp, brush = rimBrush, shape = cardShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }

    @Composable
    override fun PanelSurface(roles: ColorRoles, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
        Box(
            modifier = modifier
                .clip(panelShape)
                .background(Color(roles.surface).copy(alpha = 0.52f))
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.14f), Color.Transparent, Color(roles.homeAccent).copy(alpha = 0.07f)),
                        ),
                    )
                }
                .border(
                    1.2.dp,
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.48f), Color(0xFF38BDF8).copy(alpha = 0.22f))),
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
                .border(
                    2.dp,
                    Brush.horizontalGradient(listOf(Color(roles.homeAccent), Color.White, Color(0xFF38BDF8))),
                    listBarShape,
                ),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
