package com.example.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsControlStyle

private data class CcState(
    val wifi: Boolean,
    val bt: Boolean,
    val dnd: Boolean,
    val airplane: Boolean,
    val torch: Boolean,
    val mediaPlaying: Boolean,
    val onToggleWifi: () -> Unit,
    val onToggleBt: () -> Unit,
    val onToggleDnd: () -> Unit,
    val onToggleAirplane: () -> Unit,
    val onToggleTorch: () -> Unit,
    val onToggleMedia: () -> Unit,
)

/**
 * Full-screen OS-styled Control Centre with 5 genuinely distinct layouts:
 * - ONE_UI_SPLIT: Classic Samsung Quick Panel
 * - HYPER_OS_CENTER: Asymmetric Xiaomi 2x2 Connectivity + Media + Tall Vertical Pill Sliders
 * - COLOR_OS_CARDS: Bento cards with side-by-side sliders & media tile
 * - NOTHING_DOT_TILES: Giant 2x2 monochrome circular tiles with Signal Red active dots
 * - PIXEL_PILLS: Material You top brightness pill + 2-column wide pill tiles
 */
@Composable
fun PseudoOsControlCentre(
    battery: RealBatteryStatus,
    volumeFraction: Float,
    brightnessFraction: Float,
    isDarkAppearance: Boolean,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleDarkAppearance: () -> Unit,
    onLockClick: () -> Unit,
    onScreenshotClick: () -> Unit,
    onPowerMenuClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenCameraClick: () -> Unit,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val context = LocalContext.current
    var wifiVisual by remember { mutableStateOf(true) }
    var btVisual by remember { mutableStateOf(true) }
    var dndVisual by remember { mutableStateOf(false) }
    var airplaneVisual by remember { mutableStateOf(false) }
    var torchVisual by remember { mutableStateOf(false) }
    var mediaPlaying by remember { mutableStateOf(false) }

    val cc = CcState(
        wifi = wifiVisual,
        bt = btVisual,
        dnd = dndVisual,
        airplane = airplaneVisual,
        torch = torchVisual,
        mediaPlaying = mediaPlaying,
        onToggleWifi = {
            wifiVisual = !wifiVisual
            PseudoOsFeedback.openWifiPanel(context)
        },
        onToggleBt = {
            btVisual = !btVisual
            PseudoOsFeedback.openBluetoothSettings(context)
        },
        onToggleDnd = {
            dndVisual = !dndVisual
            onShowToast("Visual DND preview ${if (dndVisual) "on" else "off"}")
        },
        onToggleAirplane = {
            airplaneVisual = !airplaneVisual
            PseudoOsFeedback.openInternetPanel(context)
        },
        onToggleTorch = {
            torchVisual = !torchVisual
            onShowToast("Torch preview ${if (torchVisual) "on" else "off"} (hook to Vyom)")
        },
        onToggleMedia = {
            mediaPlaying = !mediaPlaying
            onShowToast(if (mediaPlaying) "Media preview playing" else "Media preview paused")
        },
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(onClick = onDismiss)
            .testTag("control_centre_overlay"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CcTopHeader(
                battery = battery,
                onOpenSystemSettings = { PseudoOsFeedback.openDeviceSettings(context) },
                onPowerMenuClick = onPowerMenuClick,
                onDismiss = onDismiss,
            )

            when (tokens.controlStyle) {
                PseudoOsControlStyle.HYPER_OS_CENTER -> HyperOsControlCentreLayout(
                    cc = cc,
                    volumeFraction = volumeFraction,
                    brightnessFraction = brightnessFraction,
                    isDarkAppearance = isDarkAppearance,
                    onVolumeChange = onVolumeChange,
                    onBrightnessChange = onBrightnessChange,
                    onToggleDarkAppearance = onToggleDarkAppearance,
                    onLockClick = onLockClick,
                    onScreenshotClick = onScreenshotClick,
                    onOpenSettingsClick = onOpenSettingsClick,
                    onOpenCameraClick = onOpenCameraClick,
                )

                PseudoOsControlStyle.NOTHING_DOT_TILES -> NothingControlCentreLayout(
                    cc = cc,
                    volumeFraction = volumeFraction,
                    brightnessFraction = brightnessFraction,
                    isDarkAppearance = isDarkAppearance,
                    onVolumeChange = onVolumeChange,
                    onBrightnessChange = onBrightnessChange,
                    onToggleDarkAppearance = onToggleDarkAppearance,
                    onLockClick = onLockClick,
                    onScreenshotClick = onScreenshotClick,
                    onOpenSettingsClick = onOpenSettingsClick,
                    onOpenCameraClick = onOpenCameraClick,
                )

                PseudoOsControlStyle.PIXEL_PILLS, PseudoOsControlStyle.VYOM_DECK -> PixelControlCentreLayout(
                    cc = cc,
                    volumeFraction = volumeFraction,
                    brightnessFraction = brightnessFraction,
                    isDarkAppearance = isDarkAppearance,
                    onVolumeChange = onVolumeChange,
                    onBrightnessChange = onBrightnessChange,
                    onToggleDarkAppearance = onToggleDarkAppearance,
                    onLockClick = onLockClick,
                    onScreenshotClick = onScreenshotClick,
                    onOpenSettingsClick = onOpenSettingsClick,
                    onOpenCameraClick = onOpenCameraClick,
                )

                PseudoOsControlStyle.COLOR_OS_CARDS -> ColorOsControlCentreLayout(
                    cc = cc,
                    volumeFraction = volumeFraction,
                    brightnessFraction = brightnessFraction,
                    isDarkAppearance = isDarkAppearance,
                    onVolumeChange = onVolumeChange,
                    onBrightnessChange = onBrightnessChange,
                    onToggleDarkAppearance = onToggleDarkAppearance,
                    onLockClick = onLockClick,
                    onScreenshotClick = onScreenshotClick,
                    onOpenSettingsClick = onOpenSettingsClick,
                    onOpenCameraClick = onOpenCameraClick,
                )

                PseudoOsControlStyle.ONE_UI_SPLIT -> OneUiControlCentreLayout(
                    cc = cc,
                    volumeFraction = volumeFraction,
                    brightnessFraction = brightnessFraction,
                    isDarkAppearance = isDarkAppearance,
                    onVolumeChange = onVolumeChange,
                    onBrightnessChange = onBrightnessChange,
                    onToggleDarkAppearance = onToggleDarkAppearance,
                    onLockClick = onLockClick,
                    onScreenshotClick = onScreenshotClick,
                    onOpenSettingsClick = onOpenSettingsClick,
                    onOpenCameraClick = onOpenCameraClick,
                )
            }

            Text(
                text = "Wi-Fi, Bluetooth & Display open real Android panels. Media Volume uses live device audio.",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

/* ---------------- Top Header ---------------- */
@Composable
private fun CcTopHeader(
    battery: RealBatteryStatus,
    onOpenSystemSettings: () -> Unit,
    onPowerMenuClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = false) {},
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = when (tokens.controlStyle) {
                    PseudoOsControlStyle.HYPER_OS_CENTER -> "Control Center"
                    PseudoOsControlStyle.ONE_UI_SPLIT -> "Quick Panel"
                    PseudoOsControlStyle.COLOR_OS_CARDS -> "Quick Settings"
                    PseudoOsControlStyle.NOTHING_DOT_TILES -> "CONTROLS"
                    PseudoOsControlStyle.PIXEL_PILLS -> "Quick Settings"
                    PseudoOsControlStyle.VYOM_DECK -> "Command Deck"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )
            Text(
                text = "${tokens.profile.displayName} • ${battery.percent}%",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.76f),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onOpenSystemSettings, modifier = Modifier.testTag("cc_system_settings_button")) {
                Icon(Icons.Rounded.Settings, contentDescription = "Android Settings", tint = Color.White)
            }
            IconButton(onClick = onPowerMenuClick, modifier = Modifier.testTag("cc_power_button")) {
                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Power menu", tint = Color.White)
            }
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("cc_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Close control centre", tint = Color.White)
            }
        }
    }
}

/* ---------------- 1. HYPEROS — Iconic 2x2 + Tall Vertical Sliders ---------------- */
@Composable
private fun HyperOsControlCentreLayout(
    cc: CcState,
    volumeFraction: Float,
    brightnessFraction: Float,
    isDarkAppearance: Boolean,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleDarkAppearance: () -> Unit,
    onLockClick: () -> Unit,
    onScreenshotClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenCameraClick: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Row(
        modifier = Modifier.fillMaxWidth().height(232.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Left: 2x2 big squircle Connectivity cluster
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = tokens.glassSurface.copy(alpha = 0.78f),
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    CcCircleBtn(Icons.Rounded.Wifi, "Wi-Fi", cc.wifi, cc.onToggleWifi, squircle = true, tag = "cc_tile_wifi")
                    CcCircleBtn(Icons.Rounded.Bluetooth, "BT", cc.bt, cc.onToggleBt, squircle = true, tag = "cc_tile_bluetooth")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    CcCircleBtn(Icons.Rounded.AirplanemodeActive, "Air", cc.airplane, cc.onToggleAirplane, squircle = true)
                    CcCircleBtn(Icons.Rounded.DoNotDisturbOn, "DND", cc.dnd, cc.onToggleDnd, squircle = true)
                }
            }
        }
        // Right: Media card above twin tall VERTICAL Brightness & Volume pill sliders!
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = tokens.glassSurface.copy(alpha = 0.78f),
                modifier = Modifier.fillMaxWidth().height(72.dp).clickable(onClick = cc.onToggleMedia),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (cc.mediaPlaying) "Playing" else "Media",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Icon(if (cc.mediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Toggle media", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VerticalPillSlider(
                    value = brightnessFraction,
                    minValue = 0.25f,
                    icon = Icons.Rounded.Brightness6,
                    contentDesc = "Display brightness preview",
                    onValueChange = onBrightnessChange,
                    modifier = Modifier.weight(1f).fillMaxHeight().testTag("cc_brightness_slider"),
                )
                VerticalPillSlider(
                    value = volumeFraction,
                    minValue = 0f,
                    icon = Icons.Rounded.VolumeUp,
                    contentDesc = "Media volume",
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f).fillMaxHeight().testTag("cc_volume_slider"),
                )
            }
        }
    }

    // Bottom quick toggles grid
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = tokens.glassSurface.copy(alpha = 0.78f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CcCircleBtn(Icons.Rounded.FlashlightOn, "Torch", cc.torch, cc.onToggleTorch, squircle = true)
                CcCircleBtn(Icons.Rounded.DarkMode, if (isDarkAppearance) "Dark" else "Light", isDarkAppearance, onToggleDarkAppearance, squircle = true)
                CcCircleBtn(Icons.Rounded.Lock, "Lock", false, onLockClick, squircle = true)
                CcCircleBtn(Icons.Rounded.Screenshot, "Shot", false, onScreenshotClick, squircle = true)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CcCircleBtn(Icons.Rounded.CameraAlt, "Camera", false, onOpenCameraClick, squircle = true)
                CcCircleBtn(Icons.Rounded.Settings, "Themes", false, onOpenSettingsClick, squircle = true)
                Spacer(Modifier.size(48.dp))
                Spacer(Modifier.size(48.dp))
            }
        }
    }
}

/* ---------------- 2. NOTHING OS — Giant 2x2 Circular Tiles ---------------- */
@Composable
private fun NothingControlCentreLayout(
    cc: CcState,
    volumeFraction: Float,
    brightnessFraction: Float,
    isDarkAppearance: Boolean,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleDarkAppearance: () -> Unit,
    onLockClick: () -> Unit,
    onScreenshotClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenCameraClick: () -> Unit,
) {
    val signalRed = OneOsRepoTokens.BlockLight
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Giant 2x2 Nothing circles
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NothingGiantTile(Icons.Rounded.Wifi, "WI-FI", cc.wifi, cc.onToggleWifi, Modifier.weight(1f).testTag("cc_tile_wifi"))
            NothingGiantTile(Icons.Rounded.Bluetooth, "BLUETOOTH", cc.bt, cc.onToggleBt, Modifier.weight(1f).testTag("cc_tile_bluetooth"))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NothingGiantTile(Icons.Rounded.DoNotDisturbOn, "SILENT / DND", cc.dnd, cc.onToggleDnd, Modifier.weight(1f))
            NothingGiantTile(Icons.Rounded.DarkMode, if (isDarkAppearance) "DARK MODE" else "LIGHT MODE", isDarkAppearance, onToggleDarkAppearance, Modifier.weight(1f))
        }
        // Flat mono sliders
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF141414),
            border = BorderStroke(1.dp, Color(0xFF333333)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("BRIGHTNESS ${(brightnessFraction * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                Slider(
                    value = brightnessFraction,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.25f..1f,
                    colors = SliderDefaults.colors(thumbColor = signalRed, activeTrackColor = Color.White, inactiveTrackColor = Color(0xFF333333)),
                    modifier = Modifier.testTag("cc_brightness_slider"),
                )
                Text("MEDIA VOLUME ${(volumeFraction * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                Slider(
                    value = volumeFraction,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = signalRed, activeTrackColor = Color.White, inactiveTrackColor = Color(0xFF333333)),
                    modifier = Modifier.testTag("cc_volume_slider"),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            CcCircleBtn(Icons.Rounded.FlashlightOn, "TORCH", cc.torch, cc.onToggleTorch, labelColor = Color.White)
            CcCircleBtn(Icons.Rounded.Lock, "LOCK", false, onLockClick, labelColor = Color.White)
            CcCircleBtn(Icons.Rounded.Screenshot, "SHOT", false, onScreenshotClick, labelColor = Color.White)
            CcCircleBtn(Icons.Rounded.Settings, "THEMES", false, onOpenSettingsClick, labelColor = Color.White)
        }
    }
}

/* ---------------- 3. PIXEL / MATERIAL YOU — Top Pill + 2-Col Wide Pills ---------------- */
@Composable
private fun PixelControlCentreLayout(
    cc: CcState,
    volumeFraction: Float,
    brightnessFraction: Float,
    isDarkAppearance: Boolean,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleDarkAppearance: () -> Unit,
    onLockClick: () -> Unit,
    onScreenshotClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenCameraClick: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    // Brightness bar FIRST at the top — iconic Pixel QS!
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = tokens.glassSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Slider(
                value = brightnessFraction,
                onValueChange = onBrightnessChange,
                valueRange = 0.25f..1f,
                modifier = Modifier.weight(1f).testTag("cc_brightness_slider"),
            )
        }
    }

    // 2-column Material You wide pill tiles
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WidePillTile(Icons.Rounded.Wifi, "Internet", if (cc.wifi) "Tap for panel" else "Off", cc.wifi, cc.onToggleWifi, Modifier.weight(1f).testTag("cc_tile_wifi"))
            WidePillTile(Icons.Rounded.Bluetooth, "Bluetooth", if (cc.bt) "Settings" else "Off", cc.bt, cc.onToggleBt, Modifier.weight(1f).testTag("cc_tile_bluetooth"))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WidePillTile(Icons.Rounded.DoNotDisturbOn, "Do Not Disturb", if (cc.dnd) "On" else "Off", cc.dnd, cc.onToggleDnd, Modifier.weight(1f))
            WidePillTile(Icons.Rounded.FlashlightOn, "Flashlight", if (cc.torch) "On" else "Off", cc.torch, cc.onToggleTorch, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WidePillTile(Icons.Rounded.DarkMode, "Dark theme", if (isDarkAppearance) "On" else "Off", isDarkAppearance, onToggleDarkAppearance, Modifier.weight(1f))
            WidePillTile(Icons.Rounded.AirplanemodeActive, "Airplane", if (cc.airplane) "On" else "Off", cc.airplane, cc.onToggleAirplane, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WidePillTile(Icons.Rounded.Screenshot, "Screenshot", "Preview", false, onScreenshotClick, Modifier.weight(1f))
            WidePillTile(Icons.Rounded.Lock, "Lock", "Preview", false, onLockClick, Modifier.weight(1f))
        }
    }

    // Live audio slider + compact actions
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = tokens.glassSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Slider(
                value = volumeFraction,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                modifier = Modifier.weight(1f).testTag("cc_volume_slider"),
            )
            IconButton(onClick = onOpenCameraClick) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = "Camera", tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = onOpenSettingsClick) {
                Icon(Icons.Rounded.Settings, contentDescription = "OS Themes", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/* ---------------- 4. COLOROS / OXYGENOS / ORIGINOS — Bento Cards ---------------- */
@Composable
private fun ColorOsControlCentreLayout(
    cc: CcState,
    volumeFraction: Float,
    brightnessFraction: Float,
    isDarkAppearance: Boolean,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleDarkAppearance: () -> Unit,
    onLockClick: () -> Unit,
    onScreenshotClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenCameraClick: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        WidePillTile(Icons.Rounded.Wifi, "Wi-Fi", if (cc.wifi) "Panel" else "Off", cc.wifi, cc.onToggleWifi, Modifier.weight(1f).testTag("cc_tile_wifi"))
        WidePillTile(Icons.Rounded.Bluetooth, "Bluetooth", if (cc.bt) "Settings" else "Off", cc.bt, cc.onToggleBt, Modifier.weight(1f).testTag("cc_tile_bluetooth"))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(24.dp), color = tokens.glassSurface, modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    CcCircleBtn(Icons.Rounded.DoNotDisturbOn, "DND", cc.dnd, cc.onToggleDnd)
                    CcCircleBtn(Icons.Rounded.FlashlightOn, "Torch", cc.torch, cc.onToggleTorch)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    CcCircleBtn(Icons.Rounded.DarkMode, if (isDarkAppearance) "Dark" else "Light", isDarkAppearance, onToggleDarkAppearance)
                    CcCircleBtn(Icons.Rounded.AirplanemodeActive, "Air", cc.airplane, cc.onToggleAirplane)
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = tokens.glassSurface,
            modifier = Modifier.weight(1f).height(186.dp).clickable(onClick = cc.onToggleMedia),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                Column {
                    Text(if (cc.mediaPlaying) "Focus Loop" else "No Media", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    Text("Tap to preview", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(if (cc.mediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }
    CcHorizontalSlidersCard(brightnessFraction, volumeFraction, onBrightnessChange, onVolumeChange)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        CcCircleBtn(Icons.Rounded.Lock, "Lock", false, onLockClick, labelColor = Color.White)
        CcCircleBtn(Icons.Rounded.Screenshot, "Capture", false, onScreenshotClick, labelColor = Color.White)
        CcCircleBtn(Icons.Rounded.CameraAlt, "Camera", false, onOpenCameraClick, labelColor = Color.White)
        CcCircleBtn(Icons.Rounded.Settings, "Themes", false, onOpenSettingsClick, labelColor = Color.White)
    }
}

/* ---------------- 5. ONE UI — Classic Samsung Quick Panel ---------------- */
@Composable
private fun OneUiControlCentreLayout(
    cc: CcState,
    volumeFraction: Float,
    brightnessFraction: Float,
    isDarkAppearance: Boolean,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleDarkAppearance: () -> Unit,
    onLockClick: () -> Unit,
    onScreenshotClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenCameraClick: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        WidePillTile(Icons.Rounded.Wifi, "Wi-Fi", if (cc.wifi) "Tap for panel" else "Off", cc.wifi, cc.onToggleWifi, Modifier.weight(1f).testTag("cc_tile_wifi"))
        WidePillTile(Icons.Rounded.Bluetooth, "Bluetooth", if (cc.bt) "Settings" else "Off", cc.bt, cc.onToggleBt, Modifier.weight(1f).testTag("cc_tile_bluetooth"))
    }
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = tokens.glassSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CcCircleBtn(Icons.Rounded.DoNotDisturbOn, "DND", cc.dnd, cc.onToggleDnd)
                CcCircleBtn(Icons.Rounded.AirplanemodeActive, "Flight", cc.airplane, cc.onToggleAirplane)
                CcCircleBtn(Icons.Rounded.FlashlightOn, "Torch", cc.torch, cc.onToggleTorch)
                CcCircleBtn(Icons.Rounded.DarkMode, if (isDarkAppearance) "Dark" else "Light", isDarkAppearance, onToggleDarkAppearance)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CcCircleBtn(Icons.Rounded.Lock, "Lock", false, onLockClick)
                CcCircleBtn(Icons.Rounded.Screenshot, "Capture", false, onScreenshotClick)
                CcCircleBtn(Icons.Rounded.CameraAlt, "Camera", false, onOpenCameraClick)
                CcCircleBtn(Icons.Rounded.Settings, "OS Setup", false, onOpenSettingsClick)
            }
        }
    }
    CcHorizontalSlidersCard(brightnessFraction, volumeFraction, onBrightnessChange, onVolumeChange)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = CircleShape,
            color = tokens.glassSurface,
            modifier = Modifier.weight(1f).clickable(onClick = cc.onToggleMedia),
        ) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (cc.mediaPlaying) "Media: On" else "Media Output", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            }
        }
        Surface(
            shape = CircleShape,
            color = tokens.glassSurface,
            modifier = Modifier.weight(1f).clickable(onClick = onOpenSettingsClick),
        ) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Device Themes", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            }
        }
    }
}

/* ---------------- Reusable Control Building Blocks ---------------- */
@Composable
private fun CcHorizontalSlidersCard(
    brightnessFraction: Float,
    volumeFraction: Float,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = tokens.glassSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Slider(
                    value = brightnessFraction,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.25f..1f,
                    modifier = Modifier.weight(1f).testTag("cc_brightness_slider"),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Slider(
                    value = volumeFraction,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    modifier = Modifier.weight(1f).testTag("cc_volume_slider"),
                )
            }
        }
    }
}

@Composable
private fun WidePillTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val bg = if (active) MaterialTheme.colorScheme.primary else tokens.glassSurface
    val fg = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier.height(72.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = title, tint = fg, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun NothingGiantTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (active) Color.White else Color(0xFF141414)
    val fg = if (active) Color(0xFF111111) else Color.White
    Surface(
        modifier = modifier.height(92.dp).clickable(onClick = onClick),
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, if (active) Color.White else Color(0xFF3A3A3A)),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box {
                Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(26.dp))
                if (active) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(OneOsRepoTokens.BlockLight),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun CcCircleBtn(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    squircle: Boolean = false,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    tag: String? = null,
) {
    val tokens = LocalPseudoOsTokens.current
    val bg = if (active) MaterialTheme.colorScheme.primary else tokens.tileBg
    val fg = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .let { if (tag != null) it.testTag(tag) else it },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(if (squircle) RoundedCornerShape(18.dp) else CircleShape)
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = labelColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun VerticalPillSlider(
    value: Float,
    minValue: Float,
    icon: ImageVector,
    contentDesc: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val normalized = ((value - minValue) / (1f - minValue)).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(tokens.glassSurface.copy(alpha = 0.72f))
            .pointerInput(minValue) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    val pct = (1f - (change.position.y / h)).coerceIn(0f, 1f)
                    onValueChange(minValue + pct * (1f - minValue))
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction = normalized.coerceAtLeast(0.08f))
                .background(Color.White.copy(alpha = 0.92f)),
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = Color(0xFF14161A),
            modifier = Modifier
                .padding(bottom = 14.dp)
                .size(22.dp),
        )
    }
}
