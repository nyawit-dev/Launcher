package dev.nyawit.core.ui.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.nyawit.domain.appearance.ColorRoles
import dev.nyawit.domain.appearance.ThemeAppearance
import dev.nyawit.domain.appearance.ThemeVisualSpec
import dev.nyawit.domain.appearance.colorRoles
import dev.nyawit.domain.appearance.visualSpecOf

/**
 * The launcher's colors by what they're for, for what Material's [ColorScheme] has no slot for
 * (the pressed focused fill, backdrop stops, card border). Null outside [NyawitTheme].
 */
val LocalColorRoles = staticCompositionLocalOf<ColorRoles?> { null }

/**
 * Tactile visual tokens (corners, borders, focus scale, patterns) for the active [ThemeAppearance].
 */
val LocalThemeVisualSpec = staticCompositionLocalOf { visualSpecOf(ThemeAppearance.Default.style) }

/** Active [ThemeStyle] provided by [NyawitTheme]. */
val LocalThemeStyle = staticCompositionLocalOf { ThemeAppearance.Default.style }

/** Convenience accessors for the active theme's extended tokens inside [NyawitTheme]. */
object NyawitThemeTokens {
    val roles: ColorRoles?
        @Composable
        @ReadOnlyComposable
        get() = LocalColorRoles.current

    val spec: ThemeVisualSpec
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeVisualSpec.current

    val component: ThemeStyleComponent
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeStyleComponent.current
}

/**
 * The app's theme: Material's components, colored by the launcher's own roles ([ColorRoles]),
 * paired with [ThemeVisualSpec], style-driven typography, and the active [ThemeStyle]'s
 * dedicated [ThemeStyleComponent].
 */
@Composable
fun NyawitTheme(
    appearance: ThemeAppearance = ThemeAppearance.Default,
    content: @Composable () -> Unit,
) {
    val roles = remember(appearance) { colorRoles(appearance) }
    val spec = remember(appearance.style) { visualSpecOf(appearance.style) }
    val component = remember(appearance.style) { styleComponentOf(appearance.style) }
    val colorScheme = remember(roles, appearance.isDark) { roles.toColorScheme(appearance.isDark) }
    val typography = remember(spec.typographyTone) { nyawitTypography(spec.typographyTone) }

    CompositionLocalProvider(
        LocalColorRoles provides roles,
        LocalThemeVisualSpec provides spec,
        LocalThemeStyle provides appearance.style,
        LocalThemeStyleComponent provides component,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}

private fun ColorRoles.toColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.withRoles(this)
}

private fun ColorScheme.withRoles(roles: ColorRoles): ColorScheme = copy(
    primary = roles.primary.toColor(),
    onPrimary = roles.onPrimary.toColor(),
    primaryContainer = roles.primaryContainer.toColor(),
    onPrimaryContainer = roles.onPrimaryContainer.toColor(),
    secondary = roles.onSurfaceVariant.toColor(),
    onSecondary = roles.surface.toColor(),
    secondaryContainer = roles.surfaceHighest.toColor(),
    onSecondaryContainer = roles.onSurface.toColor(),
    tertiary = roles.primary.toColor(),
    onTertiary = roles.onPrimary.toColor(),
    background = roles.screen.toColor(),
    onBackground = roles.onSurface.toColor(),
    surface = roles.surface.toColor(),
    onSurface = roles.onSurface.toColor(),
    surfaceVariant = roles.surfaceHigh.toColor(),
    onSurfaceVariant = roles.onSurfaceVariant.toColor(),
    surfaceTint = roles.primary.toColor(),
    inverseSurface = roles.inverseSurface.toColor(),
    inverseOnSurface = roles.inverseOnSurface.toColor(),
    error = roles.error.toColor(),
    onError = roles.onError.toColor(),
    errorContainer = roles.errorContainer.toColor(),
    onErrorContainer = roles.onErrorContainer.toColor(),
    outline = roles.outline.toColor(),
    outlineVariant = roles.outlineVariant.toColor(),
    scrim = Color.Black,
)

private fun Int.toColor(): Color = Color(this)
