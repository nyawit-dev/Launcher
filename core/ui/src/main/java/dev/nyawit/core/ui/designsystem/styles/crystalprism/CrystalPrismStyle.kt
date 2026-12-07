package dev.nyawit.core.ui.designsystem.styles.crystalprism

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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.nyawit.core.ui.designsystem.ThemeStyleComponent
import dev.nyawit.domain.appearance.ColorRoles

/** Crystal Prism (`CRYSTAL_PRISM`): daylight iridescent liquid glass with spectral rim refraction. */
object CrystalPrismComponent : ThemeStyleComponent {

    private val cardShape = RoundedCornerShape(28.dp)
    private val panelShape = RoundedCornerShape(28.dp)
    private val listBarShape = RoundedCornerShape(18.dp)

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
                        listOf(Color(0xFF7DD3FC).copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.22f),
                        radius = size.maxDimension * 0.45f,
                    ),
                    center = Offset(size.width * 0.22f, size.height * 0.22f),
                    radius = size.maxDimension * 0.45f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFC084FC).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.30f),
                        radius = size.maxDimension * 0.42f,
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.30f),
                    radius = size.maxDimension * 0.42f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFF9A8D4).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.56f, size.height * 0.86f),
                        radius = size.maxDimension * 0.44f,
                    ),
                    center = Offset(size.width * 0.56f, size.height * 0.86f),
                    radius = size.maxDimension * 0.44f,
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
            if (focused || selected) {
                listOf(Color(0xFF7DD3FC), Color.White, Color(0xFFC084FC))
            } else {
                listOf(Color.White, Color(0xFFBAE6FD).copy(alpha = 0.65f))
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
                                listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                                start = Offset.Zero,
                                end = Offset(size.width * 0.55f, size.height * 0.65f),
                            ),
                        )
                    }
                }
                .border(width = if (focused || selected) 2.dp else 1.2.dp, brush = borderBrush, shape = resolved),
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
        val bg = if (focused) Color(roles.inverseSurface).copy(alpha = 0.94f) else Color.White.copy(alpha = 0.64f)
        val prismBorder = Brush.sweepGradient(
            if (focused || selected) {
                listOf(Color(0xFF7DD3FC), Color.White, Color(0xFFC084FC), Color(0xFFF9A8D4), Color(0xFF7DD3FC))
            } else {
                listOf(Color.White, Color(0xFF7DD3FC).copy(alpha = 0.55f), Color(0xFFC084FC).copy(alpha = 0.45f), Color.White)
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
                            listOf(
                                Color.White.copy(alpha = if (focused) 0.14f else 0.45f),
                                Color.Transparent,
                                Color(0xFFC084FC).copy(alpha = if (focused) 0.08f else 0.06f),
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        ),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (focused) 0.30f else 0.65f),
                        topLeft = Offset(size.width * 0.10f, 3.dp.toPx()),
                        size = Size(size.width * 0.80f, 3.5.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                    )
                }
                .border(width = if (focused || selected) 2.4.dp else 1.4.dp, brush = prismBorder, shape = cardShape),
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
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.40f), Color.Transparent, Color(0xFF7DD3FC).copy(alpha = 0.08f)),
                        ),
                    )
                }
                .border(
                    1.4.dp,
                    Brush.linearGradient(listOf(Color.White, Color(0xFF7DD3FC).copy(alpha = 0.55f), Color(0xFFC084FC).copy(alpha = 0.45f))),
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
                    Brush.horizontalGradient(listOf(Color(0xFF7DD3FC), Color.White, Color(0xFFC084FC))),
                    listBarShape,
                ),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
