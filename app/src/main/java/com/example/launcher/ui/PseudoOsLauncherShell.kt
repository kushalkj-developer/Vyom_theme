package com.example.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.launcher.ActiveOverlay
import com.example.launcher.PseudoOsUiState
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.PseudoOsAppearance
import com.example.launcher.theme.PseudoOsConfig
import com.example.launcher.theme.PseudoOsMiniApp
import com.example.launcher.theme.PseudoOsProfile
import com.example.launcher.theme.PseudoOsWidgetKind

/**
 * Interactive Pseudo-OS Home Shell powered by:
 * - 5 genuinely distinct OS home & control centre layouts (PseudoOsHomeLayouts + PseudoOsControlCentre)
 * - Real Android 12+ backdrop blur behind overlays (PseudoOsWallpaper)
 * - Real installed device apps + Play-compliant third-party icon pack loader (PseudoOsIconPackLoader)
 */
@Composable
fun PseudoOsLauncherShell(
    state: PseudoOsUiState,
    onSelectProfile: (PseudoOsProfile) -> Unit,
    onSelectAppearance: (PseudoOsAppearance) -> Unit,
    onUpdateConfig: (PseudoOsConfig) -> Unit,
    onToggleDarkLight: () -> Unit,
    onToggleWidget: (PseudoOsWidgetKind) -> Unit,
    onSetOverlay: (ActiveOverlay) -> Unit,
    onSetEdgeExpanded: (Boolean) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onCloseMiniApp: () -> Unit,
    onRemoveRecent: (PseudoOsMiniApp) -> Unit,
    onClearRecents: () -> Unit,
    onBootFinished: () -> Unit,
    onTriggerBootPreview: () -> Unit,
    onTriggerScreenshot: () -> Unit,
    onScreenshotFinished: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearNotifications: () -> Unit,
    onShowToast: (String) -> Unit,
    onBack: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val context = LocalContext.current
    val view = LocalView.current
    val battery = rememberRealBatteryStatus()
    val installedApps = rememberInstalledDeviceApps()
    val config = state.config
    val loadedIconPack = rememberLoadedIconPack(config.iconPackPackage)

    val shouldBlurWallpaper = config.enableGlassBlur && when (state.overlay) {
        ActiveOverlay.CONTROL_CENTRE,
        ActiveOverlay.NOTIFICATIONS,
        ActiveOverlay.RECENTS,
        ActiveOverlay.POWER_MENU,
        ActiveOverlay.WIDGET_PICKER,
        ActiveOverlay.APP_DRAWER,
        -> true
        else -> false
    }
    val blurRadius by animateDpAsState(
        targetValue = if (shouldBlurWallpaper) 24.dp else 0.dp,
        animationSpec = PseudoOsFeedback.tweenSpec(config, tokens),
        label = "wallpaperBlur",
    )

    BackHandler(enabled = state.overlay != ActiveOverlay.NONE || state.activeMiniApp != null || state.edgePanelExpanded) {
        onBack()
    }

    fun tapHaptic() = PseudoOsFeedback.performTap(view, context, config, tokens)

    fun openInstalledApp(packageName: String) {
        tapHaptic()
        if (!launchInstalledApp(context, packageName)) {
            onShowToast("Could not launch app")
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Real OneOS repo OS artwork wallpaper with hardware frosted blur
        if (config.enableOsWallpaper) {
            PseudoOsWallpaper(
                tokens = tokens,
                blurRadius = blurRadius,
            )
        } else {
            Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }

        // 2. Main Home Workspace (distinct layout per OS family)
        Column(modifier = Modifier.fillMaxSize()) {
            if (config.enableFakeStatusBar) {
                PseudoOsStatusBar(
                    battery = battery,
                    notificationCount = state.notifications.size,
                    onOpenNotifications = { tapHaptic(); onSetOverlay(ActiveOverlay.NOTIFICATIONS) },
                    onOpenControlCentre = {
                        tapHaptic()
                        if (config.enableControlCentre) onSetOverlay(ActiveOverlay.CONTROL_CENTRE)
                        else onShowToast("Control Centre disabled in Settings")
                    },
                )
            } else {
                Spacer(Modifier.statusBarsPadding())
            }

            if (tokens.usePillDynamicArea && config.enableDynamicIsland) {
                PseudoOsDynamicIsland(
                    battery = battery,
                    activeLabel = tokens.profile.displayName,
                    onOpenChargingPreview = { tapHaptic(); onSetOverlay(ActiveOverlay.CHARGING) },
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            PseudoOsHomeWorkspace(
                battery = battery,
                pinnedWidgets = config.pinnedWidgets,
                installedApps = installedApps,
                iconPack = loadedIconPack,
                onLaunchInstalledApp = ::openInstalledApp,
                onOpenMiniApp = { app -> tapHaptic(); onOpenMiniApp(app) },
                onOpenOverlay = { ov -> tapHaptic(); onSetOverlay(ov) },
                modifier = Modifier.weight(1f),
            )

            // Persistent OS Dock
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = tokens.dockShape,
                color = tokens.dockBg,
                border = BorderStroke(1.dp, tokens.dockBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DockAppButton(PseudoOsGlyphKind.PHONE, "Phone") { tapHaptic(); onOpenMiniApp(PseudoOsMiniApp.DIALER) }
                    DockAppButton(PseudoOsGlyphKind.MESSAGES, "Messages") { tapHaptic(); onOpenMiniApp(PseudoOsMiniApp.MESSAGES) }
                    DockAppButton(PseudoOsGlyphKind.DRAWER, "Drawer") { tapHaptic(); onSetOverlay(ActiveOverlay.APP_DRAWER) }
                    DockAppButton(PseudoOsGlyphKind.GALLERY, "Gallery") { tapHaptic(); onOpenMiniApp(PseudoOsMiniApp.GALLERY) }
                    DockAppButton(PseudoOsGlyphKind.CAMERA, "Camera") { tapHaptic(); onOpenMiniApp(PseudoOsMiniApp.CAMERA) }
                }
            }

            if (config.enableNavPill) {
                PseudoOsNavPill(
                    onGoHome = {
                        tapHaptic()
                        onCloseMiniApp()
                        onSetOverlay(ActiveOverlay.NONE)
                    },
                    onOpenRecents = {
                        tapHaptic()
                        onSetOverlay(ActiveOverlay.RECENTS)
                    },
                )
            } else {
                Spacer(Modifier.navigationBarsPadding())
            }
        }

        // 3. Edge Panel / Smart Sidebar
        PseudoOsEdgePanel(
            expanded = state.edgePanelExpanded,
            onToggle = onSetEdgeExpanded,
            onLaunchMiniApp = onOpenMiniApp,
            onScreenshotClick = onTriggerScreenshot,
            onLockClick = { onSetOverlay(ActiveOverlay.LOCK_PREVIEW) },
        )

        // 4. Active Mini-App Screen
        AnimatedVisibility(
            visible = state.activeMiniApp != null,
            enter = fadeIn(PseudoOsFeedback.tweenSpec(config, tokens)) + slideInVertically(initialOffsetY = { it / 12 }),
            exit = fadeOut(PseudoOsFeedback.tweenSpec(config, tokens)) + slideOutVertically(targetOffsetY = { it / 12 }),
        ) {
            state.activeMiniApp?.let { app ->
                PseudoOsMiniAppHost(
                    app = app,
                    onClose = onCloseMiniApp,
                    onShowToast = onShowToast,
                )
            }
        }

        // 5. Phase 2 & 3 Overlays (rendered over blurred wallpaper!)
        when (state.overlay) {
            ActiveOverlay.CONTROL_CENTRE -> PseudoOsControlCentre(
                battery = battery,
                volumeFraction = state.volumeFraction,
                brightnessFraction = state.brightnessFraction,
                isDarkAppearance = tokens.isDark,
                onVolumeChange = onVolumeChange,
                onBrightnessChange = onBrightnessChange,
                onToggleDarkAppearance = onToggleDarkLight,
                onLockClick = { onSetOverlay(ActiveOverlay.LOCK_PREVIEW) },
                onScreenshotClick = onTriggerScreenshot,
                onPowerMenuClick = { onSetOverlay(ActiveOverlay.POWER_MENU) },
                onOpenSettingsClick = { onSetOverlay(ActiveOverlay.SETTINGS) },
                onOpenCameraClick = { onOpenMiniApp(PseudoOsMiniApp.CAMERA) },
                onShowToast = onShowToast,
                onDismiss = { onSetOverlay(ActiveOverlay.NONE) },
            )

            ActiveOverlay.NOTIFICATIONS -> PseudoOsNotificationShade(
                notifications = state.notifications,
                onDismissNotification = onDismissNotification,
                onClearAll = onClearNotifications,
                onOpenControlCentre = { onSetOverlay(ActiveOverlay.CONTROL_CENTRE) },
                onDismiss = { onSetOverlay(ActiveOverlay.NONE) },
            )

            ActiveOverlay.APP_DRAWER -> PseudoOsAppDrawer(
                installedApps = installedApps,
                iconPack = loadedIconPack,
                onLaunchInstalledApp = ::openInstalledApp,
                onOpenMiniApp = onOpenMiniApp,
                onOpenOverlay = onSetOverlay,
                onDismiss = { onSetOverlay(ActiveOverlay.NONE) },
            )

            ActiveOverlay.SETTINGS -> SettingsOverlay(
                config = config,
                onSelectProfile = onSelectProfile,
                onSelectAppearance = onSelectAppearance,
                onUpdateConfig = onUpdateConfig,
                onTriggerBootPreview = onTriggerBootPreview,
                onShowToast = onShowToast,
                onDismiss = { onSetOverlay(ActiveOverlay.NONE) },
            )

            ActiveOverlay.WIDGET_PICKER -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.scrimColor.copy(alpha = 0.52f))
                    .clickable { onSetOverlay(ActiveOverlay.NONE) },
                contentAlignment = Alignment.BottomCenter,
            ) {
                PseudoOsWidgetPickerSheet(
                    pinnedWidgets = config.pinnedWidgets,
                    onToggleWidget = onToggleWidget,
                    onOpenSystemWidgets = null,
                    onDismiss = { onSetOverlay(ActiveOverlay.NONE) },
                    modifier = Modifier.navigationBarsPadding(),
                )
            }

            ActiveOverlay.LOCK_PREVIEW -> PseudoOsLockPreviewOverlay(
                battery = battery,
                notifications = state.notifications,
                onUnlock = { onSetOverlay(ActiveOverlay.NONE) },
                onOpenAod = { onSetOverlay(ActiveOverlay.AOD) },
                onOpenCamera = { onOpenMiniApp(PseudoOsMiniApp.CAMERA) },
                onFlashlightHint = { onShowToast("Flashlight preview (hook to Vyom)") },
            )

            ActiveOverlay.AOD -> PseudoOsAodOverlay(
                battery = battery,
                notificationCount = state.notifications.size,
                onWake = { onSetOverlay(ActiveOverlay.LOCK_PREVIEW) },
            )

            ActiveOverlay.CHARGING -> PseudoOsChargingOverlay(
                battery = battery,
                onDismiss = { onSetOverlay(ActiveOverlay.NONE) },
            )

            ActiveOverlay.POWER_MENU -> PseudoOsPowerMenuOverlay(
                onLockPreview = { onSetOverlay(ActiveOverlay.LOCK_PREVIEW) },
                onScreenshotPreview = onTriggerScreenshot,
                onRestartVisual = { onTriggerBootPreview() },
                onPowerOffVisual = {
                    onSetOverlay(ActiveOverlay.NONE)
                    onShowToast("Power off preview (add GLOBAL_ACTION_POWER_DIALOG in Vyom)")
                },
                onEmergencyHint = { onOpenMiniApp(PseudoOsMiniApp.DIALER) },
                onDismiss = { onSetOverlay(ActiveOverlay.NONE) },
            )

            ActiveOverlay.RECENTS -> PseudoOsRecentsSheet(
                recentApps = state.recentApps,
                onOpenApp = onOpenMiniApp,
                onRemoveApp = onRemoveRecent,
                onClearAll = onClearRecents,
                onDismiss = { onSetOverlay(ActiveOverlay.NONE) },
            )

            ActiveOverlay.NONE -> Unit
        }

        // 6. Simulated in-app brightness dimming scrim
        if (state.brightnessFraction < 0.99f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (1f - state.brightnessFraction).coerceIn(0f, 0.72f))),
            )
        }

        // 7. Floating Volume / Brightness Popups & Toast Pill
        PseudoOsPopupsLayer(
            volumePopupVisible = state.volumePopupVisible,
            volumeFraction = state.volumeFraction,
            brightnessPopupVisible = state.brightnessPopupVisible,
            brightnessFraction = state.brightnessFraction,
            toastMessage = state.toastMessage,
        )

        // 8. Screenshot Capture Flash Animation
        PseudoOsScreenshotOverlay(
            triggerId = state.screenshotTriggerId,
            onFinished = onScreenshotFinished,
        )

        // 9. OneOS Splash / Boot Transition Overlay
        PseudoOsBootOverlay(
            profile = state.bootOverlayProfile,
            isDark = tokens.isDark,
            onFinished = onBootFinished,
        )
    }
}

@Composable
private fun DockAppButton(glyphKind: PseudoOsGlyphKind, label: String, onClick: () -> Unit) {
    val tokens = LocalPseudoOsTokens.current
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(tokens.iconShape)
            .clickable(onClick = onClick)
            .testTag("dock_${label.lowercase()}"),
        contentAlignment = Alignment.Center,
    ) {
        PseudoOsStyledAppIcon(
            kind = glyphKind,
            size = 50.dp,
        )
    }
}

@Composable
private fun SettingsOverlay(
    config: PseudoOsConfig,
    onSelectProfile: (PseudoOsProfile) -> Unit,
    onSelectAppearance: (PseudoOsAppearance) -> Unit,
    onUpdateConfig: (PseudoOsConfig) -> Unit,
    onTriggerBootPreview: () -> Unit,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        modifier = Modifier.fillMaxSize().testTag("settings_overlay"),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to home")
                    }
                    Text("OneOS Themes & Settings", style = MaterialTheme.typography.headlineSmall)
                }
                Text(
                    text = "Splash",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onTriggerBootPreview)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = tokens.screenGutterDp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(tokens.cardGapDp),
            ) {
                item {
                    PseudoOsThemePickerSection(
                        config = config,
                        onSelectProfile = onSelectProfile,
                        onSelectAppearance = onSelectAppearance,
                        onUpdateConfig = onUpdateConfig,
                    )
                }
                item {
                    Surface(
                        shape = tokens.cardShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(tokens.cardPaddingDp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text("Backup Config (vyom_launcher_prefs)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "profile=${config.profile.name} • appearance=${config.appearance.name} • iconPack=${config.iconPackPackage.ifBlank { "built-in" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = { onShowToast("Config JSON saved in vyom_launcher_prefs") },
                                shape = tokens.buttonShape,
                                modifier = Modifier.height(tokens.buttonHeightDp),
                            ) {
                                Text("Confirm Saved")
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
