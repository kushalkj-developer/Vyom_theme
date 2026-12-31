package com.example.launcher.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsProfile
import com.example.launcher.theme.PseudoOsTokens

/**
 * Renders the ACTUAL OS artwork from the cloned OneOS repo
 * (app-android/app/src/full/res/drawable-nodpi/os_*).
 * Supports real Android 12+ RenderEffect backdrop blur behind overlays
 * (with subtle scale compensation so blurred edges never show white/black borders).
 */
@Composable
fun PseudoOsWallpaper(
    modifier: Modifier = Modifier,
    tokens: PseudoOsTokens = LocalPseudoOsTokens.current,
    dimAlpha: Float = 0f,
    blurRadius: Dp = 0.dp,
    enableDotMatrix: Boolean = tokens.useDotMatrixOverlay,
) {
    val canHardwareBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.dp
    val zoomScale = if (blurRadius > 0.dp) 1.08f else 1f
    val blurModifier = if (canHardwareBlur) {
        Modifier.blur(radius = blurRadius, edgeTreatment = BlurredEdgeTreatment.Rectangle)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (tokens.isDark) OneOsRepoTokens.PrebootDark else OneOsRepoTokens.PageLight),
    ) {
        if (tokens.profile == PseudoOsProfile.NOTHING_OS) {
            // Nothing OS keeps a stark monochrome canvas tinted subtly by the artwork
            Image(
                painter = painterResource(id = tokens.profile.artworkRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                    }
                    .then(blurModifier),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (tokens.isDark) Color(0xCC0A0A0A) else Color(0xCCF2F2EE)),
            )
        } else if (tokens.profile != PseudoOsProfile.VYOM_DEFAULT) {
            Image(
                painter = painterResource(id = tokens.profile.artworkRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                    }
                    .then(blurModifier),
            )
            // Readability wash tuned so icons, clock widgets & status bar stay crisp over every artwork
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to (if (tokens.isDark) Color(0x88010102) else Color(0x48F6F6F6)),
                                0.45f to (if (tokens.isDark) Color(0x40010102) else Color(0x22F6F6F6)),
                                1.0f to (if (tokens.isDark) Color(0xB0000000) else Color(0x5CF6F6F6)),
                            ),
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OneOsRepoTokens.PrebootDark),
            )
        }

        if (enableDotMatrix) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 16.dp.toPx()
                val r = 1.dp.toPx()
                val dot = if (tokens.isDark) Color(0x26FFFFFF) else Color(0x1E000000)
                var y = step / 2f
                while (y < size.height) {
                    var x = step / 2f
                    while (x < size.width) {
                        drawCircle(color = dot, radius = r, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
        }

        // Graceful fallback scrim for API 24-30 when blur is requested
        val effectiveDim = if (!canHardwareBlur && blurRadius > 0.dp) {
            dimAlpha.coerceAtLeast(0.45f)
        } else {
            dimAlpha
        }
        if (effectiveDim > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = effectiveDim.coerceIn(0f, 0.92f))),
            )
        }
    }
}
