package com.example.launcher.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.PseudoOsProfile
import com.example.launcher.theme.PseudoOsWidgetKind
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Immutable
data class RealBatteryStatus(
    val percent: Int = 85,
    val isCharging: Boolean = false,
    val sourceLabel: String = "Battery",
)

@Composable
fun rememberRealBatteryStatus(): RealBatteryStatus {
    val context = LocalContext.current
    var status by remember { mutableStateOf(readBatteryIntent(context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)))) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                status = readBatteryIntent(intent)
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(receiver, filter)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
    return status
}

private fun readBatteryIntent(intent: Intent?): RealBatteryStatus {
    if (intent == null) return RealBatteryStatus()
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    val pct = if (level >= 0) ((level * 100) / scale).coerceIn(0, 100) else 85
    val state = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val charging = state == BatteryManager.BATTERY_STATUS_CHARGING || state == BatteryManager.BATTERY_STATUS_FULL
    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val source = when (plugged) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC Charging"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB Charging"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
        else -> if (charging) "Charging" else "Battery"
    }
    return RealBatteryStatus(percent = pct, isCharging = charging, sourceLabel = source)
}

@Composable
fun rememberCurrentTimeMillis(tickMs: Long = 15_000L): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tickMs) {
        while (true) {
            now = System.currentTimeMillis()
            delay(tickMs)
        }
    }
    return now
}

@Composable
fun PseudoOsWidgetCard(
    kind: PseudoOsWidgetKind,
    battery: RealBatteryStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (kind) {
        PseudoOsWidgetKind.CLOCK -> PseudoOsClockWidget(onClick = onClick, modifier = modifier)
        PseudoOsWidgetKind.BATTERY -> PseudoOsBatteryWidget(battery = battery, onClick = onClick, modifier = modifier)
        PseudoOsWidgetKind.CALENDAR -> PseudoOsCalendarWidget(onClick = onClick, modifier = modifier)
        PseudoOsWidgetKind.WEATHER -> PseudoOsWeatherWidget(onClick = onClick, modifier = modifier)
    }
}

@Composable
fun PseudoOsClockWidget(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val now = rememberCurrentTimeMillis(10_000L)
    val dateObj = remember(now) { Date(now) }
    val timeText = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(dateObj) }
    val dateText = remember(now) { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObj) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("widget_clock"),
        shape = tokens.cardShape,
        color = tokens.glassSurface,
        border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = tokens.cardPaddingDp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (tokens.profile == PseudoOsProfile.NOTHING_OS) timeText.replace(":", " : ") else timeText,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = "Open clock",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
fun PseudoOsBatteryWidget(
    battery: RealBatteryStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val progressColor = when {
        battery.isCharging -> tokens.okText
        battery.percent <= 20 -> tokens.blockText
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("widget_battery"),
        shape = tokens.cardShape,
        color = tokens.glassSurface,
        border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
    ) {
        Column(modifier = Modifier.padding(tokens.cardPaddingDp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery level",
                        tint = progressColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${battery.percent}%",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = battery.sourceLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (battery.isCharging) tokens.okText else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { battery.percent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = progressColor,
                trackColor = tokens.tileBg,
            )
        }
    }
}

@Composable
fun PseudoOsCalendarWidget(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val cal = remember { Calendar.getInstance() }
    val monthLabel = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time) }
    val dayNumber = remember { cal.get(Calendar.DAY_OF_MONTH) }
    val weekdayLabel = remember { SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time) }
    val weekDays = remember {
        val temp = Calendar.getInstance()
        temp.add(Calendar.DAY_OF_MONTH, -2)
        (0..4).map {
            val lbl = SimpleDateFormat("E", Locale.getDefault()).format(temp.time).take(1)
            val num = temp.get(Calendar.DAY_OF_MONTH)
            val isToday = num == dayNumber
            temp.add(Calendar.DAY_OF_MONTH, 1)
            Triple(lbl, num, isToday)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("widget_calendar"),
        shape = tokens.cardShape,
        color = tokens.glassSurface,
        border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
    ) {
        Column(modifier = Modifier.padding(tokens.cardPaddingDp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = weekdayLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = "Calendar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                weekDays.forEach { (letter, num, isToday) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(tokens.chipShape)
                            .background(if (isToday) MaterialTheme.colorScheme.primary else tokens.tileBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = num.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PseudoOsWeatherWidget(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("widget_weather"),
        shape = tokens.cardShape,
        color = tokens.glassSurface,
        border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
    ) {
        Row(
            modifier = Modifier.padding(tokens.cardPaddingDp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Weather preview",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "27° Clear",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Preview card • Tap to open Weather",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = "H:30° L:21°",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun PseudoOsWidgetPickerSheet(
    pinnedWidgets: List<PseudoOsWidgetKind>,
    onToggleWidget: (PseudoOsWidgetKind) -> Unit,
    onOpenSystemWidgets: (() -> Unit)?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("widget_picker_sheet"),
        shape = tokens.sheetShape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenGutterDp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Widgets",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("widget_picker_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close widget picker")
                }
            }

            PseudoOsWidgetKind.entries.forEach { kind ->
                val isPinned = pinnedWidgets.contains(kind)
                Surface(
                    shape = tokens.tileShape,
                    color = tokens.tileBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleWidget(kind) }
                        .testTag("widget_toggle_${kind.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = kind.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = kind.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = isPinned,
                            onCheckedChange = { onToggleWidget(kind) },
                        )
                    }
                }
            }

            if (onOpenSystemWidgets != null) {
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onOpenSystemWidgets,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tokens.buttonHeightDp)
                        .testTag("system_app_widget_picker_button"),
                    shape = tokens.buttonShape,
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Android App Widgets")
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tokens.buttonHeightDp)
                    .testTag("widget_picker_done_button"),
                shape = tokens.buttonShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Done")
            }
        }
    }
}
