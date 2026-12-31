package com.example.launcher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsProfile
import kotlinx.coroutines.delay

/**
 * Mirrors OneOS's actual gap splash (activity_return_splash.xml, colors_splash.xml, strings_splash.xml):
 * - #010102 black background in both light and dark modes
 * - Real oneos_boot_icon.webp drawable (180dp)
 * - "One" (#FAFAFA) + "OS" (#8FB4FF) wordmark
 * - "Starting {system}" (#B3B3B3)
 */
@Composable
fun PseudoOsBootOverlay(
    profile: PseudoOsProfile?,
    isDark: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(profile) {
        if (profile != null) {
            delay(1300L)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = profile != null,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(280)),
        modifier = modifier.fillMaxSize(),
    ) {
        val activeProfile = profile ?: PseudoOsProfile.ONE_UI
        val transition = rememberInfiniteTransition(label = "oneos_boot_ring")
        val sweep by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(1150, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "oneos_boot_sweep",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OneOsRepoTokens.PrebootDark)
                .testTag("boot_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(modifier = Modifier.size(180.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = OneOsRepoTokens.RingTrackDark,
                            style = Stroke(width = 3.dp.toPx()),
                        )
                        drawArc(
                            color = OneOsRepoTokens.PrebootPrimary,
                            startAngle = sweep,
                            sweepAngle = 110f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.oneos_boot_icon),
                        contentDescription = "OneOS boot icon",
                        modifier = Modifier.size(144.dp),
                    )
                }
                Spacer(Modifier.height(32.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "One",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = OneOsRepoTokens.SplashText,
                    )
                    Text(
                        text = "OS",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = OneOsRepoTokens.BlueOnBlack,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Starting ${activeProfile.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = OneOsRepoTokens.SplashSecondary,
                )
            }
        }
    }
}
