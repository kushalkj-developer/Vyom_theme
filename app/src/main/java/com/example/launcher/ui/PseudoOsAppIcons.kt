package com.example.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsConfig
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsProfile

enum class PseudoOsGlyphKind(val icon: ImageVector, val label: String) {
    PHONE(Icons.Rounded.Call, "Phone"),
    MESSAGES(Icons.Rounded.Message, "Messages"),
    GALLERY(Icons.Rounded.PhotoLibrary, "Gallery"),
    CAMERA(Icons.Rounded.CameraAlt, "Camera"),
    CLOCK(Icons.Rounded.Schedule, "Clock"),
    CALCULATOR(Icons.Rounded.Calculate, "Calc"),
    WEATHER(Icons.Rounded.WbSunny, "Weather"),
    THEMES(Icons.Rounded.Palette, "Themes"),
    WIDGETS(Icons.Rounded.Widgets, "Widgets"),
    LOCK(Icons.Rounded.Lock, "Lock"),
    AOD(Icons.Rounded.NightsStay, "AOD"),
    CHARGING(Icons.Rounded.BatteryChargingFull, "Charge"),
    POWER(Icons.Rounded.PowerSettingsNew, "Power"),
    CONTROLS(Icons.Rounded.Settings, "Controls"),
    DRAWER(Icons.Rounded.Apps, "Drawer"),
}

private data class IconPalettePair(
    val start: Color,
    val end: Color,
    val glyph: Color = Color.White,
)

private fun customPaletteFor(kind: PseudoOsGlyphKind): IconPalettePair = when (kind) {
    PseudoOsGlyphKind.PHONE -> IconPalettePair(Color(0xFF1DB954), Color(0xFF0E7F4D))
    PseudoOsGlyphKind.MESSAGES -> IconPalettePair(Color(0xFF387AFF), Color(0xFF1C5FD6))
    PseudoOsGlyphKind.GALLERY -> IconPalettePair(Color(0xFFFF6E75), Color(0xFF8B5CF6))
    PseudoOsGlyphKind.CAMERA -> IconPalettePair(Color(0xFF3F4654), Color(0xFF181C24))
    PseudoOsGlyphKind.CLOCK -> IconPalettePair(Color(0xFF5B3FCB), Color(0xFF2F6FE0))
    PseudoOsGlyphKind.CALCULATOR -> IconPalettePair(Color(0xFFFF9800), Color(0xFFE65100))
    PseudoOsGlyphKind.WEATHER -> IconPalettePair(Color(0xFF38BDF8), Color(0xFF0284C7))
    PseudoOsGlyphKind.THEMES -> IconPalettePair(Color(0xFF7C3AED), Color(0xFFEC4899))
    PseudoOsGlyphKind.WIDGETS -> IconPalettePair(Color(0xFF14B8A6), Color(0xFF0F766E))
    PseudoOsGlyphKind.LOCK -> IconPalettePair(Color(0xFF475569), Color(0xFF1E293B))
    PseudoOsGlyphKind.AOD -> IconPalettePair(Color(0xFF312E81), Color(0xFF0F172A))
    PseudoOsGlyphKind.CHARGING -> IconPalettePair(Color(0xFF10B981), Color(0xFF047857))
    PseudoOsGlyphKind.POWER -> IconPalettePair(Color(0xFFEF4444), Color(0xFF991B1B))
    PseudoOsGlyphKind.CONTROLS -> IconPalettePair(Color(0xFF2F6FE0), Color(0xFF18284A))
    PseudoOsGlyphKind.DRAWER -> IconPalettePair(Color(0xFF1C5FD6), Color(0xFF5B3FCB))
}

/**
 * Original custom-styled icon badges rendered dynamically per active OS theme.
 * Respects both enableIconMasking (OS shape vs clean rounded square)
 * and enableThemedIconTint (monochrome tint).
 */
@Composable
fun PseudoOsStyledAppIcon(
    kind: PseudoOsGlyphKind,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val config = LocalPseudoOsConfig.current
    val shape = if (config.enableIconMasking) tokens.iconShape else RoundedCornerShape(14.dp)
    val base = customPaletteFor(kind)
    val isNothing = tokens.profile == PseudoOsProfile.NOTHING_OS
    val isMonochrome = config.enableThemedIconTint || isNothing

    val bgBrush = when {
        isNothing -> {
            val fill = if (tokens.isDark) Color(0xFF141414) else Color(0xFFFFFFFF)
            Brush.linearGradient(listOf(fill, fill))
        }
        isMonochrome -> {
            val container = MaterialTheme.colorScheme.primaryContainer
            Brush.linearGradient(listOf(container, container))
        }
        tokens.profile == PseudoOsProfile.ONE_UI -> {
            // Soft diagonal gradient + subtle inner specular highlight
            Brush.linearGradient(listOf(base.start, base.end))
        }
        tokens.profile == PseudoOsProfile.HYPER_OS || tokens.profile == PseudoOsProfile.HYPER_OS_GLOBAL -> {
            // Cool frosted top-to-bottom sheen
            Brush.verticalGradient(listOf(base.start.copy(alpha = 0.94f), base.end))
        }
        tokens.profile == PseudoOsProfile.COLOR_OS || tokens.profile == PseudoOsProfile.OXYGEN_OS -> {
            // Luminous airy gradient
            Brush.linearGradient(listOf(base.start.copy(alpha = 0.88f), base.end))
        }
        tokens.profile == PseudoOsProfile.PIXEL || tokens.profile == PseudoOsProfile.PIXEL_18 || tokens.profile == PseudoOsProfile.PIXEL_OS -> {
            // Tonal soft Material You badge
            val tinted = MaterialTheme.colorScheme.primaryContainer
            Brush.linearGradient(listOf(tinted, base.start.copy(alpha = 0.35f)))
        }
        else -> Brush.linearGradient(listOf(base.start, base.end))
    }

    val glyphTint = when {
        isNothing -> if (kind == PseudoOsGlyphKind.POWER || kind == PseudoOsGlyphKind.CAMERA) {
            OneOsRepoTokens.BlockLight
        } else if (tokens.isDark) {
            Color.White
        } else {
            Color(0xFF111111)
        }
        isMonochrome -> MaterialTheme.colorScheme.onPrimaryContainer
        tokens.profile == PseudoOsProfile.PIXEL || tokens.profile == PseudoOsProfile.PIXEL_18 || tokens.profile == PseudoOsProfile.PIXEL_OS ->
            MaterialTheme.colorScheme.onPrimaryContainer
        else -> base.glyph
    }

    val border = when {
        isNothing -> BorderStroke(1.dp, if (tokens.isDark) Color(0xFF3A3A3A) else Color(0xFFD4D4CE))
        tokens.profile == PseudoOsProfile.HYPER_OS || tokens.profile == PseudoOsProfile.HYPER_OS_GLOBAL ->
            BorderStroke(0.75.dp, Color.White.copy(alpha = 0.28f))
        isMonochrome -> BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline)
        else -> null
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bgBrush)
            .let { if (border != null) it.border(border, shape) else it },
        contentAlignment = Alignment.Center,
    ) {
        // Subtle OS signature finish (dot matrix for Nothing, glossy top sheen for One UI/HyperOS)
        Canvas(modifier = Modifier.fillMaxSize()) {
            when {
                isNothing -> {
                    val step = this.size.minDimension / 5f
                    val dotColor = if (tokens.isDark) Color(0x20FFFFFF) else Color(0x16000000)
                    var y = step / 2f
                    while (y < this.size.height) {
                        var x = step / 2f
                        while (x < this.size.width) {
                            drawCircle(dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                    if (kind in listOf(PseudoOsGlyphKind.CLOCK, PseudoOsGlyphKind.PHONE, PseudoOsGlyphKind.CHARGING)) {
                        drawCircle(
                            color = OneOsRepoTokens.BlockLight,
                            radius = 2.6.dp.toPx(),
                            center = Offset(this.size.width * 0.78f, this.size.height * 0.22f),
                        )
                    }
                }
                !isMonochrome && (
                    tokens.profile == PseudoOsProfile.ONE_UI ||
                        tokens.profile == PseudoOsProfile.HYPER_OS ||
                        tokens.profile == PseudoOsProfile.HYPER_OS_GLOBAL ||
                        tokens.profile == PseudoOsProfile.COLOR_OS
                    ) -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                            center = Offset(this.size.width * 0.28f, this.size.height * 0.18f),
                            radius = this.size.minDimension * 0.65f,
                        ),
                        radius = this.size.minDimension * 0.65f,
                        center = Offset(this.size.width * 0.28f, this.size.height * 0.18f),
                    )
                }
            }
        }

        Icon(
            imageVector = kind.icon,
            contentDescription = kind.label,
            tint = glyphTint,
            modifier = Modifier.size(size * 0.48f),
        )
    }
}
