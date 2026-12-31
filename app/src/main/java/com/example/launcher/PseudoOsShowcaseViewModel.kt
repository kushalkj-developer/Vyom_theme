package com.example.launcher

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.launcher.theme.PseudoOsAppearance
import com.example.launcher.theme.PseudoOsConfig
import com.example.launcher.theme.PseudoOsMiniApp
import com.example.launcher.theme.PseudoOsPrefs
import com.example.launcher.theme.PseudoOsProfile
import com.example.launcher.theme.PseudoOsWidgetKind
import com.example.launcher.ui.PseudoOsFeedback
import com.example.launcher.ui.PseudoOsNotificationItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveOverlay {
    NONE,
    CONTROL_CENTRE,
    NOTIFICATIONS,
    APP_DRAWER,
    SETTINGS,
    WIDGET_PICKER,
    LOCK_PREVIEW,
    AOD,
    CHARGING,
    POWER_MENU,
    RECENTS,
}

data class PseudoOsUiState(
    val config: PseudoOsConfig = PseudoOsConfig(),
    val overlay: ActiveOverlay = ActiveOverlay.NONE,
    val activeMiniApp: PseudoOsMiniApp? = null,
    val recentApps: List<PseudoOsMiniApp> = emptyList(),
    val edgePanelExpanded: Boolean = false,
    val bootOverlayProfile: PseudoOsProfile? = null,
    val screenshotTriggerId: Long = 0L,
    val volumeFraction: Float = 0.5f,
    val brightnessFraction: Float = 1.0f,
    val volumePopupVisible: Boolean = false,
    val brightnessPopupVisible: Boolean = false,
    val toastMessage: String? = null,
    val notifications: List<PseudoOsNotificationItem> = defaultPreviewNotifications(),
)

private fun defaultPreviewNotifications(): List<PseudoOsNotificationItem> = listOf(
    PseudoOsNotificationItem(
        id = "n1",
        appName = "OneOS Theme Engine",
        title = "15 OS assets loaded from repo",
        body = "Switch between One UI 9.5, HyperOS 4, ColorOS 17, Nothing OS 5.0, Pixel 11 & more.",
        timeLabel = "now",
        isLiveFromListener = false,
    ),
    PseudoOsNotificationItem(
        id = "n2",
        appName = "Vyom Persistence",
        title = "Saved in vyom_launcher_prefs",
        body = "Your theme is stored safely under launcher_config_json -> pseudoOsConfig.",
        timeLabel = "2m",
        isLiveFromListener = false,
    ),
)

class PseudoOsShowcaseViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val _state = MutableStateFlow(
        PseudoOsUiState(
            config = PseudoOsPrefs.load(appContext),
            volumeFraction = PseudoOsFeedback.getMusicVolumeFraction(appContext),
        ),
    )
    val state: StateFlow<PseudoOsUiState> = _state.asStateFlow()

    private var toastJob: Job? = null
    private var volumePopupJob: Job? = null
    private var brightnessPopupJob: Job? = null

    fun updateConfig(next: PseudoOsConfig) {
        PseudoOsPrefs.save(appContext, next)
        _state.update { it.copy(config = next) }
    }

    fun selectProfile(profile: PseudoOsProfile) {
        val current = _state.value.config
        if (current.profile == profile) return
        val next = current.copy(profile = profile)
        PseudoOsPrefs.save(appContext, next)
        _state.update {
            it.copy(
                config = next,
                bootOverlayProfile = if (next.enableBootOverlay) profile else null,
                edgePanelExpanded = false,
            )
        }
        showToast("Switched to ${profile.displayName}")
    }

    fun selectAppearance(appearance: PseudoOsAppearance) {
        updateConfig(_state.value.config.copy(appearance = appearance))
    }

    fun toggleDarkLight() {
        val next = if (_state.value.config.appearance == PseudoOsAppearance.LIGHT) {
            PseudoOsAppearance.DARK
        } else {
            PseudoOsAppearance.LIGHT
        }
        selectAppearance(next)
        showToast("${next.displayName} mode active")
    }

    fun toggleWidget(kind: PseudoOsWidgetKind) {
        val current = _state.value.config.pinnedWidgets
        val updated = if (current.contains(kind)) {
            current.filterNot { it == kind }
        } else {
            current + kind
        }
        updateConfig(_state.value.config.copy(pinnedWidgets = updated))
    }

    fun setOverlay(overlay: ActiveOverlay) {
        _state.update { it.copy(overlay = overlay, edgePanelExpanded = false) }
    }

    fun setEdgePanelExpanded(expanded: Boolean) {
        _state.update { it.copy(edgePanelExpanded = expanded) }
    }

    fun openMiniApp(app: PseudoOsMiniApp) {
        _state.update { s ->
            val recents = (listOf(app) + s.recentApps.filterNot { it == app }).take(7)
            s.copy(
                activeMiniApp = app,
                recentApps = recents,
                overlay = ActiveOverlay.NONE,
                edgePanelExpanded = false,
            )
        }
    }

    fun closeMiniApp() {
        _state.update { it.copy(activeMiniApp = null) }
    }

    fun removeRecentApp(app: PseudoOsMiniApp) {
        _state.update { s -> s.copy(recentApps = s.recentApps.filterNot { it == app }) }
    }

    fun clearRecentApps() {
        _state.update { it.copy(recentApps = emptyList()) }
        showToast("Recent apps cleared")
    }

    fun onBootOverlayFinished() {
        _state.update { it.copy(bootOverlayProfile = null) }
    }

    fun triggerBootPreview() {
        _state.update { it.copy(bootOverlayProfile = it.config.profile, overlay = ActiveOverlay.NONE) }
    }

    fun triggerScreenshot() {
        _state.update {
            it.copy(
                overlay = ActiveOverlay.NONE,
                screenshotTriggerId = System.currentTimeMillis(),
            )
        }
    }

    fun onScreenshotFinished() {
        _state.update { it.copy(screenshotTriggerId = 0L) }
    }

    fun setVolume(fraction: Float) {
        val applied = PseudoOsFeedback.setMusicVolumeFraction(appContext, fraction)
        _state.update {
            it.copy(
                volumeFraction = applied,
                volumePopupVisible = it.config.enableVolumePopup,
            )
        }
        volumePopupJob?.cancel()
        volumePopupJob = viewModelScope.launch {
            delay(1300L)
            _state.update { it.copy(volumePopupVisible = false) }
        }
    }

    fun setBrightness(fraction: Float) {
        val clamped = fraction.coerceIn(0.25f, 1f)
        _state.update {
            it.copy(
                brightnessFraction = clamped,
                brightnessPopupVisible = it.config.enableBrightnessPopup,
            )
        }
        brightnessPopupJob?.cancel()
        brightnessPopupJob = viewModelScope.launch {
            delay(1100L)
            _state.update { it.copy(brightnessPopupVisible = false) }
        }
    }

    fun dismissNotification(id: String) {
        _state.update { s -> s.copy(notifications = s.notifications.filterNot { it.id == id }) }
    }

    fun clearAllNotifications() {
        _state.update { it.copy(notifications = emptyList()) }
        showToast("Notifications cleared")
    }

    fun showToast(message: String) {
        _state.update { it.copy(toastMessage = message) }
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(2000L)
            _state.update { it.copy(toastMessage = null) }
        }
    }

    fun handleBack(): Boolean {
        val s = _state.value
        return when {
            s.edgePanelExpanded -> { setEdgePanelExpanded(false); true }
            s.activeMiniApp != null -> { closeMiniApp(); true }
            s.overlay != ActiveOverlay.NONE -> { setOverlay(ActiveOverlay.NONE); true }
            else -> false
        }
    }
}
