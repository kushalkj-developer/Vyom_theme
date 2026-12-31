package com.example.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.ActiveOverlay
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsControlStyle
import com.example.launcher.theme.PseudoOsMiniApp
import com.example.launcher.theme.PseudoOsWidgetKind
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class OsHomeShortcut(
    val glyphKind: PseudoOsGlyphKind,
    val label: String,
    val testTag: String,
    val action: () -> Unit,
)

@Composable
fun PseudoOsHomeWorkspace(
    battery: RealBatteryStatus,
    pinnedWidgets: List<PseudoOsWidgetKind>,
    installedApps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchInstalledApp: (String) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val shortcuts = remember(onOpenMiniApp, onOpenOverlay) {
        listOf(
            OsHomeShortcut(PseudoOsGlyphKind.THEMES, "Themes", "icon_themes") { onOpenOverlay(ActiveOverlay.SETTINGS) },
            OsHomeShortcut(PseudoOsGlyphKind.WIDGETS, "Widgets", "icon_widgets") { onOpenOverlay(ActiveOverlay.WIDGET_PICKER) },
            OsHomeShortcut(PseudoOsGlyphKind.CALCULATOR, "Calc", "icon_calc") { onOpenMiniApp(PseudoOsMiniApp.CALCULATOR) },
            OsHomeShortcut(PseudoOsGlyphKind.CLOCK, "Clock", "icon_clock") { onOpenMiniApp(PseudoOsMiniApp.CLOCK) },
            OsHomeShortcut(PseudoOsGlyphKind.WEATHER, "Weather", "icon_weather") { onOpenMiniApp(PseudoOsMiniApp.WEATHER) },
            OsHomeShortcut(PseudoOsGlyphKind.LOCK, "Lock", "icon_lock") { onOpenOverlay(ActiveOverlay.LOCK_PREVIEW) },
            OsHomeShortcut(PseudoOsGlyphKind.AOD, "AOD", "icon_aod") { onOpenOverlay(ActiveOverlay.AOD) },
            OsHomeShortcut(PseudoOsGlyphKind.CHARGING, "Charge", "icon_charge") { onOpenOverlay(ActiveOverlay.CHARGING) },
            OsHomeShortcut(PseudoOsGlyphKind.POWER, "Power", "icon_power") { onOpenOverlay(ActiveOverlay.POWER_MENU) },
            OsHomeShortcut(PseudoOsGlyphKind.CONTROLS, "Controls", "icon_controls") { onOpenOverlay(ActiveOverlay.CONTROL_CENTRE) },
            OsHomeShortcut(PseudoOsGlyphKind.GALLERY, "Gallery", "icon_gallery") { onOpenMiniApp(PseudoOsMiniApp.GALLERY) },
            OsHomeShortcut(PseudoOsGlyphKind.PHONE, "Phone", "icon_phone") { onOpenMiniApp(PseudoOsMiniApp.DIALER) },
        )
    }

    val now = rememberCurrentTimeMillis(15_000L)
    val dateObj = remember(now) { Date(now) }
    val hourText = remember(now) { SimpleDateFormat("HH", Locale.getDefault()).format(dateObj) }
    val minText = remember(now) { SimpleDateFormat("mm", Locale.getDefault()).format(dateObj) }
    val fullTime = remember(now) { "$hourText:$minText" }
    val dayDate = remember(now) { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(dateObj) }
    val shortDate = remember(now) { SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(dateObj) }

    when (tokens.controlStyle) {
        PseudoOsControlStyle.ONE_UI_SPLIT -> OneUiHomeLayout(
            fullTime = fullTime,
            dayDate = dayDate,
            battery = battery,
            pinnedWidgets = pinnedWidgets,
            shortcuts = shortcuts,
            installedApps = installedApps,
            iconPack = iconPack,
            onLaunchInstalledApp = onLaunchInstalledApp,
            onOpenMiniApp = onOpenMiniApp,
            onOpenOverlay = onOpenOverlay,
            modifier = modifier,
        )

        PseudoOsControlStyle.HYPER_OS_CENTER -> HyperOsHomeLayout(
            hourText = hourText,
            minText = minText,
            shortDate = shortDate,
            battery = battery,
            pinnedWidgets = pinnedWidgets,
            shortcuts = shortcuts,
            installedApps = installedApps,
            iconPack = iconPack,
            onLaunchInstalledApp = onLaunchInstalledApp,
            onOpenMiniApp = onOpenMiniApp,
            onOpenOverlay = onOpenOverlay,
            modifier = modifier,
        )

        PseudoOsControlStyle.COLOR_OS_CARDS -> ColorOsHomeLayout(
            fullTime = fullTime,
            shortDate = shortDate,
            battery = battery,
            pinnedWidgets = pinnedWidgets,
            shortcuts = shortcuts,
            installedApps = installedApps,
            iconPack = iconPack,
            onLaunchInstalledApp = onLaunchInstalledApp,
            onOpenMiniApp = onOpenMiniApp,
            onOpenOverlay = onOpenOverlay,
            modifier = modifier,
        )

        PseudoOsControlStyle.NOTHING_DOT_TILES -> NothingOsHomeLayout(
            hourText = hourText,
            minText = minText,
            shortDate = shortDate,
            battery = battery,
            pinnedWidgets = pinnedWidgets,
            shortcuts = shortcuts,
            installedApps = installedApps,
            iconPack = iconPack,
            onLaunchInstalledApp = onLaunchInstalledApp,
            onOpenMiniApp = onOpenMiniApp,
            onOpenOverlay = onOpenOverlay,
            modifier = modifier,
        )

        PseudoOsControlStyle.PIXEL_PILLS -> PixelHomeLayout(
            dayDate = dayDate,
            battery = battery,
            pinnedWidgets = pinnedWidgets,
            shortcuts = shortcuts,
            installedApps = installedApps,
            iconPack = iconPack,
            onLaunchInstalledApp = onLaunchInstalledApp,
            onOpenMiniApp = onOpenMiniApp,
            onOpenOverlay = onOpenOverlay,
            modifier = modifier,
        )

        PseudoOsControlStyle.VYOM_DECK -> VyomDefaultHomeLayout(
            fullTime = fullTime,
            shortDate = shortDate,
            battery = battery,
            pinnedWidgets = pinnedWidgets,
            shortcuts = shortcuts,
            installedApps = installedApps,
            iconPack = iconPack,
            onLaunchInstalledApp = onLaunchInstalledApp,
            onOpenMiniApp = onOpenMiniApp,
            onOpenOverlay = onOpenOverlay,
            modifier = modifier,
        )
    }
}

/* ------------------------------------------------------------------ */
/*  1. ONE UI — Reachability top spacer, crisp clock, Finder bottom   */
/* ------------------------------------------------------------------ */
@Composable
private fun OneUiHomeLayout(
    fullTime: String,
    dayDate: String,
    battery: RealBatteryStatus,
    pinnedWidgets: List<PseudoOsWidgetKind>,
    shortcuts: List<OsHomeShortcut>,
    installedApps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchInstalledApp: (String) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val fg = if (tokens.lightSystemBars) Color(0xFF121417) else Color.White

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Generous One UI top header zone (easy thumb reach below)
        item {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.clickable { onOpenMiniApp(PseudoOsMiniApp.CLOCK) }) {
                    Text(
                        text = fullTime,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Light,
                        color = fg,
                        letterSpacing = (-2).sp,
                    )
                    Text(
                        text = "$dayDate  •  ${battery.percent}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = fg.copy(alpha = 0.82f),
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = tokens.glassSurface,
                    border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(1.dp, tokens.cardBorderColor) else null,
                    modifier = Modifier.clickable { onOpenOverlay(ActiveOverlay.SETTINGS) }.testTag("home_switch_os_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = "Switch OS", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("One UI", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Optional extra pinned widgets (skip CLOCK since clock is hero)
        pinnedWidgets.filter { it != PseudoOsWidgetKind.CLOCK }.forEach { widgetKind ->
            item(key = "oneui_w_${widgetKind.name}") {
                PseudoOsWidgetCard(
                    kind = widgetKind,
                    battery = battery,
                    onClick = { handleWidgetTap(widgetKind, onOpenMiniApp, onOpenOverlay) },
                )
            }
        }

        // Squircle 4-column grid
        item {
            OsIconGrid(shortcuts = shortcuts, columns = 4, iconSize = 56.dp, textColor = fg)
        }

        if (installedApps.isNotEmpty()) {
            item(key = "oneui_installed") {
                InstalledAppsStrip(
                    apps = installedApps,
                    iconPack = iconPack,
                    onLaunchApp = onLaunchInstalledApp,
                    onSeeAll = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                    title = "Apps on Device",
                )
            }
        }

        // One UI Finder Pill right above page dots + dock
        item {
            OsPageDots(activeIndex = 0, count = 3, color = fg)
            Spacer(Modifier.height(10.dp))
            OsSearchPill(
                placeholder = "Finder search…",
                onOpenDrawer = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                onOpenThemes = { onOpenOverlay(ActiveOverlay.SETTINGS) },
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  2. HYPEROS — Stacked vertical giant clock + frosted glass grid    */
/* ------------------------------------------------------------------ */
@Composable
private fun HyperOsHomeLayout(
    hourText: String,
    minText: String,
    shortDate: String,
    battery: RealBatteryStatus,
    pinnedWidgets: List<PseudoOsWidgetKind>,
    shortcuts: List<OsHomeShortcut>,
    installedApps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchInstalledApp: (String) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val fg = if (tokens.lightSystemBars) Color(0xFF14161A) else Color.White

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Signature HyperOS centered stacked clock
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMiniApp(PseudoOsMiniApp.CLOCK) }
                    .padding(top = 6.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = hourText,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 64.sp,
                    color = fg,
                )
                Text(
                    text = minText,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Light,
                    lineHeight = 62.sp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = tokens.glassSurface,
                    border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier.clickable { onOpenOverlay(ActiveOverlay.SETTINGS) }.testTag("home_switch_os_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(shortDate, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text("27°", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${battery.percent}%", style = MaterialTheme.typography.labelLarge, color = if (battery.isCharging) tokens.okText else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Frosted 4-column glass grid
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = tokens.glassSurface.copy(alpha = if (tokens.isDark) 0.56f else 0.72f),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = if (tokens.isDark) 0.20f else 0.60f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)) {
                    OsIconGrid(shortcuts = shortcuts, columns = 4, iconSize = 52.dp, textColor = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        pinnedWidgets.filter { it != PseudoOsWidgetKind.CLOCK && it != PseudoOsWidgetKind.WEATHER }.forEach { widgetKind ->
            item(key = "hyper_w_${widgetKind.name}") {
                PseudoOsWidgetCard(
                    kind = widgetKind,
                    battery = battery,
                    onClick = { handleWidgetTap(widgetKind, onOpenMiniApp, onOpenOverlay) },
                )
            }
        }

        if (installedApps.isNotEmpty()) {
            item(key = "hyper_installed") {
                InstalledAppsStrip(
                    apps = installedApps,
                    iconPack = iconPack,
                    onLaunchApp = onLaunchInstalledApp,
                    onSeeAll = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                    title = "Recents & Installed",
                )
            }
        }

        item {
            OsPageDots(activeIndex = 0, count = 3, color = fg)
        }
    }
}

/* ------------------------------------------------------------------ */
/*  3. COLOROS / OXYGENOS / ORIGINOS — Bento Shelf + Battery Ring     */
/* ------------------------------------------------------------------ */
@Composable
private fun ColorOsHomeLayout(
    fullTime: String,
    shortDate: String,
    battery: RealBatteryStatus,
    pinnedWidgets: List<PseudoOsWidgetKind>,
    shortcuts: List<OsHomeShortcut>,
    installedApps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchInstalledApp: (String) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val fg = if (tokens.lightSystemBars) Color(0xFF14161A) else Color.White

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Signature 2-card Bento Shelf header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = tokens.glassSurface,
                    border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(1.dp, tokens.cardBorderColor) else null,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(132.dp)
                        .clickable { onOpenMiniApp(PseudoOsMiniApp.CLOCK) },
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = fullTime,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "$shortDate • 27°",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(132.dp)
                        .clickable { onOpenOverlay(ActiveOverlay.CHARGING) },
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularBatteryGauge(
                            percent = battery.percent,
                            isCharging = battery.isCharging,
                            accent = MaterialTheme.colorScheme.primary,
                            track = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
                            textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            dotted = false,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (battery.isCharging) "Charging" else "Battery",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }

        // Luminous pebble grid
        item {
            OsIconGrid(shortcuts = shortcuts, columns = 4, iconSize = 54.dp, textColor = fg)
        }

        if (installedApps.isNotEmpty()) {
            item(key = "coloros_installed") {
                InstalledAppsStrip(
                    apps = installedApps,
                    iconPack = iconPack,
                    onLaunchApp = onLaunchInstalledApp,
                    onSeeAll = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                    title = "Shelf Apps",
                )
            }
        }

        pinnedWidgets.filter { it == PseudoOsWidgetKind.CALENDAR }.forEach { widgetKind ->
            item(key = "coloros_w_${widgetKind.name}") {
                PseudoOsWidgetCard(
                    kind = widgetKind,
                    battery = battery,
                    onClick = { handleWidgetTap(widgetKind, onOpenMiniApp, onOpenOverlay) },
                )
            }
        }

        item {
            OsSearchPill(
                placeholder = "Global search & themes…",
                onOpenDrawer = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                onOpenThemes = { onOpenOverlay(ActiveOverlay.SETTINGS) },
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  4. NOTHING OS — Dot-matrix clock + red-dot Battery Ring           */
/* ------------------------------------------------------------------ */
@Composable
private fun NothingOsHomeLayout(
    hourText: String,
    minText: String,
    shortDate: String,
    battery: RealBatteryStatus,
    pinnedWidgets: List<PseudoOsWidgetKind>,
    shortcuts: List<OsHomeShortcut>,
    installedApps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchInstalledApp: (String) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val fg = if (tokens.isDark) Color.White else Color(0xFF111111)
    val cardBg = if (tokens.isDark) Color(0xFF121212) else Color.White
    val outline = if (tokens.isDark) Color(0xFF333333) else Color(0xFFD2D2CC)
    val signalRed = OneOsRepoTokens.BlockLight

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Signature Nothing 2-widget row: dot-matrix digital clock + circular dotted battery ring
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, outline),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(142.dp)
                        .clickable { onOpenMiniApp(PseudoOsMiniApp.CLOCK) },
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(signalRed),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "NOTHING OS",
                                style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.7f),
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = hourText,
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Bold,
                                color = fg,
                            )
                            Text(
                                text = ":",
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Bold,
                                color = signalRed,
                                modifier = Modifier.padding(horizontal = 2.dp),
                            )
                            Text(
                                text = minText,
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Light,
                                color = fg,
                            )
                        }
                        Text(
                            text = shortDate.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = fg.copy(alpha = 0.65f),
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = cardBg,
                    border = BorderStroke(1.dp, outline),
                    modifier = Modifier
                        .size(142.dp)
                        .clickable { onOpenOverlay(ActiveOverlay.CHARGING) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularBatteryGauge(
                            percent = battery.percent,
                            isCharging = battery.isCharging,
                            accent = if (battery.isCharging || battery.percent <= 20) signalRed else fg,
                            track = outline,
                            textColor = fg,
                            dotted = true,
                            sizeDp = 96.dp,
                        )
                    }
                }
            }
        }

        // Monochrome Nothing icon grid
        item {
            OsIconGrid(shortcuts = shortcuts, columns = 4, iconSize = 54.dp, textColor = fg)
        }

        if (installedApps.isNotEmpty()) {
            item(key = "nothing_installed") {
                InstalledAppsStrip(
                    apps = installedApps,
                    iconPack = iconPack,
                    onLaunchApp = onLaunchInstalledApp,
                    onSeeAll = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                    title = "INSTALLED APPS",
                )
            }
        }

        // Stark outlined search pill
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenOverlay(ActiveOverlay.APP_DRAWER) }
                    .testTag("home_search_bar"),
                shape = CircleShape,
                color = cardBg,
                border = BorderStroke(1.dp, outline),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(signalRed))
                        Spacer(Modifier.width(10.dp))
                        Text("SEARCH APPS", style = MaterialTheme.typography.labelLarge, color = fg.copy(alpha = 0.72f))
                    }
                    IconButton(onClick = { onOpenOverlay(ActiveOverlay.SETTINGS) }, modifier = Modifier.testTag("home_switch_os_button")) {
                        Icon(Icons.Rounded.Palette, contentDescription = "Switch OS", tint = fg)
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  5. PIXEL / MATERIAL YOU — At a Glance + bottom search bar         */
/* ------------------------------------------------------------------ */
@Composable
private fun PixelHomeLayout(
    dayDate: String,
    battery: RealBatteryStatus,
    pinnedWidgets: List<PseudoOsWidgetKind>,
    shortcuts: List<OsHomeShortcut>,
    installedApps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchInstalledApp: (String) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val fg = if (tokens.lightSystemBars) Color(0xFF14161A) else Color.White

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Iconic Pixel "At a Glance" — borderless, open over wallpaper!
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.clickable { onOpenMiniApp(PseudoOsMiniApp.WEATHER) }) {
                    Text(
                        text = dayDate,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Medium,
                        color = fg,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "27° Clear",
                            style = MaterialTheme.typography.bodyMedium,
                            color = fg.copy(alpha = 0.88f),
                        )
                        Text("•", color = fg.copy(alpha = 0.5f))
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = if (battery.isCharging) tokens.okText else fg.copy(alpha = 0.82f), modifier = Modifier.size(16.dp))
                        Text(
                            text = "${battery.percent}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = fg.copy(alpha = 0.88f),
                        )
                    }
                }
                IconButton(
                    onClick = { onOpenOverlay(ActiveOverlay.SETTINGS) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tokens.glassSurface)
                        .testTag("home_switch_os_button"),
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = "Switch OS", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Open airy circular icon grid
        item {
            Spacer(Modifier.height(4.dp))
            OsIconGrid(shortcuts = shortcuts, columns = 4, iconSize = 56.dp, textColor = fg)
        }

        pinnedWidgets.filter { it == PseudoOsWidgetKind.CALENDAR }.forEach { widgetKind ->
            item(key = "pixel_w_${widgetKind.name}") {
                PseudoOsWidgetCard(
                    kind = widgetKind,
                    battery = battery,
                    onClick = { handleWidgetTap(widgetKind, onOpenMiniApp, onOpenOverlay) },
                )
            }
        }

        if (installedApps.isNotEmpty()) {
            item(key = "pixel_installed") {
                InstalledAppsStrip(
                    apps = installedApps,
                    iconPack = iconPack,
                    onLaunchApp = onLaunchInstalledApp,
                    onSeeAll = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                    title = "Suggested & Installed",
                )
            }
        }

        // Signature Pixel bottom Search bar right above dock
        item {
            OsSearchPill(
                placeholder = "Search apps, OS tools & more",
                onOpenDrawer = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                onOpenThemes = { onOpenOverlay(ActiveOverlay.SETTINGS) },
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  6. VYOM DEFAULT — Original dark HUD orb + app launcher layout     */
/* ------------------------------------------------------------------ */
@Composable
private fun VyomDefaultHomeLayout(
    fullTime: String,
    shortDate: String,
    battery: RealBatteryStatus,
    pinnedWidgets: List<PseudoOsWidgetKind>,
    shortcuts: List<OsHomeShortcut>,
    installedApps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchInstalledApp: (String) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Vyom HUD top card with orb placeholder slot (wire to Vyom AI Agent inside Vyom repo)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenOverlay(ActiveOverlay.SETTINGS) }
                    .testTag("home_switch_os_button"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "VYOM DEFAULT",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$shortDate • ${battery.percent}% • Tap to switch OS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Text(
                        text = fullTime,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        pinnedWidgets.filter { it != PseudoOsWidgetKind.CLOCK }.forEach { widgetKind ->
            item(key = "vyom_w_${widgetKind.name}") {
                PseudoOsWidgetCard(
                    kind = widgetKind,
                    battery = battery,
                    onClick = { handleWidgetTap(widgetKind, onOpenMiniApp, onOpenOverlay) },
                )
            }
        }

        item {
            OsIconGrid(shortcuts = shortcuts, columns = 4, iconSize = 52.dp, textColor = MaterialTheme.colorScheme.onBackground)
        }

        if (installedApps.isNotEmpty()) {
            item(key = "vyom_installed") {
                InstalledAppsStrip(
                    apps = installedApps,
                    iconPack = iconPack,
                    onLaunchApp = onLaunchInstalledApp,
                    onSeeAll = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                    title = "Launcher Apps",
                )
            }
        }

        item {
            OsSearchPill(
                placeholder = "Search apps & OS themes…",
                onOpenDrawer = { onOpenOverlay(ActiveOverlay.APP_DRAWER) },
                onOpenThemes = { onOpenOverlay(ActiveOverlay.SETTINGS) },
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Shared Helpers                                                     */
/* ------------------------------------------------------------------ */
@Composable
private fun OsIconGrid(
    shortcuts: List<OsHomeShortcut>,
    columns: Int,
    iconSize: androidx.compose.ui.unit.Dp,
    textColor: Color,
) {
    val tokens = LocalPseudoOsTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        shortcuts.chunked(columns).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                row.forEach { sc ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(tokens.tileShape)
                            .clickable(onClick = sc.action)
                            .padding(vertical = 6.dp)
                            .testTag(sc.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PseudoOsStyledAppIcon(
                            kind = sc.glyphKind,
                            size = iconSize,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = sc.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InstalledAppsStrip(
    apps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchApp: (String) -> Unit,
    onSeeAll: () -> Unit,
    title: String,
) {
    val tokens = LocalPseudoOsTokens.current
    val previewApps = remember(apps) { apps.take(12) }

    Surface(
        shape = tokens.cardShape,
        color = tokens.glassSurface,
        border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
        modifier = Modifier.fillMaxWidth().testTag("home_installed_apps_card"),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "$title (${apps.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onSeeAll)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("home_installed_see_all"),
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(previewApps, key = { it.packageName }) { app ->
                    Column(
                        modifier = Modifier
                            .width(68.dp)
                            .clip(tokens.tileShape)
                            .clickable { onLaunchApp(app.packageName) }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("home_installed_${app.packageName}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        InstalledAppIconBadge(app = app, size = 48.dp, iconPack = iconPack)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OsSearchPill(
    placeholder: String,
    onOpenDrawer: () -> Unit,
    onOpenThemes: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDrawer)
            .testTag("home_search_bar"),
        shape = CircleShape,
        color = tokens.glassSurface,
        border = BorderStroke(1.dp, tokens.dockBorder),
    ) {
        Row(
            modifier = Modifier.padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onOpenThemes) {
                Icon(Icons.Rounded.Widgets, contentDescription = "Open OS themes", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun OsPageDots(activeIndex: Int, count: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { idx ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(width = if (idx == activeIndex) 16.dp else 6.dp, height = 6.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = if (idx == activeIndex) 0.92f else 0.35f)),
            )
        }
    }
}

@Composable
private fun CircularBatteryGauge(
    percent: Int,
    isCharging: Boolean,
    accent: Color,
    track: Color,
    textColor: Color,
    dotted: Boolean,
    sizeDp: androidx.compose.ui.unit.Dp = 72.dp,
) {
    Box(modifier = Modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(sizeDp)) {
            if (dotted) {
                val totalDots = 24
                val filledDots = ((percent / 100f) * totalDots).toInt().coerceIn(0, totalDots)
                val radius = this.size.minDimension / 2f - 6.dp.toPx()
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                for (i in 0 until totalDots) {
                    val angle = (-90.0 + (360.0 / totalDots) * i) * PI / 180.0
                    val x = center.x + (radius * cos(angle)).toFloat()
                    val y = center.y + (radius * sin(angle)).toFloat()
                    drawCircle(
                        color = if (i < filledDots) accent else track,
                        radius = if (i < filledDots) 2.8.dp.toPx() else 2.dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            } else {
                val stroke = 6.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
                drawArc(
                    color = track,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = (percent / 100f) * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = if (isCharging) "⚡$percent" else "$percent%",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = textColor,
        )
    }
}

private fun handleWidgetTap(
    kind: PseudoOsWidgetKind,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
) {
    when (kind) {
        PseudoOsWidgetKind.CLOCK -> onOpenMiniApp(PseudoOsMiniApp.CLOCK)
        PseudoOsWidgetKind.BATTERY -> onOpenOverlay(ActiveOverlay.CHARGING)
        PseudoOsWidgetKind.WEATHER -> onOpenMiniApp(PseudoOsMiniApp.WEATHER)
        PseudoOsWidgetKind.CALENDAR -> onOpenOverlay(ActiveOverlay.WIDGET_PICKER)
    }
}
