package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.launcher.PseudoOsShowcaseViewModel
import com.example.launcher.ui.PseudoOsLauncherShell
import com.example.ui.theme.PseudoOsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: PseudoOsShowcaseViewModel = viewModel()
            val state by vm.state.collectAsStateWithLifecycle()

            PseudoOsTheme(pseudoOsConfig = state.config) {
                PseudoOsLauncherShell(
                    state = state,
                    onSelectProfile = vm::selectProfile,
                    onSelectAppearance = vm::selectAppearance,
                    onUpdateConfig = vm::updateConfig,
                    onToggleDarkLight = vm::toggleDarkLight,
                    onToggleWidget = vm::toggleWidget,
                    onSetOverlay = vm::setOverlay,
                    onSetEdgeExpanded = vm::setEdgePanelExpanded,
                    onOpenMiniApp = vm::openMiniApp,
                    onCloseMiniApp = vm::closeMiniApp,
                    onRemoveRecent = vm::removeRecentApp,
                    onClearRecents = vm::clearRecentApps,
                    onBootFinished = vm::onBootOverlayFinished,
                    onTriggerBootPreview = vm::triggerBootPreview,
                    onTriggerScreenshot = vm::triggerScreenshot,
                    onScreenshotFinished = vm::onScreenshotFinished,
                    onVolumeChange = vm::setVolume,
                    onBrightnessChange = vm::setBrightness,
                    onDismissNotification = vm::dismissNotification,
                    onClearNotifications = vm::clearAllNotifications,
                    onShowToast = vm::showToast,
                    onBack = vm::handleBack,
                )
            }
        }
    }
}
