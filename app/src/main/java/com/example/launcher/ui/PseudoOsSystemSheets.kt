package com.example.launcher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsControlStyle
import com.example.launcher.theme.PseudoOsMiniApp
import kotlinx.coroutines.delay

/**
 * OS-specific Power Menu overlay:
 * - HYPER_OS: Centered tall white/glass capsule slider bar style
 * - NOTHING_OS: Vertical stark monochrome pill list with Signal Red accent
 * - ONE_UI / COLOR_OS / PIXEL / VYOM_DEFAULT: 2x2 action grid + Emergency pill
 */
@Composable
fun PseudoOsPowerMenuOverlay(
    onLockPreview: () -> Unit,
    onScreenshotPreview: () -> Unit,
    onRestartVisual: () -> Unit,
    onPowerOffVisual: () -> Unit,
    onEmergencyHint: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val isNothing = tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES
    val isHyper = tokens.controlStyle == PseudoOsControlStyle.HYPER_OS_CENTER

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .testTag("power_menu_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (isNothing) "POWER MENU" else "${tokens.profile.displayName} Power",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )

            when {
                isHyper -> {
                    // Iconic Xiaomi HyperOS tall capsule
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier.width(120.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(22.dp),
                        ) {
                            IconButton(
                                onClick = onPowerOffVisual,
                                modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFFF5F57)).testTag("power_off_button"),
                            ) {
                                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = "Power off", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            IconButton(
                                onClick = onRestartVisual,
                                modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF33C759)).testTag("power_restart_button"),
                            ) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = "Restart", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            IconButton(
                                onClick = onLockPreview,
                                modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.24f)).testTag("power_lock_button"),
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Lock preview", tint = Color.White)
                            }
                        }
                    }
                }

                isNothing -> {
                    // Stark Nothing monochrome vertical pills
                    PowerListPill(Icons.Rounded.PowerSettingsNew, "POWER OFF", OneOsRepoTokens.BlockLight, onPowerOffVisual, "power_off_button")
                    PowerListPill(Icons.Rounded.RestartAlt, "RESTART", Color.White, onRestartVisual, "power_restart_button")
                    PowerListPill(Icons.Rounded.Lock, "LOCK PREVIEW", Color.White, onLockPreview, "power_lock_button")
                    PowerListPill(Icons.Rounded.Screenshot, "SCREENSHOT", Color.White, onScreenshotPreview, "power_screenshot_button")
                    PowerListPill(Icons.Rounded.Emergency, "EMERGENCY DIALER", OneOsRepoTokens.BlockLight, onEmergencyHint, "power_emergency_button")
                }

                else -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PowerActionTile(Icons.Rounded.PowerSettingsNew, "Power Off", Color(0xFFFF5F57), onPowerOffVisual, Modifier.weight(1f).testTag("power_off_button"))
                        PowerActionTile(Icons.Rounded.RestartAlt, "Restart", Color(0xFF33C759), onRestartVisual, Modifier.weight(1f).testTag("power_restart_button"))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PowerActionTile(Icons.Rounded.Lock, "Lock Preview", MaterialTheme.colorScheme.primary, onLockPreview, Modifier.weight(1f).testTag("power_lock_button"))
                        PowerActionTile(Icons.Rounded.Screenshot, "Screenshot", MaterialTheme.colorScheme.tertiary, onScreenshotPreview, Modifier.weight(1f).testTag("power_screenshot_button"))
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF3D1618),
                        border = BorderStroke(1.dp, Color(0xFFFF5F57).copy(alpha = 0.45f)),
                        modifier = Modifier.clip(CircleShape).clickable(onClick = onEmergencyHint).testTag("power_emergency_button"),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Emergency, contentDescription = null, tint = Color(0xFFFF8F8A))
                            Text("Emergency Call (Dialer)", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PowerListPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFF141414),
        border = BorderStroke(1.dp, if (accent == OneOsRepoTokens.BlockLight) OneOsRepoTokens.BlockLight else Color(0xFF3A3A3A)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(icon, contentDescription = label, tint = accent)
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun PowerActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        modifier = modifier.height(104.dp).clickable(onClick = onClick),
        shape = tokens.cardShape,
        color = tokens.glassSurface,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = accent)
            }
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/**
 * OS-specific Recent Apps Overview:
 * - HYPER_OS: Iconic 2-column vertical scrolling card grid + circular X clear button
 * - NOTHING_OS: Outlined monochrome horizontal cards with red close badge
 * - ONE_UI / COLOR_OS / PIXEL / VYOM_DEFAULT: Horizontal overview cards
 */
@Composable
fun PseudoOsRecentsSheet(
    recentApps: List<PseudoOsMiniApp>,
    onOpenApp: (PseudoOsMiniApp) -> Unit,
    onRemoveApp: (PseudoOsMiniApp) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val isHyper = tokens.controlStyle == PseudoOsControlStyle.HYPER_OS_CENTER
    val isNothing = tokens.controlStyle == PseudoOsControlStyle.NOTHING_DOT_TILES

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isNothing) Color(0xEB070707) else Color.Black.copy(alpha = 0.34f))
            .clickable(onClick = onDismiss)
            .testTag("recents_overlay"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(if (isNothing) "RECENTS" else "Recent Apps", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text("${tokens.profile.displayName} • ${recentApps.size} open", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("recents_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close recents", tint = Color.White)
                }
            }

            if (recentApps.isEmpty()) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = Color.White.copy(alpha = 0.55f), modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("No recent apps open", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Open Phone, Calculator, Camera, etc. to preview here.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.65f))
                }
            } else if (isHyper) {
                // Iconic Xiaomi HyperOS 2-column vertical card grid!
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) {
                    items(recentApps, key = { it.name }) { app ->
                        RecentPreviewCard(
                            app = app,
                            isNothing = false,
                            onOpen = { onOpenApp(app) },
                            onRemove = { onRemoveApp(app) },
                            modifier = Modifier.fillMaxWidth().height(230.dp),
                        )
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(recentApps, key = { it.name }) { app ->
                        RecentPreviewCard(
                            app = app,
                            isNothing = isNothing,
                            onOpen = { onOpenApp(app) },
                            onRemove = { onRemoveApp(app) },
                            modifier = Modifier.width(220.dp).height(320.dp),
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                if (isHyper) {
                    IconButton(
                        onClick = onClearAll,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .testTag("recents_clear_all_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close all", tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                } else {
                    Button(
                        onClick = onClearAll,
                        shape = tokens.buttonShape,
                        modifier = Modifier.height(tokens.buttonHeightDp).testTag("recents_clear_all_button"),
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isNothing) "CLEAR ALL" else "Close all")
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentPreviewCard(
    app: PseudoOsMiniApp,
    isNothing: Boolean,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        modifier = modifier
            .clickable(onClick = onOpen)
            .testTag("recent_card_${app.name.lowercase()}"),
        shape = if (isNothing) RoundedCornerShape(24.dp) else tokens.cardShape,
        color = if (isNothing) Color(0xFF141414) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isNothing) Color(0xFF3A3A3A) else MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 8.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isNothing) Color(0xFF1E1E1E) else tokens.tileBg)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isNothing) app.title.uppercase() else app.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isNothing) Color.White else MaterialTheme.colorScheme.onSurface,
                )
                IconButton(onClick = onRemove) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Dismiss ${app.title}",
                        tint = if (isNothing) OneOsRepoTokens.BlockLight else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isNothing) Color(0xFF0A0A0A) else MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = app.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isNothing) Color.White else MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tap to resume",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isNothing) Color.White.copy(alpha = 0.55f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Screenshot capture flash & floating bottom-left thumbnail animation.
 */
@Composable
fun PseudoOsScreenshotOverlay(
    triggerId: Long,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = triggerId > 0L
    LaunchedEffect(triggerId) {
        if (active) {
            delay(1450L)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = active,
        enter = fadeIn(tween(80)),
        exit = fadeOut(tween(260)),
        modifier = modifier.fillMaxSize(),
    ) {
        val tokens = LocalPseudoOsTokens.current
        Box(modifier = Modifier.fillMaxSize().testTag("screenshot_overlay")) {
            Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.22f)))
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(start = 20.dp, bottom = 88.dp),
                shape = tokens.tileShape,
                color = tokens.glassSurface,
                border = BorderStroke(2.dp, Color.White),
                tonalElevation = 10.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Screenshot, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("Capture Preview", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text("Hook to Accessibility in Vyom", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
