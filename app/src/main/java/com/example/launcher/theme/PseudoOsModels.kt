package com.example.launcher.theme

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.example.R
import org.json.JSONObject

/**
 * Complete catalog of OS themes sourced directly from the cloned OneOS repo
 * (app-android/core/model/src/main/kotlin/com/fahadali/oneos/core/model/Images.kt
 * and app-android/app/src/full/res/drawable-nodpi/os_*), plus VYOM_DEFAULT.
 */
enum class PseudoOsProfile(
    val displayName: String,
    val shortBadge: String,
    val tagline: String,
    val androidLabel: String,
    val testedOn: String?,
    val hasGoogleApps: Boolean,
    val supportsDynamicIsland: Boolean,
    val supportsEdgePanel: Boolean,
    @DrawableRes val artworkRes: Int,
    @DrawableRes val headerArtworkRes: Int,
) {
    ONE_UI(
        displayName = "One UI 9.5",
        shortBadge = "ONE",
        tagline = "Samsung's One UI 9.5 (Android 17) from the Galaxy S26 Ultra. Deep rounded cards & edge panel.",
        androidLabel = "Android 17",
        testedOn = "Galaxy S26 Ultra",
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = true,
        artworkRes = R.drawable.os_oneui,
        headerArtworkRes = R.drawable.os_oneui_header,
    ),
    HYPER_OS(
        displayName = "HyperOS 4",
        shortBadge = "HYP",
        tagline = "Xiaomi's system from the Xiaomi 18 Fold. Frosted cards, control center & pill cues.",
        androidLabel = "Android 17",
        testedOn = null,
        hasGoogleApps = false,
        supportsDynamicIsland = true,
        supportsEdgePanel = true,
        artworkRes = R.drawable.os_hyperos,
        headerArtworkRes = R.drawable.os_hyperos_header,
    ),
    HYPER_OS_GLOBAL(
        displayName = "HyperOS 4 Global",
        shortBadge = "HYPG",
        tagline = "Xiaomi's HyperOS 4 global build with Google apps, control center & pill cues.",
        androidLabel = "Android 17",
        testedOn = "Galaxy A36",
        hasGoogleApps = true,
        supportsDynamicIsland = true,
        supportsEdgePanel = true,
        artworkRes = R.drawable.os_hyperos_global,
        headerArtworkRes = R.drawable.os_hyperos_global_header,
    ),
    COLOR_OS(
        displayName = "ColorOS 17",
        shortBadge = "COL",
        tagline = "OPPO's global system from the Find N6 / X9 Ultra, with Live Alerts & Dynamic Island.",
        androidLabel = "Android 17",
        testedOn = "Galaxy Z Fold8 Ultra",
        hasGoogleApps = true,
        supportsDynamicIsland = true,
        supportsEdgePanel = true,
        artworkRes = R.drawable.os_coloros,
        headerArtworkRes = R.drawable.os_coloros_header,
    ),
    OXYGEN_OS(
        displayName = "OxygenOS 16",
        shortBadge = "OXY",
        tagline = "OnePlus's Android 16 system (CPH2745). Crisp fast motion & smart sidebar.",
        androidLabel = "Android 16",
        testedOn = null,
        hasGoogleApps = true,
        supportsDynamicIsland = true,
        supportsEdgePanel = true,
        artworkRes = R.drawable.os_oxygenos,
        headerArtworkRes = R.drawable.os_oxygenos_header,
    ),
    ORIGIN_OS(
        displayName = "OriginOS 7",
        shortBadge = "ORI",
        tagline = "vivo's Android 17 system (PD2609MA) with Dynamic capsule & vivid cards.",
        androidLabel = "Android 17",
        testedOn = "Galaxy Z Fold8 Ultra",
        hasGoogleApps = true,
        supportsDynamicIsland = true,
        supportsEdgePanel = true,
        artworkRes = R.drawable.os_originos,
        headerArtworkRes = R.drawable.os_originos_header,
    ),
    NOTHING_OS(
        displayName = "Nothing OS 5.0",
        shortBadge = "NTH",
        tagline = "Nothing's system from the A024 (Metroid) & Phone (3a). Monochrome dot grid & signal red.",
        androidLabel = "Android 17",
        testedOn = "Galaxy Z Fold8 Ultra",
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_nothing,
        headerArtworkRes = R.drawable.os_nothing_header,
    ),
    PIXEL(
        displayName = "Pixel 11",
        shortBadge = "PXL",
        tagline = "Google's system from the Pixel 11 Fold / Pro & 9 Pro XL, with Material You pills.",
        androidLabel = "Android 17",
        testedOn = "Z Fold (F8U)",
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_pixel,
        headerArtworkRes = R.drawable.os_pixel_header,
    ),
    PIXEL_18(
        displayName = "Pixel 18 DP",
        shortBadge = "P18",
        tagline = "Android 18 Developer Preview with the full Pixel experience, from the Pixel 7 build.",
        androidLabel = "Android 18 DP",
        testedOn = null,
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_pixel18,
        headerArtworkRes = R.drawable.os_pixel18_header,
    ),
    PIXEL_OS(
        displayName = "PixelOS 17",
        shortBadge = "PXOS",
        tagline = "PixelOS (Android 17): the Pixel experience with Google's apps for A-series CPUs.",
        androidLabel = "Android 17",
        testedOn = null,
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_pixelos,
        headerArtworkRes = R.drawable.os_pixelos_header,
    ),
    HELLO_UI(
        displayName = "Hello UI 17",
        shortBadge = "MOTO",
        tagline = "Motorola's Hello UI (Android 17) from the Signature 27 with clean rounded controls.",
        androidLabel = "Android 17",
        testedOn = null,
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_helloui,
        headerArtworkRes = R.drawable.os_helloui_header,
    ),
    LINEAGE_OS(
        displayName = "LineageOS 24",
        shortBadge = "LOS",
        tagline = "LineageOS 24 (Android 17) from the OnePlus 15. Clean stock teal minimalism.",
        androidLabel = "Android 17",
        testedOn = "Galaxy Z Fold8 Ultra",
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_lineage,
        headerArtworkRes = R.drawable.os_lineage_header,
    ),
    EVOLUTION_X(
        displayName = "Evolution X",
        shortBadge = "EVOX",
        tagline = "Evolution X (Android 17): Pixel style with deep customization & vibrant accents.",
        androidLabel = "Android 17",
        testedOn = null,
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_evox,
        headerArtworkRes = R.drawable.os_evox_header,
    ),
    INFINITY_X(
        displayName = "Infinity-X 4.1",
        shortBadge = "INFX",
        tagline = "Project Infinity-X 4.1 custom Android 17 made for the Find X9 Ultra.",
        androidLabel = "Android 17",
        testedOn = "Galaxy Z Fold8 Ultra",
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_infinity,
        headerArtworkRes = R.drawable.os_infinity_header,
    ),
    ANDROID_18(
        displayName = "Android 18 DP",
        shortBadge = "A18",
        tagline = "Android 18 Developer Preview: Google's own GSI build with clean Material base.",
        androidLabel = "Android 18 DP",
        testedOn = null,
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_android18,
        headerArtworkRes = R.drawable.os_android18_header,
    ),
    VYOM_DEFAULT(
        displayName = "VYOM Original",
        shortBadge = "VYOM",
        tagline = "Original dark HUD orb launcher with full accent palettes.",
        androidLabel = "Host",
        testedOn = "Host App",
        hasGoogleApps = true,
        supportsDynamicIsland = false,
        supportsEdgePanel = false,
        artworkRes = R.drawable.os_oneui,
        headerArtworkRes = R.drawable.os_oneui_header,
    ),
    ;

    companion object {
        /** Primary catalog requested for Vyom: 5 core OS themes + 1 default Vyom theme. */
        val vyomCoreProfiles: List<PseudoOsProfile> = listOf(
            ONE_UI,
            HYPER_OS,
            COLOR_OS,
            NOTHING_OS,
            PIXEL,
            VYOM_DEFAULT,
        )

        fun fromRaw(raw: String?): PseudoOsProfile =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
                ?: ONE_UI
    }
}

enum class PseudoOsAppearance(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    ;

    companion object {
        fun fromRaw(raw: String?): PseudoOsAppearance =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
                ?: DARK
    }
}

enum class PseudoOsIconMask(val displayName: String) {
    DEFAULT("Original"),
    SQUIRCLE("Squircle"),
    ROUNDED_SQUARE("Rounded Square"),
    PEBBLE("Pebble"),
    CIRCLE("Circle"),
}

enum class PseudoOsControlStyle {
    VYOM_DECK,
    ONE_UI_SPLIT,
    HYPER_OS_CENTER,
    COLOR_OS_CARDS,
    NOTHING_DOT_TILES,
    PIXEL_PILLS,
}

enum class PseudoOsDrawerStyle {
    VYOM_DEFAULT,
    ONE_UI_PAGED,
    HYPER_OS_VERTICAL,
    COLOR_OS_CATEGORIES,
    NOTHING_MINIMAL,
    PIXEL_ALL_APPS,
}

enum class PseudoOsMotionStyle {
    VYOM_TACTILE,
    ONE_UI_SETTLE,
    HYPER_OS_SPRING,
    COLOR_OS_FLUID,
    NOTHING_CRISP,
    PIXEL_EXPRESSIVE,
}

enum class PseudoOsMiniApp(val title: String) {
    DIALER("Phone"),
    MESSAGES("Messages"),
    GALLERY("Gallery"),
    CLOCK("Clock"),
    CALCULATOR("Calculator"),
    WEATHER("Weather"),
    CAMERA("Camera"),
}

enum class PseudoOsWidgetKind(val displayName: String, val subtitle: String) {
    CLOCK("Clock", "Live time & date card styled for the active OS"),
    BATTERY("Battery", "Real device charge level & charging status"),
    CALENDAR("Calendar", "Today's weekday, date & mini month strip"),
    WEATHER("Weather", "Clean visual weather card (tap to open weather view)"),
}

@Immutable
data class PseudoOsWallpaperSpec(
    val baseStart: Color,
    val baseMiddle: Color,
    val baseEnd: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val accentLine: Color,
    val isLight: Boolean,
)

@Immutable
data class PseudoOsTokens(
    val profile: PseudoOsProfile,
    val isDark: Boolean,
    val lightSystemBars: Boolean,
    val cardShape: Shape,
    val tileShape: Shape,
    val chipShape: Shape,
    val buttonShape: Shape,
    val sheetShape: Shape,
    val dockShape: Shape,
    val iconShape: Shape,
    val iconMask: PseudoOsIconMask,
    val cardRadiusDp: Dp,
    val cardPaddingDp: Dp,
    val cardGapDp: Dp,
    val screenGutterDp: Dp,
    val buttonHeightDp: Dp,
    val cardBorderWidthDp: Dp,
    val cardBorderColor: Color,
    val tileBg: Color,
    val dockBg: Color,
    val dockBorder: Color,
    val statusBarBg: Color,
    val navPillColor: Color,
    val secondaryButtonBg: Color,
    val scrimColor: Color,
    val glassSurface: Color,
    val okText: Color,
    val warnText: Color,
    val blockText: Color,
    val okBg: Color,
    val warnBg: Color,
    val blockBg: Color,
    val controlStyle: PseudoOsControlStyle,
    val drawerStyle: PseudoOsDrawerStyle,
    val motionStyle: PseudoOsMotionStyle,
    val animationDurationMs: Int,
    val springDampingRatio: Float,
    val springStiffness: Float,
    val wallpaper: PseudoOsWallpaperSpec,
    val useDotMatrixOverlay: Boolean,
    val usePillDynamicArea: Boolean,
    val useEdgeSidebar: Boolean,
    val hapticStrength: Float,
)

@Immutable
data class PseudoOsConfig(
    val profile: PseudoOsProfile = PseudoOsProfile.ONE_UI,
    val appearance: PseudoOsAppearance = PseudoOsAppearance.DARK,
    val enableBootOverlay: Boolean = true,
    val enableFakeStatusBar: Boolean = true,
    val enableNavPill: Boolean = true,
    val enableControlCentre: Boolean = true,
    val enableDynamicIsland: Boolean = true,
    val enableEdgePanel: Boolean = true,
    val enableLockPreview: Boolean = true,
    val enableAodStyle: Boolean = true,
    val enableChargingAnim: Boolean = true,
    val enableVolumePopup: Boolean = true,
    val enableBrightnessPopup: Boolean = true,
    val enableOsWallpaper: Boolean = true,
    val enableIconMasking: Boolean = true,
    val enableThemedIconTint: Boolean = false,
    val enableOsAnimations: Boolean = true,
    val enableGlassBlur: Boolean = true,
    val enableSystemSounds: Boolean = false,
    val enableHaptics: Boolean = true,
    val iconPackPackage: String = "",
    val pinnedWidgets: List<PseudoOsWidgetKind> = listOf(
        PseudoOsWidgetKind.CLOCK,
        PseudoOsWidgetKind.BATTERY,
    ),
) {
    val isPseudoOsActive: Boolean
        get() = profile != PseudoOsProfile.VYOM_DEFAULT

    fun toJson(): JSONObject = JSONObject().apply {
        put("profile", profile.name)
        put("appearance", appearance.name)
        put("enableBootOverlay", enableBootOverlay)
        put("enableFakeStatusBar", enableFakeStatusBar)
        put("enableNavPill", enableNavPill)
        put("enableControlCentre", enableControlCentre)
        put("enableDynamicIsland", enableDynamicIsland)
        put("enableEdgePanel", enableEdgePanel)
        put("enableLockPreview", enableLockPreview)
        put("enableAodStyle", enableAodStyle)
        put("enableChargingAnim", enableChargingAnim)
        put("enableVolumePopup", enableVolumePopup)
        put("enableBrightnessPopup", enableBrightnessPopup)
        put("enableOsWallpaper", enableOsWallpaper)
        put("enableIconMasking", enableIconMasking)
        put("enableThemedIconTint", enableThemedIconTint)
        put("enableOsAnimations", enableOsAnimations)
        put("enableGlassBlur", enableGlassBlur)
        put("enableSystemSounds", enableSystemSounds)
        put("enableHaptics", enableHaptics)
        put("iconPackPackage", iconPackPackage)
        put("pinnedWidgets", pinnedWidgets.joinToString(",") { it.name })
    }

    companion object {
        fun fromJson(obj: JSONObject?): PseudoOsConfig {
            if (obj == null) return PseudoOsConfig()
            val widgetsRaw = obj.optString("pinnedWidgets", "CLOCK,BATTERY")
            val parsedWidgets = widgetsRaw
                .split(',')
                .mapNotNull { token ->
                    val cleaned = token.trim()
                    if (cleaned.isEmpty()) null
                    else PseudoOsWidgetKind.entries.firstOrNull { it.name == cleaned }
                }
                .distinct()
            return PseudoOsConfig(
                profile = PseudoOsProfile.fromRaw(obj.optString("profile", PseudoOsProfile.ONE_UI.name)),
                appearance = PseudoOsAppearance.fromRaw(obj.optString("appearance", PseudoOsAppearance.DARK.name)),
                enableBootOverlay = obj.optBoolean("enableBootOverlay", true),
                enableFakeStatusBar = obj.optBoolean("enableFakeStatusBar", true),
                enableNavPill = obj.optBoolean("enableNavPill", true),
                enableControlCentre = obj.optBoolean("enableControlCentre", true),
                enableDynamicIsland = obj.optBoolean("enableDynamicIsland", true),
                enableEdgePanel = obj.optBoolean("enableEdgePanel", true),
                enableLockPreview = obj.optBoolean("enableLockPreview", true),
                enableAodStyle = obj.optBoolean("enableAodStyle", true),
                enableChargingAnim = obj.optBoolean("enableChargingAnim", true),
                enableVolumePopup = obj.optBoolean("enableVolumePopup", true),
                enableBrightnessPopup = obj.optBoolean("enableBrightnessPopup", true),
                enableOsWallpaper = obj.optBoolean("enableOsWallpaper", true),
                enableIconMasking = obj.optBoolean("enableIconMasking", true),
                enableThemedIconTint = obj.optBoolean("enableThemedIconTint", false),
                enableOsAnimations = obj.optBoolean("enableOsAnimations", true),
                enableGlassBlur = obj.optBoolean("enableGlassBlur", true),
                enableSystemSounds = obj.optBoolean("enableSystemSounds", false),
                enableHaptics = obj.optBoolean("enableHaptics", true),
                iconPackPackage = obj.optString("iconPackPackage", ""),
                pinnedWidgets = parsedWidgets.ifEmpty {
                    listOf(PseudoOsWidgetKind.CLOCK, PseudoOsWidgetKind.BATTERY)
                },
            )
        }
    }
}

val LocalPseudoOsTokens = staticCompositionLocalOf<PseudoOsTokens> {
    pseudoOsTokens(profile = PseudoOsProfile.ONE_UI, darkTheme = true)
}

val LocalPseudoOsConfig = staticCompositionLocalOf { PseudoOsConfig() }
