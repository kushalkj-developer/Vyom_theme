package com.example.launcher.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberMk2Palette
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardDark
import com.example.ui.theme.DestructiveRed
import com.example.ui.theme.MutedDark
import com.example.ui.theme.OrbPalette
import com.example.ui.theme.SecondaryDark
import com.example.ui.theme.TextBody
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBlack

/**
 * Exact base tokens sourced from the cloned OneOS repo:
 * - app-android/app/src/full/res/values/colors.xml & values-night/colors.xml
 * - app-android/app/src/full/res/values/colors_surfaces.xml & values-night/colors_surfaces.xml
 * - app-android/app/src/full/res/values/colors_preboot.xml & values-night/colors_preboot.xml
 * - app-android/app/src/full/res/values/colors_systems.xml & values-night/colors_systems.xml
 * - app-android/app/src/full/res/values/colors_home.xml & values-night/colors_home.xml
 * - app-android/app/src/full/res/values/dimens.xml
 */
object OneOsRepoTokens {
    val Blue = Color(0xFF1C5FD6)          // oneos_blue / oneos_primary (light)
    val BlueDark = Color(0xFF2F6FE0)      // oneos_primary (dark)
    val BlueTextDark = Color(0xFF6E9BFF)  // oneos_primary_text (dark)
    val BlueOnBlack = Color(0xFF8FB4FF)   // oneos_blue_on_black
    val PrebootPrimary = Color(0xFF387AFF)
    val Purple = Color(0xFF5B3FCB)        // oneos_purple
    val PurpleDark = Color(0xFFA592F5)    // oneos_purple_text (dark)
    val PageLight = Color(0xFFF6F6F6)     // oneos_page_background (light)
    val PageDark = Color(0xFF000000)      // oneos_page_background (dark)
    val PrebootDark = Color(0xFF010102)   // preboot_page (dark)
    val CardLight = Color(0xFFFFFFFF)     // preboot_card (light)
    val CardDark = Color(0xFF17171A)      // preboot_card / catalog_card_bg (dark)
    val TileLight = Color(0xFFF2F5FB)     // oneos_tile_bg (light)
    val TileDark = Color(0xFF23272F)      // oneos_tile_bg (dark)
    val CheckSurfaceLight = Color(0xFFEBEBED)
    val CheckSurfaceDark = Color(0xFF2E2E30)
    val RingTrackLight = Color(0xFFE3E6EE)
    val RingTrackDark = Color(0xFF2C313A)
    val TextSecondaryLight = Color(0xFF5E5E5E)
    val TextSecondaryDark = Color(0xFFA6A6A6)
    val SecondaryBtnLight = Color(0xFFEBEBEB)
    val SecondaryBtnDark = Color(0xFF333333)
    val OkLight = Color(0xFF0E7F4D)
    val OkDark = Color(0xFF4CC3A0)
    val OkRingLight = Color(0xFFE6F4EC)
    val OkRingDark = Color(0xFF173526)
    val WarnLight = Color(0xFFB4460F)
    val WarnDark = Color(0xFFF0B060)
    val WarnTileLight = Color(0xFFFDF0E8)
    val WarnTileDark = Color(0xFF33261E)
    val BlockLight = Color(0xFFC42B22)
    val BlockDark = Color(0xFFFF6B63)
    val BlockTileLight = Color(0xFFFCECEB)
    val BlockTileDark = Color(0xFF382222)
    val Sys0TileLight = Color(0xFFEEE9FB)
    val Sys0TileDark = Color(0xFF2A2442)
    val Sys1TileLight = Color(0xFFE5F3EF)
    val Sys1FillLight = Color(0xFF0B7A5C)
    val Sys1TileDark = Color(0xFF19302A)
    val Sys2TileLight = Color(0xFFFBEFE0)
    val Sys2FillLight = Color(0xFFA35A00)
    val Sys2TileDark = Color(0xFF352A1C)
    val SplashText = Color(0xFFFAFAFA)
    val SplashSecondary = Color(0xFFB3B3B3)
    val CardOutlineDark = Color(0x33FFFFFF) // catalog_card_bg stroke
}

private fun vyomColorScheme(orbPalette: OrbPalette): ColorScheme = darkColorScheme(
    primary = orbPalette.primary,
    onPrimary = VoidBlack,
    primaryContainer = orbPalette.container,
    onPrimaryContainer = orbPalette.accent,
    secondary = SecondaryDark,
    onSecondary = TextPrimary,
    secondaryContainer = MutedDark,
    onSecondaryContainer = TextBody,
    tertiary = orbPalette.accent,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = MutedDark,
    onSurfaceVariant = TextMuted,
    outline = orbPalette.borderSoft,
    outlineVariant = BorderSubtle,
    error = DestructiveRed,
    onError = TextPrimary,
)

private fun repoScheme(
    darkTheme: Boolean,
    primaryLight: Color = OneOsRepoTokens.Blue,
    primaryDark: Color = OneOsRepoTokens.BlueDark,
    containerLight: Color = Color(0xFFE4ECFB),
    containerDark: Color = Color(0xFF18284A),
    onContainerDark: Color = OneOsRepoTokens.BlueTextDark,
    secondaryLight: Color = OneOsRepoTokens.Purple,
    secondaryDark: Color = OneOsRepoTokens.PurpleDark,
    tertiaryLight: Color = OneOsRepoTokens.Sys1FillLight,
    tertiaryDark: Color = OneOsRepoTokens.OkDark,
): ColorScheme = if (darkTheme) {
    darkColorScheme(
        primary = primaryDark,
        onPrimary = Color.White,
        primaryContainer = containerDark,
        onPrimaryContainer = onContainerDark,
        secondary = secondaryDark,
        onSecondary = OneOsRepoTokens.PrebootDark,
        secondaryContainer = OneOsRepoTokens.Sys0TileDark,
        onSecondaryContainer = secondaryDark,
        tertiary = tertiaryDark,
        onTertiary = OneOsRepoTokens.PrebootDark,
        background = OneOsRepoTokens.PageDark,
        onBackground = OneOsRepoTokens.SplashText,
        surface = OneOsRepoTokens.CardDark,
        onSurface = OneOsRepoTokens.SplashText,
        surfaceVariant = OneOsRepoTokens.TileDark,
        onSurfaceVariant = OneOsRepoTokens.TextSecondaryDark,
        outline = OneOsRepoTokens.RingTrackDark,
        outlineVariant = OneOsRepoTokens.CheckSurfaceDark,
        error = OneOsRepoTokens.BlockDark,
        errorContainer = OneOsRepoTokens.BlockTileDark,
        onError = OneOsRepoTokens.PrebootDark,
    )
} else {
    lightColorScheme(
        primary = primaryLight,
        onPrimary = Color.White,
        primaryContainer = containerLight,
        onPrimaryContainer = primaryLight,
        secondary = secondaryLight,
        onSecondary = Color.White,
        secondaryContainer = OneOsRepoTokens.Sys0TileLight,
        onSecondaryContainer = secondaryLight,
        tertiary = tertiaryLight,
        onTertiary = Color.White,
        background = OneOsRepoTokens.PageLight,
        onBackground = Color(0xFF1A1A1A),
        surface = OneOsRepoTokens.CardLight,
        onSurface = Color(0xFF1A1A1A),
        surfaceVariant = OneOsRepoTokens.TileLight,
        onSurfaceVariant = OneOsRepoTokens.TextSecondaryLight,
        outline = OneOsRepoTokens.RingTrackLight,
        outlineVariant = OneOsRepoTokens.CheckSurfaceLight,
        error = OneOsRepoTokens.BlockLight,
        errorContainer = OneOsRepoTokens.BlockTileLight,
        onError = Color.White,
    )
}

fun iconShapeFor(mask: PseudoOsIconMask): Shape = when (mask) {
    PseudoOsIconMask.CIRCLE -> CircleShape
    PseudoOsIconMask.SQUIRCLE -> RoundedCornerShape(percent = 34)
    PseudoOsIconMask.ROUNDED_SQUARE -> RoundedCornerShape(percent = 26)
    PseudoOsIconMask.PEBBLE -> RoundedCornerShape(percent = 40)
    PseudoOsIconMask.DEFAULT -> RoundedCornerShape(percent = 22)
}

fun pseudoOsColorScheme(
    profile: PseudoOsProfile,
    darkTheme: Boolean,
    orbPalette: OrbPalette = AmberMk2Palette,
): ColorScheme = when (profile) {
    PseudoOsProfile.VYOM_DEFAULT -> vyomColorScheme(orbPalette)
    // OneOS exact base palette (colors.xml / colors_systems.xml) + subtle family accent mapping from repo's sys0/sys1/sys2 tokens
    PseudoOsProfile.ONE_UI -> repoScheme(darkTheme)
    PseudoOsProfile.HYPER_OS, PseudoOsProfile.HYPER_OS_GLOBAL -> repoScheme(
        darkTheme = darkTheme,
        primaryLight = OneOsRepoTokens.PrebootPrimary,
        primaryDark = OneOsRepoTokens.BlueDark,
    )
    PseudoOsProfile.COLOR_OS, PseudoOsProfile.OXYGEN_OS, PseudoOsProfile.LINEAGE_OS -> repoScheme(
        darkTheme = darkTheme,
        primaryLight = OneOsRepoTokens.Sys1FillLight,
        primaryDark = OneOsRepoTokens.OkDark,
        containerLight = OneOsRepoTokens.Sys1TileLight,
        containerDark = OneOsRepoTokens.Sys1TileDark,
        onContainerDark = OneOsRepoTokens.OkDark,
    )
    PseudoOsProfile.ORIGIN_OS -> repoScheme(
        darkTheme = darkTheme,
        primaryLight = OneOsRepoTokens.Purple,
        primaryDark = OneOsRepoTokens.PurpleDark,
        containerLight = OneOsRepoTokens.Sys0TileLight,
        containerDark = OneOsRepoTokens.Sys0TileDark,
        onContainerDark = OneOsRepoTokens.PurpleDark,
    )
    PseudoOsProfile.NOTHING_OS -> repoScheme(
        darkTheme = darkTheme,
        primaryLight = OneOsRepoTokens.BlockLight,
        primaryDark = OneOsRepoTokens.BlockDark,
        containerLight = OneOsRepoTokens.BlockTileLight,
        containerDark = OneOsRepoTokens.BlockTileDark,
        onContainerDark = OneOsRepoTokens.BlockDark,
    )
    PseudoOsProfile.PIXEL, PseudoOsProfile.PIXEL_18, PseudoOsProfile.PIXEL_OS, PseudoOsProfile.ANDROID_18 -> repoScheme(
        darkTheme = darkTheme,
        primaryLight = OneOsRepoTokens.Sys2FillLight,
        primaryDark = OneOsRepoTokens.WarnDark,
        containerLight = OneOsRepoTokens.Sys2TileLight,
        containerDark = OneOsRepoTokens.Sys2TileDark,
        onContainerDark = OneOsRepoTokens.WarnDark,
    )
    PseudoOsProfile.HELLO_UI, PseudoOsProfile.EVOLUTION_X, PseudoOsProfile.INFINITY_X -> repoScheme(
        darkTheme = darkTheme,
        primaryLight = OneOsRepoTokens.Purple,
        primaryDark = OneOsRepoTokens.BlueTextDark,
        containerLight = OneOsRepoTokens.Sys0TileLight,
        containerDark = OneOsRepoTokens.Sys0TileDark,
        onContainerDark = OneOsRepoTokens.BlueTextDark,
    )
}

/** Exact corner radii from OneOS dimens.xml (26dp card, 16dp tile, 26dp button, 28dp catalog card). */
fun pseudoOsShapes(profile: PseudoOsProfile): Shapes = when (profile) {
    PseudoOsProfile.VYOM_DEFAULT -> Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )
    else -> Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(26.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )
}

fun pseudoOsTokens(
    profile: PseudoOsProfile,
    darkTheme: Boolean,
): PseudoOsTokens {
    val isDark = if (profile == PseudoOsProfile.VYOM_DEFAULT) true else darkTheme
    val lightBars = !isDark

    val mask = when (profile) {
        PseudoOsProfile.ONE_UI -> PseudoOsIconMask.SQUIRCLE
        PseudoOsProfile.HYPER_OS, PseudoOsProfile.HYPER_OS_GLOBAL -> PseudoOsIconMask.ROUNDED_SQUARE
        PseudoOsProfile.COLOR_OS, PseudoOsProfile.OXYGEN_OS, PseudoOsProfile.ORIGIN_OS -> PseudoOsIconMask.PEBBLE
        PseudoOsProfile.NOTHING_OS, PseudoOsProfile.PIXEL, PseudoOsProfile.PIXEL_18,
        PseudoOsProfile.PIXEL_OS, PseudoOsProfile.HELLO_UI, PseudoOsProfile.LINEAGE_OS,
        PseudoOsProfile.EVOLUTION_X, PseudoOsProfile.INFINITY_X, PseudoOsProfile.ANDROID_18 -> PseudoOsIconMask.CIRCLE
        PseudoOsProfile.VYOM_DEFAULT -> PseudoOsIconMask.DEFAULT
    }

    val controlStyle = when (profile) {
        PseudoOsProfile.VYOM_DEFAULT -> PseudoOsControlStyle.VYOM_DECK
        PseudoOsProfile.ONE_UI -> PseudoOsControlStyle.ONE_UI_SPLIT
        PseudoOsProfile.HYPER_OS, PseudoOsProfile.HYPER_OS_GLOBAL -> PseudoOsControlStyle.HYPER_OS_CENTER
        PseudoOsProfile.COLOR_OS, PseudoOsProfile.OXYGEN_OS, PseudoOsProfile.ORIGIN_OS -> PseudoOsControlStyle.COLOR_OS_CARDS
        PseudoOsProfile.NOTHING_OS -> PseudoOsControlStyle.NOTHING_DOT_TILES
        else -> PseudoOsControlStyle.PIXEL_PILLS
    }

    val drawerStyle = when (profile) {
        PseudoOsProfile.VYOM_DEFAULT -> PseudoOsDrawerStyle.VYOM_DEFAULT
        PseudoOsProfile.ONE_UI -> PseudoOsDrawerStyle.ONE_UI_PAGED
        PseudoOsProfile.HYPER_OS, PseudoOsProfile.HYPER_OS_GLOBAL -> PseudoOsDrawerStyle.HYPER_OS_VERTICAL
        PseudoOsProfile.COLOR_OS, PseudoOsProfile.OXYGEN_OS, PseudoOsProfile.ORIGIN_OS -> PseudoOsDrawerStyle.COLOR_OS_CATEGORIES
        PseudoOsProfile.NOTHING_OS -> PseudoOsDrawerStyle.NOTHING_MINIMAL
        else -> PseudoOsDrawerStyle.PIXEL_ALL_APPS
    }

    val motionStyle = when (profile) {
        PseudoOsProfile.VYOM_DEFAULT -> PseudoOsMotionStyle.VYOM_TACTILE
        PseudoOsProfile.ONE_UI -> PseudoOsMotionStyle.ONE_UI_SETTLE
        PseudoOsProfile.HYPER_OS, PseudoOsProfile.HYPER_OS_GLOBAL -> PseudoOsMotionStyle.HYPER_OS_SPRING
        PseudoOsProfile.COLOR_OS, PseudoOsProfile.OXYGEN_OS, PseudoOsProfile.ORIGIN_OS -> PseudoOsMotionStyle.COLOR_OS_FLUID
        PseudoOsProfile.NOTHING_OS -> PseudoOsMotionStyle.NOTHING_CRISP
        else -> PseudoOsMotionStyle.PIXEL_EXPRESSIVE
    }

    return PseudoOsTokens(
        profile = profile,
        isDark = isDark,
        lightSystemBars = lightBars,
        cardShape = RoundedCornerShape(if (profile == PseudoOsProfile.VYOM_DEFAULT) 16.dp else 26.dp),
        tileShape = RoundedCornerShape(16.dp),
        chipShape = RoundedCornerShape(12.dp),
        buttonShape = RoundedCornerShape(26.dp),
        sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dockShape = RoundedCornerShape(28.dp),
        iconShape = iconShapeFor(mask),
        iconMask = mask,
        cardRadiusDp = if (profile == PseudoOsProfile.VYOM_DEFAULT) 16.dp else 26.dp,
        cardPaddingDp = 18.dp,
        cardGapDp = 12.dp,
        screenGutterDp = 24.dp,
        buttonHeightDp = 52.dp,
        cardBorderWidthDp = if (isDark) 1.dp else 0.dp,
        cardBorderColor = if (isDark) OneOsRepoTokens.CardOutlineDark else Color.Transparent,
        tileBg = if (isDark) OneOsRepoTokens.TileDark else OneOsRepoTokens.TileLight,
        dockBg = if (isDark) OneOsRepoTokens.CardDark.copy(alpha = 0.84f) else OneOsRepoTokens.CardLight.copy(alpha = 0.88f),
        dockBorder = if (isDark) OneOsRepoTokens.CardOutlineDark else Color(0x14000000),
        statusBarBg = Color.Transparent,
        navPillColor = if (isDark) Color(0xCCFFFFFF) else Color(0xAA1A1A1A),
        secondaryButtonBg = if (isDark) OneOsRepoTokens.SecondaryBtnDark else OneOsRepoTokens.SecondaryBtnLight,
        scrimColor = if (isDark) Color(0xC2010102) else Color(0x66000000),
        glassSurface = if (isDark) OneOsRepoTokens.CardDark.copy(alpha = 0.90f) else OneOsRepoTokens.CardLight.copy(alpha = 0.92f),
        okText = if (isDark) OneOsRepoTokens.OkDark else OneOsRepoTokens.OkLight,
        warnText = if (isDark) OneOsRepoTokens.WarnDark else OneOsRepoTokens.WarnLight,
        blockText = if (isDark) OneOsRepoTokens.BlockDark else OneOsRepoTokens.BlockLight,
        okBg = if (isDark) OneOsRepoTokens.OkRingDark else OneOsRepoTokens.OkRingLight,
        warnBg = if (isDark) OneOsRepoTokens.WarnTileDark else OneOsRepoTokens.WarnTileLight,
        blockBg = if (isDark) OneOsRepoTokens.BlockTileDark else OneOsRepoTokens.BlockTileLight,
        controlStyle = controlStyle,
        drawerStyle = drawerStyle,
        motionStyle = motionStyle,
        animationDurationMs = if (profile == PseudoOsProfile.NOTHING_OS) 220 else 300,
        springDampingRatio = 0.82f,
        springStiffness = if (profile == PseudoOsProfile.NOTHING_OS) 460f else 350f,
        wallpaper = PseudoOsWallpaperSpec(
            baseStart = if (isDark) OneOsRepoTokens.PrebootDark else OneOsRepoTokens.PageLight,
            baseMiddle = if (isDark) OneOsRepoTokens.CardDark else OneOsRepoTokens.TileLight,
            baseEnd = if (isDark) OneOsRepoTokens.PageDark else OneOsRepoTokens.PageLight,
            orbPrimary = OneOsRepoTokens.Blue,
            orbSecondary = OneOsRepoTokens.Purple,
            accentLine = OneOsRepoTokens.CardOutlineDark,
            isLight = !isDark,
        ),
        useDotMatrixOverlay = profile == PseudoOsProfile.NOTHING_OS,
        usePillDynamicArea = profile.supportsDynamicIsland,
        useEdgeSidebar = profile.supportsEdgePanel,
        hapticStrength = 0.9f,
    )
}
