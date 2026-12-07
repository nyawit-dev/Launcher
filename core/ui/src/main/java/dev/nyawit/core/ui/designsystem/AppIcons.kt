package dev.nyawit.core.ui.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Lightweight vector icons built in-code so `:core:ui` needs no icon-pack dependency. */
object AppIcons {

    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            // Magnifier circle
            moveTo(11f, 4f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11f, 18f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11f, 4f)
            close()
            // Handle
            moveTo(16.2f, 16.2f)
            lineTo(20.5f, 20.5f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            moveTo(12f, 8.5f)
            arcTo(3.5f, 3.5f, 0f, true, false, 12f, 15.5f)
            arcTo(3.5f, 3.5f, 0f, true, false, 12f, 8.5f)
            close()
            moveTo(12f, 3f); lineTo(12f, 5.2f)
            moveTo(12f, 18.8f); lineTo(12f, 21f)
            moveTo(3f, 12f); lineTo(5.2f, 12f)
            moveTo(18.8f, 12f); lineTo(21f, 12f)
            moveTo(5.6f, 5.6f); lineTo(7.2f, 7.2f)
            moveTo(16.8f, 16.8f); lineTo(18.4f, 18.4f)
            moveTo(18.4f, 5.6f); lineTo(16.8f, 7.2f)
            moveTo(7.2f, 16.8f); lineTo(5.6f, 18.4f)
        }
    }

    val Palette: ImageVector by lazy {
        strokeIcon("Palette") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, true, false, 20f, 15.5f)
            curveTo(20.5f, 14f, 19f, 13f, 17.5f, 13f)
            horizontalLineTo(15f)
            arcTo(2f, 2f, 0f, false, true, 13f, 11f)
            curveTo(13f, 9.5f, 14.5f, 9f, 15.5f, 8f)
            curveTo(16.8f, 6.7f, 15f, 3f, 12f, 3f)
            close()
        }
    }

    val Wallpaper: ImageVector by lazy {
        strokeIcon("Wallpaper") {
            moveTo(4f, 5f); horizontalLineTo(20f); verticalLineTo(19f); horizontalLineTo(4f); close()
            moveTo(4f, 15.5f); lineTo(9f, 11f); lineTo(13.5f, 15f); lineTo(16.5f, 12.5f); lineTo(20f, 16f)
            moveTo(8.5f, 9f); arcTo(1.2f, 1.2f, 0f, true, false, 8.5f, 9.1f)
        }
    }

    val EyeOff: ImageVector by lazy {
        strokeIcon("EyeOff") {
            moveTo(3f, 12f); curveTo(6f, 7f, 18f, 7f, 21f, 12f)
            moveTo(3f, 12f); curveTo(6f, 17f, 18f, 17f, 21f, 12f)
            moveTo(4f, 4f); lineTo(20f, 20f)
        }
    }

    val Power: ImageVector by lazy {
        strokeIcon("Power") {
            moveTo(12f, 3f); lineTo(12f, 11f)
            moveTo(7.2f, 5.8f)
            arcTo(7.5f, 7.5f, 0f, true, false, 16.8f, 5.8f)
        }
    }

    val Info: ImageVector by lazy {
        strokeIcon("Info") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, true, false, 12f, 21f)
            arcTo(9f, 9f, 0f, true, false, 12f, 3f)
            close()
            moveTo(12f, 11f); lineTo(12f, 16f)
            moveTo(12f, 8f); lineTo(12f, 8.2f)
        }
    }

    val Apps: ImageVector by lazy {
        strokeIcon("Apps") {
            moveTo(4f, 4f); horizontalLineTo(10f); verticalLineTo(10f); horizontalLineTo(4f); close()
            moveTo(14f, 4f); horizontalLineTo(20f); verticalLineTo(10f); horizontalLineTo(14f); close()
            moveTo(4f, 14f); horizontalLineTo(10f); verticalLineTo(20f); horizontalLineTo(4f); close()
            moveTo(14f, 14f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(14f); close()
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check") {
            moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19.5f, 6.5f)
        }
    }

    val Move: ImageVector by lazy {
        strokeIcon("Move") {
            moveTo(4f, 12f); lineTo(20f, 12f)
            moveTo(7.5f, 8.5f); lineTo(4f, 12f); lineTo(7.5f, 15.5f)
            moveTo(16.5f, 8.5f); lineTo(20f, 12f); lineTo(16.5f, 15.5f)
        }
    }

    val Edit: ImageVector by lazy {
        strokeIcon("Edit") {
            moveTo(4f, 20f); lineTo(8.5f, 19f); lineTo(19f, 8.5f); lineTo(15.5f, 5f); lineTo(5f, 15.5f); close()
        }
    }

    val Open: ImageVector by lazy {
        strokeIcon("Open") {
            moveTo(14f, 4f); horizontalLineTo(20f); verticalLineTo(10f)
            moveTo(20f, 4f); lineTo(11f, 13f)
            moveTo(18f, 13f); verticalLineTo(19f); horizontalLineTo(5f); verticalLineTo(6f); horizontalLineTo(11f)
        }
    }

    val ArrowBack: ImageVector by lazy {
        strokeIcon("ArrowBack") {
            moveTo(19f, 12f); lineTo(5f, 12f)
            moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
        }
    }

    val Account: ImageVector by lazy {
        strokeIcon("Account") {
            moveTo(12f, 4.5f)
            arcTo(3.5f, 3.5f, 0f, true, false, 12f, 11.5f)
            arcTo(3.5f, 3.5f, 0f, true, false, 12f, 4.5f)
            close()
            moveTo(5f, 19.5f)
            curveTo(5f, 15.8f, 8.2f, 14f, 12f, 14f)
            curveTo(15.8f, 14f, 19f, 15.8f, 19f, 19.5f)
        }
    }

    val Wifi: ImageVector by lazy {
        strokeIcon("Wifi") {
            moveTo(3f, 9f); curveTo(8f, 4.5f, 16f, 4.5f, 21f, 9f)
            moveTo(6.5f, 12.8f); curveTo(9.8f, 9.8f, 14.2f, 9.8f, 17.5f, 12.8f)
            moveTo(10f, 16.5f); curveTo(11.2f, 15.3f, 12.8f, 15.3f, 14f, 16.5f)
            moveTo(12f, 19.5f); lineTo(12f, 19.8f)
        }
    }

    val WifiOff: ImageVector by lazy {
        strokeIcon("WifiOff") {
            moveTo(3f, 9f); curveTo(6f, 6.2f, 9.5f, 5.2f, 13f, 5.6f)
            moveTo(17.5f, 7f); curveTo(18.8f, 7.6f, 20f, 8.3f, 21f, 9f)
            moveTo(6.5f, 12.8f); curveTo(8.5f, 11f, 11f, 10.4f, 13.5f, 10.8f)
            moveTo(10f, 16.5f); curveTo(11.2f, 15.3f, 12.8f, 15.3f, 14f, 16.5f)
            moveTo(4f, 4f); lineTo(20f, 20f)
        }
    }

    val Ethernet: ImageVector by lazy {
        strokeIcon("Ethernet") {
            moveTo(8f, 4f); horizontalLineTo(16f); verticalLineTo(10f); horizontalLineTo(8f); close()
            moveTo(12f, 10f); verticalLineTo(14f)
            moveTo(5f, 14f); horizontalLineTo(19f)
            moveTo(6f, 14f); verticalLineTo(20f)
            moveTo(12f, 14f); verticalLineTo(20f)
            moveTo(18f, 14f); verticalLineTo(20f)
        }
    }

    val Bluetooth: ImageVector by lazy {
        strokeIcon("Bluetooth") {
            moveTo(7f, 7f); lineTo(17f, 17f); lineTo(12f, 21f); verticalLineTo(3f); lineTo(17f, 7f); lineTo(7f, 17f)
        }
    }

    val TvInput: ImageVector by lazy {
        strokeIcon("TvInput") {
            moveTo(3f, 6f); horizontalLineTo(21f); verticalLineTo(17f); horizontalLineTo(3f); close()
            moveTo(8f, 20f); horizontalLineTo(16f)
        }
    }

    val Sliders: ImageVector by lazy {
        strokeIcon("Sliders") {
            moveTo(4f, 7f); horizontalLineTo(20f)
            moveTo(9f, 5f); verticalLineTo(9f)
            moveTo(4f, 12f); horizontalLineTo(20f)
            moveTo(15f, 10f); verticalLineTo(14f)
            moveTo(4f, 17f); horizontalLineTo(20f)
            moveTo(8f, 15f); verticalLineTo(19f)
        }
    }

    val Pin: ImageVector by lazy {
        strokeIcon("Pin") {
            moveTo(9f, 4f); horizontalLineTo(15f); lineTo(14f, 10f); lineTo(17f, 13f); horizontalLineTo(7f); lineTo(10f, 10f); close()
            moveTo(12f, 13f); verticalLineTo(20f)
        }
    }

    val Tag: ImageVector by lazy {
        strokeIcon("Tag") {
            moveTo(4f, 4f); horizontalLineTo(12f); lineTo(20f, 12f); lineTo(12f, 20f); lineTo(4f, 12f); close()
            moveTo(8.5f, 8.5f); lineTo(8.7f, 8.7f)
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("Trash") {
            moveTo(4f, 6f); horizontalLineTo(20f)
            moveTo(9f, 6f); verticalLineTo(4f); horizontalLineTo(15f); verticalLineTo(6f)
            moveTo(6f, 6f); lineTo(7f, 20f); horizontalLineTo(17f); lineTo(18f, 6f)
            moveTo(10f, 10f); verticalLineTo(16f)
            moveTo(14f, 10f); verticalLineTo(16f)
        }
    }

    val Sun: ImageVector by lazy {
        strokeIcon("Sun") {
            moveTo(12f, 8f); arcTo(4f, 4f, 0f, true, false, 12f, 16f); arcTo(4f, 4f, 0f, true, false, 12f, 8f); close()
            moveTo(12f, 3f); verticalLineTo(5f)
            moveTo(12f, 19f); verticalLineTo(21f)
            moveTo(3f, 12f); horizontalLineTo(5f)
            moveTo(19f, 12f); horizontalLineTo(21f)
        }
    }

    val Moon: ImageVector by lazy {
        strokeIcon("Moon") {
            moveTo(19f, 14.5f)
            arcTo(7.5f, 7.5f, 0f, true, true, 9.5f, 5f)
            arcTo(6f, 6f, 0f, false, false, 19f, 14.5f)
            close()
        }
    }

    private inline fun strokeIcon(
        name: String,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()
}
