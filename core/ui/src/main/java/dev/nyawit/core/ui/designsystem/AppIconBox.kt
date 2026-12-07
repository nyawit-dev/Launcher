package dev.nyawit.core.ui.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Renders an app's real icon/banner if loaded, or falls back to a styled initial monogram.
 */
@Composable
fun AppIconBadge(
    label: String,
    iconBitmap: Bitmap?,
    focused: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    forceMonogram: Boolean = false,
) {
    val spec = LocalThemeVisualSpec.current
    val badgeShape = if (spec.cornerDp <= 10) {
        RoundedCornerShape(spec.cornerDp.dp)
    } else {
        CircleShape
    }

    if (!forceMonogram && iconBitmap != null) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(minOf(spec.cornerDp, 14).dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = iconBitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(badgeShape)
                .background(
                    if (focused) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleLarge,
                color = if (focused) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
            )
        }
    }
}

/** Convenience loader wrapper for screens that display app icons by package & activity name. */
@Composable
fun rememberAppIcon(
    packageName: String,
    activityName: String,
    loadIcon: (suspend (String, String) -> Bitmap?)?,
): Bitmap? {
    val bitmap by produceState<Bitmap?>(initialValue = null, packageName, activityName, loadIcon) {
        value = loadIcon?.invoke(packageName, activityName)
    }
    return bitmap
}
