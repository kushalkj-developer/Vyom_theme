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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.theme.LocalPseudoOsTokens
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockMiniApp() {
    val tokens = LocalPseudoOsTokens.current
    var tab by remember { mutableIntStateOf(0) }
    val now = rememberCurrentTimeMillis(1_000L)
    val timeText = remember(now) { SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(now)) }
    val dateText = remember(now) { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(now)) }

    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        while (running) {
            delay(100L)
            elapsedMs += 100L
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenGutterDp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Clock", "Stopwatch", "Alarms").forEachIndexed { idx, label ->
                FilterChip(selected = tab == idx, onClick = { tab = idx }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(28.dp))

        when (tab) {
            0 -> {
                Text(timeText, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(8.dp))
                Text(dateText, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            1 -> {
                val secs = (elapsedMs / 1000L) % 60L
                val mins = (elapsedMs / 60_000L)
                val tenths = (elapsedMs % 1000L) / 100L
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d.%d", mins, secs, tenths),
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { running = !running },
                        shape = tokens.buttonShape,
                        modifier = Modifier.height(tokens.buttonHeightDp),
                    ) {
                        Icon(if (running) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (running) "Pause" else "Start")
                    }
                    OutlinedButton(
                        onClick = { running = false; elapsedMs = 0L },
                        shape = tokens.buttonShape,
                        modifier = Modifier.height(tokens.buttonHeightDp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Reset")
                    }
                }
            }
            else -> {
                listOf("07:00" to "Wake Up • Weekdays", "08:30" to "Morning Standup • Preview", "22:45" to "Wind Down • Daily").forEach { (time, label) ->
                    Surface(
                        shape = tokens.cardShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(tokens.cardPaddingDp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(time, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("Preview", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorMiniApp() {
    val tokens = LocalPseudoOsTokens.current
    var display by remember { mutableStateOf("0") }
    var stored by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun formatNum(v: Double): String {
        val longVal = v.toLong()
        return if (v == longVal.toDouble()) longVal.toString() else String.format(Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')
    }

    fun onKey(key: String) {
        when (key) {
            "AC" -> { display = "0"; stored = null; pendingOp = null; resetNext = false }
            "⌫" -> { display = if (display.length > 1) display.dropLast(1) else "0" }
            "+", "-", "×", "÷" -> {
                stored = display.toDoubleOrNull() ?: 0.0
                pendingOp = key
                resetNext = true
            }
            "%" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                display = formatNum(cur / 100.0)
            }
            "=" -> {
                val left = stored ?: return
                val right = display.toDoubleOrNull() ?: return
                val res = when (pendingOp) {
                    "+" -> left + right
                    "-" -> left - right
                    "×" -> left * right
                    "÷" -> if (right == 0.0) Double.NaN else left / right
                    else -> right
                }
                display = if (res.isNaN()) "Error" else formatNum(res)
                stored = null
                pendingOp = null
                resetNext = true
            }
            "." -> {
                if (resetNext) { display = "0."; resetNext = false }
                else if (!display.contains(".")) display += "."
            }
            else -> {
                if (resetNext || display == "0" || display == "Error") {
                    display = key
                    resetNext = false
                } else if (display.length < 12) {
                    display += key
                }
            }
        }
    }

    val rows = listOf(
        listOf("AC", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "="),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenGutterDp, vertical = 14.dp),
        verticalArrangement = Arrangement.Bottom,
    ) {
        Text(
            text = if (pendingOp != null && stored != null) "${formatNum(stored!!)} $pendingOp" else "",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
        )
        Text(
            text = display,
            fontSize = 54.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp).testTag("calculator_display"),
            textAlign = TextAlign.End,
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("+", "-", "×", "÷", "=")
                        val isUtil = key in listOf("AC", "⌫", "%")
                        val bg = when {
                            key == "=" -> MaterialTheme.colorScheme.primary
                            isOp -> MaterialTheme.colorScheme.primaryContainer
                            isUtil -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val fg = when {
                            key == "=" -> MaterialTheme.colorScheme.onPrimary
                            isOp -> MaterialTheme.colorScheme.onPrimaryContainer
                            isUtil -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Surface(
                            modifier = Modifier
                                .weight(if (key == "0") 2f else 1f)
                                .height(68.dp)
                                .clip(tokens.buttonShape)
                                .clickable { onKey(key) }
                                .testTag("calc_key_$key"),
                            shape = tokens.buttonShape,
                            color = bg,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(key, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = fg)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherMiniApp() {
    val tokens = LocalPseudoOsTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenGutterDp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(tokens.cardGapDp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = tokens.cardShape,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(8.dp))
                Text("27°", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Mostly Clear • Visual Preview", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.height(4.dp))
                Text("H: 30°  L: 21°  Feels 28°", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(tokens.cardGapDp)) {
            Surface(shape = tokens.cardShape, color = MaterialTheme.colorScheme.surface, modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("48%", style = MaterialTheme.typography.headlineSmall)
                    Text("Humidity", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(shape = tokens.cardShape, color = MaterialTheme.colorScheme.surface, modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Air, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("12 km/h", style = MaterialTheme.typography.headlineSmall)
                    Text("Wind", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Surface(shape = tokens.cardShape, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(tokens.cardPaddingDp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hourly Preview", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("Now" to "27°", "14h" to "29°", "16h" to "30°", "18h" to "26°", "20h" to "23°").forEach { (hr, temp) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(hr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                            Spacer(Modifier.height(6.dp))
                            Text(temp, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
