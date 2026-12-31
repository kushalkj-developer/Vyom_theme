package com.example.launcher.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsControlStyle
import com.example.launcher.theme.PseudoOsProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * OS-specific Lock Screen visual preview tailored distinctly per OS family:
 * - ONE_UI: Clean centered bold clock + squircle pill alerts
 * - HYPER_OS: Giant stacked vertical clock with tinted minutes
 * - COLOR_OS: Left-aligned clock highlighting first "1" digit in accent red
 * - NOTHING_OS: Monochrome dot-matrix style clock with Signal Red colon
 * - PIXEL: Big stacked clock when clear, shifts left when notifications exist
 * - VYOM_DEFAULT: Dark HUD orb ring around clock
 */
@Composable
fun PseudoOsLockPreviewOverlay(
    battery: RealBatteryStatus,
    notifications: List<PseudoOsNotificationItem>,
    onUnlock: () -> Unit,
    onOpenAod: () -> Unit,
    onOpenCamera: () -> Unit,
    onFlashlightHint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val now = rememberCurrentTimeMillis(10_000L)
    val dateObj = remember(now) { Date(now) }
    val hourText = remember(now) { SimpleDateFormat("HH", Locale.getDefault()).format(dateObj) }
    val minText = remember(now) { SimpleDateFormat("mm", Locale.getDefault()).format(dateObj) }
    val timeText = "$hourText:$minText"
    val dateText = remember(now) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(dateObj) }
    val clockColor = if (tokens.lightSystemBars) Color(0xFF14161A) else Color.White

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("lock_preview_overlay"),
    ) {
        PseudoOsWallpaper(tokens = tokens, dimAlpha = if (tokens.isDark) 0.24f else 0.14f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.44f)) {
                    Text(
                        text = "${tokens.profile.displayName} • Lock Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                IconButton(
                    onClick = onOpenAod,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.44f))
                        .testTag("lock_open_aod_button"),
                ) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = "Always-On Display preview", tint = Color.White)
                }
            }

            // OS-Specific Lock Clock Block
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = when (tokens.controlStyle) {
                    PseudoOsControlStyle.COLOR_OS_CARDS -> Alignment.Start
                    PseudoOsControlStyle.PIXEL_PILLS -> if (notifications.isNotEmpty()) Alignment.Start else Alignment.CenterHorizontally
                    else -> Alignment.CenterHorizontally
                },
            ) {
                when (tokens.controlStyle) {
                    PseudoOsControlStyle.HYPER_OS_CENTER -> {
                        Text(dateText, style = MaterialTheme.typography.titleMedium, color = clockColor.copy(alpha = 0.88f))
                        Text(hourText, fontSize = 96.sp, fontWeight = FontWeight.Bold, lineHeight = 88.sp, color = clockColor)
                        Text(minText, fontSize = 96.sp, fontWeight = FontWeight.Light, lineHeight = 86.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    PseudoOsControlStyle.COLOR_OS_CARDS -> {
                        val styledTime = buildAnnotatedString {
                            timeText.forEach { ch ->
                                if (ch == '1') withStyle(SpanStyle(color = OneOsRepoTokens.BlockLight)) { append(ch) }
                                else append(ch)
                            }
                        }
                        Text(styledTime, fontSize = 72.sp, fontWeight = FontWeight.Bold, color = clockColor)
                        Text("$dateText • ${battery.percent}%", style = MaterialTheme.typography.titleMedium, color = clockColor.copy(alpha = 0.85f))
                    }

                    PseudoOsControlStyle.NOTHING_DOT_TILES -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(hourText, fontSize = 78.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(":", fontSize = 70.sp, fontWeight = FontWeight.Bold, color = OneOsRepoTokens.BlockLight, modifier = Modifier.padding(horizontal = 4.dp))
                            Text(minText, fontSize = 78.sp, fontWeight = FontWeight.Light, color = Color.White)
                        }
                        Text(dateText.uppercase(), style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.72f))
                    }

                    PseudoOsControlStyle.VYOM_DECK -> {
                        Box(
                            modifier = Modifier
                                .size(196.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0A0C12).copy(alpha = 0.82f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(color = Color(0xFFF5A623).copy(alpha = 0.45f), style = Stroke(width = 3.dp.toPx()))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(timeText, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(dateText, style = MaterialTheme.typography.labelSmall, color = Color(0xFFF5A623))
                            }
                        }
                    }

                    PseudoOsControlStyle.PIXEL_PILLS -> {
                        Text(dateText, style = MaterialTheme.typography.titleMedium, color = clockColor.copy(alpha = 0.9f))
                        if (notifications.isEmpty()) {
                            Text(hourText, fontSize = 92.sp, fontWeight = FontWeight.Medium, lineHeight = 84.sp, color = clockColor)
                            Text(minText, fontSize = 92.sp, fontWeight = FontWeight.Medium, lineHeight = 84.sp, color = clockColor)
                        } else {
                            Text(timeText, fontSize = 54.sp, fontWeight = FontWeight.Medium, color = clockColor)
                        }
                    }

                    PseudoOsControlStyle.ONE_UI_SPLIT -> {
                        Text(timeText, fontSize = 74.sp, fontWeight = FontWeight.Light, color = clockColor, letterSpacing = (-2).sp)
                        Text("$dateText  •  ${battery.percent}%", style = MaterialTheme.typography.titleMedium, color = clockColor.copy(alpha = 0.88f))
                    }
                }

                Spacer(Modifier.height(22.dp))
                notifications.take(2).forEach { n ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = tokens.cardShape,
                        color = if (tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES) Color(0xFF141414) else tokens.glassSurface,
                        border = if (tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES) BorderStroke(1.dp, Color(0xFF3A3A3A)) else null,
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = if (tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES) OneOsRepoTokens.BlockLight else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, style = MaterialTheme.typography.labelLarge, color = if (tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(n.body, style = MaterialTheme.typography.bodyMedium, color = if (tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Bottom quick actions & Unlock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onFlashlightHint,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.44f))
                        .testTag("lock_torch_button"),
                ) {
                    Icon(Icons.Rounded.FlashlightOn, contentDescription = "Flashlight preview", tint = Color.White)
                }

                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onUnlock)
                        .testTag("lock_unlock_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = "Unlock preview", tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("Tap to Unlock", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }

                IconButton(
                    onClick = onOpenCamera,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.44f))
                        .testTag("lock_camera_button"),
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = "Open camera preview", tint = Color.White)
                }
            }
        }
    }
}

/**
 * Pure OLED Always-On Display (AOD) styled distinctly per OS family.
 */
@Composable
fun PseudoOsAodOverlay(
    battery: RealBatteryStatus,
    notificationCount: Int,
    onWake: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val now = rememberCurrentTimeMillis(10_000L)
    val dateObj = remember(now) { Date(now) }
    val hourText = remember(now) { SimpleDateFormat("HH", Locale.getDefault()).format(dateObj) }
    val minText = remember(now) { SimpleDateFormat("mm", Locale.getDefault()).format(dateObj) }
    val timeText = "$hourText:$minText"
    val dateText = remember(now) { SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(dateObj) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onWake)
            .testTag("aod_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            when (tokens.controlStyle) {
                PseudoOsControlStyle.HYPER_OS_CENTER, PseudoOsControlStyle.PIXEL_PILLS -> {
                    Text(hourText, fontSize = 76.sp, fontWeight = FontWeight.Light, lineHeight = 70.sp, color = Color.White.copy(alpha = 0.92f))
                    Text(minText, fontSize = 76.sp, fontWeight = FontWeight.Light, lineHeight = 70.sp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f))
                }
                PseudoOsControlStyle.NOTHING_DOT_TILES -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(hourText, fontSize = 68.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(":", fontSize = 62.sp, fontWeight = FontWeight.Bold, color = OneOsRepoTokens.BlockLight, modifier = Modifier.padding(horizontal = 4.dp))
                        Text(minText, fontSize = 68.sp, fontWeight = FontWeight.Light, color = Color.White)
                    }
                }
                else -> {
                    Text(timeText, fontSize = 68.sp, fontWeight = FontWeight.Light, color = Color.White.copy(alpha = 0.9f))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES) dateText.uppercase() else dateText,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.58f),
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = if (battery.isCharging) Color(0xFF4CC3A0) else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("${battery.percent}%", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.65f))
                }
                if (notificationCount > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = if (tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES) OneOsRepoTokens.BlockLight else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("$notificationCount", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.65f))
                    }
                }
            }
            Spacer(Modifier.height(48.dp))
            Text("Tap anywhere to wake preview", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.35f))
        }
    }
}

/**
 * Animated Charging Screen preview using real device battery percentage.
 */
@Composable
fun PseudoOsChargingOverlay(
    battery: RealBatteryStatus,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val transition = rememberInfiniteTransition(label = "charging_ring")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "charging_spin",
    )

    val ringColor = when (tokens.profile) {
        PseudoOsProfile.COLOR_OS -> Color(0xFF29CC92)
        PseudoOsProfile.NOTHING_OS -> Color(0xFFD71921)
        PseudoOsProfile.HYPER_OS -> Color(0xFF3399FF)
        PseudoOsProfile.ONE_UI -> Color(0xFF2F6FE0)
        PseudoOsProfile.VYOM_DEFAULT -> Color(0xFFF5A623)
        else -> MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF04060A).copy(alpha = 0.94f))
            .clickable(onClick = onDismiss)
            .testTag("charging_overlay"),
    ) {
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp),
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close charging animation", tint = Color.White)
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.size(196.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(color = ringColor.copy(alpha = 0.16f), style = Stroke(width = 10.dp.toPx()))
                    drawArc(
                        brush = Brush.sweepGradient(listOf(ringColor.copy(alpha = 0.1f), ringColor, Color.White)),
                        startAngle = spin,
                        sweepAngle = 220f,
                        useCenter = false,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ringColor, modifier = Modifier.size(34.dp))
                    Text("${battery.percent}%", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = if (battery.isCharging) battery.sourceLabel else "Charging Animation Preview",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${tokens.profile.displayName} • Live BatteryManager reading",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.65f),
            )
        }
    }
}
