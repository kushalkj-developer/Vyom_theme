package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.launcher.theme.LocalPseudoOsConfig
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.PseudoOsAppearance
import com.example.launcher.theme.PseudoOsConfig
import com.example.launcher.theme.PseudoOsProfile
import com.example.launcher.theme.pseudoOsColorScheme
import com.example.launcher.theme.pseudoOsShapes
import com.example.launcher.theme.pseudoOsTokens

private fun buildJarvisColorScheme(palette: OrbPalette) = darkColorScheme(
    primary = palette.primary,
    onPrimary = VoidBlack,
    primaryContainer = palette.container,
    onPrimaryContainer = palette.accent,
    secondary = SecondaryDark,
    onSecondary = TextPrimary,
    secondaryContainer = MutedDark,
    onSecondaryContainer = TextBody,
    tertiary = palette.accent,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = MutedDark,
    onSurfaceVariant = TextMuted,
    outline = palette.borderSoft,
    outlineVariant = BorderSubtle,
    error = DestructiveRed,
    onError = TextPrimary,
)

private val JarvisShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VoiceOrbTheme(
    orbThemeMode: OrbThemeMode = OrbThemeMode.AMBER_MK2,
    alertOverride: Boolean = false,
    content: @Composable () -> Unit,
) {
    val activePalette = remember(orbThemeMode, alertOverride) {
        if (alertOverride) CrimsonLockdownPalette else orbThemeMode.toPalette()
    }
    val colorScheme = remember(activePalette) { buildJarvisColorScheme(activePalette) }
    val defaultTokens = remember {
        pseudoOsTokens(profile = PseudoOsProfile.VYOM_DEFAULT, darkTheme = true)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            val window = activity?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    CompositionLocalProvider(
        LocalOrbPalette provides activePalette,
        LocalPseudoOsTokens provides defaultTokens,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JarvisTypography,
            shapes = JarvisShapes,
            content = content,
        )
    }
}

@Composable
fun PseudoOsTheme(
    pseudoOsConfig: PseudoOsConfig,
    orbThemeMode: OrbThemeMode = OrbThemeMode.AMBER_MK2,
    alertOverride: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = remember(pseudoOsConfig.profile, pseudoOsConfig.appearance, systemDark) {
        if (pseudoOsConfig.profile == PseudoOsProfile.VYOM_DEFAULT) {
            true
        } else {
            when (pseudoOsConfig.appearance) {
                PseudoOsAppearance.SYSTEM -> systemDark
                PseudoOsAppearance.LIGHT -> false
                PseudoOsAppearance.DARK -> true
            }
        }
    }

    val activePalette = remember(orbThemeMode, alertOverride) {
        if (alertOverride) CrimsonLockdownPalette else orbThemeMode.toPalette()
    }
    val tokens = remember(pseudoOsConfig.profile, darkTheme) {
        pseudoOsTokens(profile = pseudoOsConfig.profile, darkTheme = darkTheme)
    }
    val colorScheme = remember(pseudoOsConfig.profile, darkTheme, activePalette) {
        pseudoOsColorScheme(
            profile = pseudoOsConfig.profile,
            darkTheme = darkTheme,
            orbPalette = activePalette,
        )
    }
    val shapes = remember(pseudoOsConfig.profile) {
        pseudoOsShapes(pseudoOsConfig.profile)
    }
    val typography = remember(pseudoOsConfig.profile) {
        pseudoOsTypography(pseudoOsConfig.profile)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            val window = activity?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = tokens.lightSystemBars
            controller.isAppearanceLightNavigationBars = tokens.lightSystemBars
        }
    }

    CompositionLocalProvider(
        LocalOrbPalette provides activePalette,
        LocalPseudoOsTokens provides tokens,
        LocalPseudoOsConfig provides pseudoOsConfig,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
