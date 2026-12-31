package com.example.launcher.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsControlStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Immutable
data class PseudoOsNotificationItem(
    val id: String,
    val appName: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isLiveFromListener: Boolean = false,
)

/**
 * OS-specific Notification Shade layouts matched to each of the 5 OS + Vyom Default themes.
 * Ready to render live notifications from Vyom's JarvisNotificationListenerService.
 */
@Composable
fun PseudoOsNotificationShade(
    notifications: List<PseudoOsNotificationItem>,
    onDismissNotification: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenControlCentre: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val now = rememberCurrentTimeMillis(15_000L)
    val dateObj = remember(now) { Date(now) }
    val timeText = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(dateObj) }
    val dateText = remember(now) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObj) }
    val isNothing = tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES
    val isHyper = tokens.controlStyle == PseudoOsControlStyle.HYPER_OS_CENTER
    val isPixel = tokens.controlStyle == PseudoOsControlStyle.PIXEL_PILLS
    val isOneUi = tokens.controlStyle == PseudoOsControlStyle.ONE_UI_SPLIT

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isNothing) Color(0xEB070707) else Color.Black.copy(alpha = 0.28f))
            .clickable(onClick = onDismiss)
            .testTag("notification_shade_overlay"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // OS-Specific Shade Header
            Row(
                modifier = Modifier.fillMaxWidth().clickable(enabled = false) {},
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    if (isOneUi || isHyper) {
                        Text(
                            text = timeText,
                            fontSize = 36.sp,
                            fontWeight = if (isHyper) FontWeight.Bold else FontWeight.Light,
                            color = Color.White,
                        )
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    } else {
                        Text(
                            text = if (isNothing) "NOTIFICATIONS" else "Notifications",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Text(
                            text = "${tokens.profile.displayName} shade",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isNothing) "CONTROLS" else "Controls",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isNothing) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isNothing) Color(0xFF1A1A1A) else tokens.glassSurface)
                            .clickable(onClick = onOpenControlCentre)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("shade_switch_to_cc"),
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("shade_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close notifications", tint = Color.White)
                    }
                }
            }

            if (notifications.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = tokens.cardShape,
                    color = if (isNothing) Color(0xFF141414) else tokens.glassSurface,
                    border = if (isNothing) BorderStroke(1.dp, Color(0xFF333333)) else null,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isNothing) "NO NOTIFICATIONS" else "All caught up",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isNothing) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "No active notifications right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isNothing) Color.White.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else if (isPixel) {
                // Pixel: Grouped connected rounded container with subtle dividers
                Surface(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = tokens.glassSurface,
                ) {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(notifications.size) { index ->
                            val item = notifications[index]
                            NotificationRowContent(
                                item = item,
                                isNothing = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onDismissNotification(item.id) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("notification_card_${item.id}"),
                            )
                            if (index < notifications.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(if (isNothing) 8.dp else 10.dp),
                ) {
                    items(notifications, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onDismissNotification(item.id) }
                                .testTag("notification_card_${item.id}"),
                            shape = if (isHyper) RoundedCornerShape(22.dp) else tokens.cardShape,
                            color = if (isNothing) Color(0xFF141414) else tokens.glassSurface,
                            border = when {
                                isNothing -> BorderStroke(1.dp, Color(0xFF333333))
                                tokens.cardBorderWidthDp > 0.dp -> BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor)
                                else -> null
                            },
                        ) {
                            NotificationRowContent(
                                item = item,
                                isNothing = isNothing,
                                modifier = Modifier.padding(tokens.cardPaddingDp),
                            )
                        }
                    }
                }
            }

            // OS-Specific Clear All control
            if (notifications.isNotEmpty()) {
                when {
                    isHyper -> {
                        // Iconic HyperOS bottom centered circular X button
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            IconButton(
                                onClick = onClearAll,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .testTag("notifications_clear_all_button"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear all notifications", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                    }

                    isOneUi -> {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Surface(
                                shape = CircleShape,
                                color = tokens.glassSurface,
                                modifier = Modifier.clickable(onClick = onOpenControlCentre),
                            ) {
                                Text("Quick Panel", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
                            }
                            Surface(
                                shape = CircleShape,
                                color = tokens.glassSurface,
                                modifier = Modifier.clickable(onClick = onClearAll).testTag("notifications_clear_all_button"),
                            ) {
                                Text("Clear", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp))
                            }
                        }
                    }

                    isNothing -> {
                        OutlinedButton(
                            onClick = onClearAll,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, OneOsRepoTokens.BlockLight),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .height(48.dp)
                                .testTag("notifications_clear_all_button"),
                        ) {
                            Text("CLEAR ALL", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    else -> {
                        OutlinedButton(
                            onClick = onClearAll,
                            shape = tokens.buttonShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.48f)),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .height(tokens.buttonHeightDp)
                                .testTag("notifications_clear_all_button"),
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("Clear all", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRowContent(
    item: PseudoOsNotificationItem,
    isNothing: Boolean,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    Row(modifier = modifier, verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(tokens.iconShape)
                .background(if (isNothing) Color(0xFF232323) else MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Notifications,
                contentDescription = item.appName,
                tint = if (isNothing) OneOsRepoTokens.BlockLight else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isNothing) item.appName.uppercase() else item.appName,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isNothing) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = item.timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isNothing) Color.White.copy(alpha = 0.55f) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isNothing) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.body,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isNothing) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
