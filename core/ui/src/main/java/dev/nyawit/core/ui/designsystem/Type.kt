package dev.nyawit.core.ui.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.nyawit.domain.appearance.TypographyTone

/**
 * Generates compact, crisp TV typography tuned to [tone] so menus, chips, and info bars
 * fit cleanly without truncation or cramping.
 */
fun nyawitTypography(tone: TypographyTone): Typography {
    val displayFamily = when (tone) {
        TypographyTone.MODERN, TypographyTone.BOLD_COMIC -> FontFamily.SansSerif
        TypographyTone.MONO_ARCADE -> FontFamily.Monospace
        TypographyTone.EDITORIAL_SERIF -> FontFamily.Serif
    }
    val bodyFamily = when (tone) {
        TypographyTone.MONO_ARCADE -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }
    val headlineWeight = when (tone) {
        TypographyTone.BOLD_COMIC -> FontWeight.ExtraBold
        TypographyTone.EDITORIAL_SERIF -> FontWeight.Medium
        else -> FontWeight.SemiBold
    }
    val titleWeight = when (tone) {
        TypographyTone.BOLD_COMIC -> FontWeight.Bold
        else -> FontWeight.SemiBold
    }
    val labelSpacing = when (tone) {
        TypographyTone.MONO_ARCADE -> 0.5.sp
        TypographyTone.BOLD_COMIC -> 0.25.sp
        else -> 0.1.sp
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headlineWeight,
            fontSize = 38.sp,
            lineHeight = 44.sp,
        ),
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headlineWeight,
            fontSize = 28.sp,
            lineHeight = 34.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headlineWeight,
            fontSize = 18.sp,
            lineHeight = 24.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = titleWeight,
            fontSize = 15.sp,
            lineHeight = 20.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = if (tone == TypographyTone.BOLD_COMIC) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = if (tone == TypographyTone.BOLD_COMIC) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = labelSpacing,
        ),
    )
}

/** Default typography for previews and fallbacks. */
val NyawitTypography = nyawitTypography(TypographyTone.MODERN)
