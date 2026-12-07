package dev.nyawit.core.ui.designsystem

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import dev.nyawit.core.ui.designsystem.styles.antariksa.AntariksaComponent
import dev.nyawit.core.ui.designsystem.styles.aqualiquid.AquaLiquidComponent
import dev.nyawit.core.ui.designsystem.styles.cinemanoir.CinemaNoirComponent
import dev.nyawit.core.ui.designsystem.styles.cloudpaper.CloudPaperComponent
import dev.nyawit.core.ui.designsystem.styles.comicdark.ComicDarkComponent
import dev.nyawit.core.ui.designsystem.styles.comiclight.ComicLightComponent
import dev.nyawit.core.ui.designsystem.styles.crystalprism.CrystalPrismComponent
import dev.nyawit.core.ui.designsystem.styles.cyberneon.CyberNeonComponent
import dev.nyawit.core.ui.designsystem.styles.frostedday.FrostedDayComponent
import dev.nyawit.core.ui.designsystem.styles.liquidglass.LiquidGlassComponent
import dev.nyawit.core.ui.designsystem.styles.mintbreeze.MintBreezeComponent
import dev.nyawit.core.ui.designsystem.styles.nordicslate.NordicSlateComponent
import dev.nyawit.core.ui.designsystem.styles.nordicsnow.NordicSnowComponent
import dev.nyawit.core.ui.designsystem.styles.obsidianslate.ObsidianSlateComponent
import dev.nyawit.core.ui.designsystem.styles.pitcholed.PitchOledComponent
import dev.nyawit.core.ui.designsystem.styles.retroarcade.RetroArcadeComponent
import dev.nyawit.core.ui.designsystem.styles.sawitestate.SawitEstateComponent
import dev.nyawit.core.ui.designsystem.styles.sunsetday.SunsetDayComponent
import dev.nyawit.core.ui.designsystem.styles.sunsetlounge.SunsetLoungeComponent
import dev.nyawit.core.ui.designsystem.styles.warmparchment.WarmParchmentComponent
import dev.nyawit.domain.appearance.ColorRoles
import dev.nyawit.domain.appearance.ThemeStyle

/**
 * Contract for a [ThemeStyle]'s dedicated UI components.
 * Each [ThemeStyle] provides its own standalone implementation so no two styles share the same
 * custom card, panel, backdrop, or list-focus component.
 */
@Immutable
interface ThemeStyleComponent {

    @Composable
    fun Backdrop(roles: ColorRoles, modifier: Modifier)

    @Composable
    fun TileSurface(
        focused: Boolean,
        selected: Boolean,
        roles: ColorRoles,
        shape: Shape?,
        modifier: Modifier,
        content: @Composable BoxScope.() -> Unit,
    )

    @Composable
    fun CarouselCard(
        focused: Boolean,
        selected: Boolean,
        roles: ColorRoles,
        modifier: Modifier,
        content: @Composable BoxScope.() -> Unit,
    )

    @Composable
    fun PanelSurface(
        roles: ColorRoles,
        modifier: Modifier,
        content: @Composable BoxScope.() -> Unit,
    )

    @Composable
    fun ListFocusBar(
        pressed: Boolean,
        roles: ColorRoles,
        modifier: Modifier,
        content: @Composable BoxScope.() -> Unit,
    )
}

val LocalThemeStyleComponent = staticCompositionLocalOf<ThemeStyleComponent> { ObsidianSlateComponent }

fun styleComponentOf(style: ThemeStyle): ThemeStyleComponent = when (style) {
    ThemeStyle.DEFAULT_DARK -> ObsidianSlateComponent
    ThemeStyle.DEFAULT_LIGHT -> CloudPaperComponent
    ThemeStyle.AMOLED_BLACK -> PitchOledComponent
    ThemeStyle.NORDIC_FROST -> NordicSlateComponent
    ThemeStyle.NORDIC_SNOW -> NordicSnowComponent
    ThemeStyle.GLASS_DARK -> LiquidGlassComponent
    ThemeStyle.GLASS_LIGHT -> FrostedDayComponent
    ThemeStyle.AQUA_LIQUID -> AquaLiquidComponent
    ThemeStyle.CRYSTAL_PRISM -> CrystalPrismComponent
    ThemeStyle.CINEMA_NOIR -> CinemaNoirComponent
    ThemeStyle.COMIC_DARK -> ComicDarkComponent
    ThemeStyle.COMIC_LIGHT -> ComicLightComponent
    ThemeStyle.CYBER_NEON -> CyberNeonComponent
    ThemeStyle.RETRO_ARCADE -> RetroArcadeComponent
    ThemeStyle.ANTARIKSA -> AntariksaComponent
    ThemeStyle.SAWIT_ESTATE -> SawitEstateComponent
    ThemeStyle.SUNSET_LOUNGE -> SunsetLoungeComponent
    ThemeStyle.WARM_PARCHMENT -> WarmParchmentComponent
    ThemeStyle.MINT_BREEZE -> MintBreezeComponent
    ThemeStyle.SUNSET_DAY -> SunsetDayComponent
}
