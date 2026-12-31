package com.example.launcher.ui

import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.PseudoOsMiniApp

/**
 * Dispatcher for all 7 OS-styled visual mini-app screens.
 */
@Composable
fun PseudoOsMiniAppHost(
    app: PseudoOsMiniApp,
    onClose: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("mini_app_${app.name.lowercase()}"),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            MiniAppTopBar(title = app.title, onBack = onClose)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (app) {
                    PseudoOsMiniApp.DIALER -> DialerMiniApp(onShowToast)
                    PseudoOsMiniApp.MESSAGES -> MessagesMiniApp()
                    PseudoOsMiniApp.GALLERY -> GalleryMiniApp()
                    PseudoOsMiniApp.CLOCK -> ClockMiniApp()
                    PseudoOsMiniApp.CALCULATOR -> CalculatorMiniApp()
                    PseudoOsMiniApp.WEATHER -> WeatherMiniApp()
                    PseudoOsMiniApp.CAMERA -> CameraMiniApp(onShowToast)
                }
            }
        }
    }
}

@Composable
private fun MiniAppTopBar(title: String, onBack: () -> Unit) {
    val tokens = LocalPseudoOsTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("mini_app_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to home")
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Text(
                text = tokens.profile.shortBadge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }
}

@Composable
private fun DialerMiniApp(onShowToast: (String) -> Unit) {
    val context = LocalContext.current
    val tokens = LocalPseudoOsTokens.current
    var digits by remember { mutableStateOf("") }
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("*", "0", "#"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenGutterDp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(24.dp))
            Text(
                text = digits.ifEmpty { "Enter number" },
                fontSize = 34.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (digits.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tap Call to hand off to Android Phone",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            keys.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEach { digit ->
                        Surface(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(tokens.iconShape)
                                .clickable { if (digits.length < 18) digits += digit },
                            shape = tokens.iconShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(digit, fontSize = 26.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.size(56.dp))
                Surface(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable {
                            val uri = Uri.parse("tel:${digits}")
                            val ok = PseudoOsFeedback.launchSystemIntent(context, Intent(Intent.ACTION_DIAL, uri))
                            if (!ok) onShowToast("No Phone app found")
                        }
                        .testTag("dialer_call_button"),
                    shape = CircleShape,
                    color = tokens.okText,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Call, contentDescription = "Open dialer", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
                IconButton(
                    onClick = { if (digits.isNotEmpty()) digits = digits.dropLast(1) },
                    modifier = Modifier.size(56.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Backspace")
                }
            }
        }
    }
}

@Composable
private fun MessagesMiniApp() {
    val tokens = LocalPseudoOsTokens.current
    val items = remember {
        mutableStateListOf(
            Triple("Theme Engine", "All 5 OS skins active with light & dark modes.", "Now"),
            Triple("Battery Monitor", "Connected to live device BatteryManager.", "2m"),
            Triple("Vyom Sync Ready", "Saved in vyom_launcher_prefs -> pseudoOsConfig.", "5m"),
        )
    }
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenGutterDp, vertical = 10.dp),
    ) {
        Text(
            text = "Visual message inbox preview",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(items) { (sender, msg, time) ->
                Surface(
                    shape = tokens.cardShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(tokens.iconShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = sender.take(1),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(sender, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(msg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Preview note…") },
                singleLine = true,
                shape = tokens.buttonShape,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = {
                    val trimmed = draft.trim()
                    if (trimmed.isNotEmpty()) {
                        items.add(0, Triple("You (Preview)", trimmed, "Now"))
                        draft = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Add preview note", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
private fun GalleryMiniApp() {
    val tokens = LocalPseudoOsTokens.current
    val tiles = remember {
        listOf(
            "Horizon" to listOf(Color(0xFF1D4ED8), Color(0xFF38BDF8)),
            "Forest" to listOf(Color(0xFF047857), Color(0xFF34D399)),
            "Sunset" to listOf(Color(0xFFBE123C), Color(0xFFFB923C)),
            "Dusk" to listOf(Color(0xFF4338CA), Color(0xFFA78BFA)),
            "Mono" to listOf(Color(0xFF18181B), Color(0xFF71717A)),
            "Sand" to listOf(Color(0xFF92400E), Color(0xFFFCD34D)),
            "Ocean" to listOf(Color(0xFF0F766E), Color(0xFF67E8F9)),
            "Noir" to listOf(Color(0xFF09090B), Color(0xFFD71921)),
            "Bloom" to listOf(Color(0xFF86198F), Color(0xFFF0ABFC)),
        )
    }
    var selected by remember { mutableStateOf<Pair<String, List<Color>>?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = tokens.screenGutterDp)) {
            Text(
                text = "Procedural art gallery preview",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(tiles) { item ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(tokens.tileShape)
                            .background(Brush.linearGradient(item.second))
                            .clickable { selected = item },
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        Text(
                            text = item.first,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
            }
        }

        selected?.let { (name, colors) ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.88f))
                    .clickable { selected = null },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.9f)
                            .clip(tokens.cardShape)
                            .background(Brush.linearGradient(colors)),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        IconButton(onClick = { selected = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close preview", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraMiniApp(onShowToast: (String) -> Unit) {
    val context = LocalContext.current
    val tokens = LocalPseudoOsTokens.current
    var zoom by remember { mutableStateOf("1x") }
    var flashShot by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = tokens.screenGutterDp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(tokens.cardShape)
                .background(
                    Brush.verticalGradient(
                        if (flashShot) listOf(Color.White, Color(0xFFE5E7EB))
                        else listOf(Color(0xFF0E1117), Color(0xFF1F2937), Color(0xFF090B0F)),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.CameraAlt,
                    contentDescription = "Camera viewfinder preview",
                    tint = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(56.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Viewfinder Preview ($zoom)",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.8f),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Use button below for real Android Camera",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.56f),
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("0.6x", "1x", "2x").forEach { z ->
                    Surface(
                        shape = CircleShape,
                        color = if (zoom == z) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.5f),
                        modifier = Modifier.clip(CircleShape).clickable { zoom = z },
                    ) {
                        Text(
                            text = z,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (zoom == z) MaterialTheme.colorScheme.onPrimary else Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = {
                    val ok = PseudoOsFeedback.launchSystemIntent(context, Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
                    if (!ok) onShowToast("No Camera app available")
                },
                shape = tokens.buttonShape,
                modifier = Modifier.height(tokens.buttonHeightDp),
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Real Camera")
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onBackground,
                border = BorderStroke(4.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .clickable {
                        flashShot = true
                        onShowToast("Shutter preview ($zoom)")
                        flashShot = false
                    }
                    .testTag("camera_shutter_button"),
            ) {}
        }
        Spacer(Modifier.height(8.dp))
    }
}
