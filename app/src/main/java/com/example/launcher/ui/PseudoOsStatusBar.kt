package com.example.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.PseudoOsProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * In-app themed status bar visual overlay for each Pseudo-OS profile.
 * Left zone opens Notification Shade; right zone opens Control Centre.
 */
@Composable
fun PseudoOsStatusBar(
    battery: RealBatteryStatus,
    notificationCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenControlCentre: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val now = rememberCurrentTimeMillis(15_000L)
    val timeText = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now)) }
    val fg = if (tokens.lightSystemBars) Color(0xFF14161A) else Color(0xFFF6F7FB)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.statusBarBg)
            .statusBarsPadding()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Left: Time & notification indicator (opens Notification Shade)
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(onClick = onOpenNotifications)
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .testTag("status_bar_notifications_trigger"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = if (tokens.profile == PseudoOsProfile.NOTHING_OS) timeText.replace(":", ":") else timeText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = fg,
            )
            if (notificationCount > 0) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "$notificationCount notifications",
                    tint = if (tokens.profile == PseudoOsProfile.NOTHING_OS) MaterialTheme.colorScheme.primary else fg.copy(alpha = 0.85f),
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        // Right: Signal, Wi-Fi, real Battery % (opens Control Centre)
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(onClick = onOpenControlCentre)
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .testTag("status_bar_control_centre_trigger"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Wifi,
                contentDescription = "Open quick settings",
                tint = fg,
                modifier = Modifier.size(15.dp),
            )
            Icon(
                imageVector = Icons.Rounded.SignalCellularAlt,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(2.dp))
            Icon(
                imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                contentDescription = "Battery ${battery.percent} percent",
                tint = if (battery.isCharging) tokens.okText else fg,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "${battery.percent}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg,
            )
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = "Control centre",
                tint = fg.copy(alpha = 0.75f),
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

/**
 * OS-styled gesture navigation pill. Tap returns home; long-press or dedicated control can open Recents.
 */
@Composable
fun PseudoOsNavPill(
    onGoHome: () -> Unit,
    onOpenRecents: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onGoHome)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .testTag("nav_pill_home"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(
                            when (tokens.profile) {
                                PseudoOsProfile.ONE_UI -> 112.dp
                                PseudoOsProfile.HYPER_OS, PseudoOsProfile.HYPER_OS_GLOBAL -> 128.dp
                                PseudoOsProfile.COLOR_OS, PseudoOsProfile.OXYGEN_OS, PseudoOsProfile.ORIGIN_OS -> 118.dp
                                PseudoOsProfile.NOTHING_OS -> 96.dp
                                PseudoOsProfile.VYOM_DEFAULT -> 104.dp
                                else -> 108.dp
                            },
                        )
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(tokens.navPillColor),
                )
            }
        }
        // Subtle right quick-recents tap hint dot for accessibility without cluttering visual pill
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 20.dp)
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(onClick = onOpenRecents)
                .padding(12.dp)
                .testTag("nav_recents_quick_trigger"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tokens.navPillColor.copy(alpha = 0.55f)),
            )
        }
    }
}
