package com.example.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsAppearance
import com.example.launcher.theme.PseudoOsConfig
import com.example.launcher.theme.PseudoOsProfile

/**
 * Faithful OneOS repo UI (`home_hero.xml`, `oneos_check_tile.xml`, `systems_card.xml`, `oneos_row.xml`)
 * presenting the 5 core OS themes + 1 Vyom Default theme prominently, with an optional expandable
 * drawer for the remaining OneOS repo variants.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PseudoOsThemePickerSection(
    config: PseudoOsConfig,
    onSelectProfile: (PseudoOsProfile) -> Unit,
    onSelectAppearance: (PseudoOsAppearance) -> Unit,
    onUpdateConfig: (PseudoOsConfig) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val active = config.profile
    var showMoreBuilds by remember { mutableStateOf(false) }
    val coreProfiles = remember { PseudoOsProfile.vyomCoreProfiles }
    val extraProfiles = remember { PseudoOsProfile.entries.filterNot { it in coreProfiles } }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.cardGapDp),
    ) {
        // 1. home_hero.xml — 28dp rounded OS artwork card + centered overline, big title, subtitle
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(if (tokens.isDark) OneOsRepoTokens.CardDark else OneOsRepoTokens.PageLight),
            ) {
                if (active == PseudoOsProfile.VYOM_DEFAULT) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFF2B210B), OneOsRepoTokens.PrebootDark),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
                                    ),
                                ),
                        )
                    }
                } else {
                    Image(
                        painter = painterResource(id = active.headerArtworkRes),
                        contentDescription = active.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.48f)),
                            ),
                        ),
                )
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.56f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                ) {
                    Text(
                        text = if (active == PseudoOsProfile.VYOM_DEFAULT) "DEFAULT" else active.androidLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "VYOM  •  ONEOS THEME ENGINE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = active.displayName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = active.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }

        // 2. oneos_check_tile.xml — 2-column readiness/status tiles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OneOsCheckTile(
                icon = Icons.Rounded.Tune,
                title = "Appearance",
                value = "${config.appearance.displayName} • ${tokens.iconMask.displayName}",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            OneOsCheckTile(
                icon = Icons.Rounded.Shield,
                title = "Launcher Safe",
                value = "Saved in vyom_launcher_prefs",
                tint = tokens.okText,
                modifier = Modifier.weight(1f),
            )
        }

        // 3. Appearance Selector Card (System / Light / Dark)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = tokens.cardShape,
            color = MaterialTheme.colorScheme.surface,
            border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
        ) {
            Column(modifier = Modifier.padding(tokens.cardPaddingDp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Appearance Mode", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PseudoOsAppearance.entries.forEach { mode ->
                        FilterChip(
                            selected = config.appearance == mode,
                            onClick = { onSelectAppearance(mode) },
                            label = { Text(mode.displayName, maxLines = 1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("appearance_chip_${mode.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        // 4. systems_card.xml — Swipeable 5 OS + 1 Vyom Default Theme Carousel
        Text(
            text = "Themes (5 OS + 1 Vyom Default)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 8.dp),
        ) {
            items(coreProfiles, key = { it.name }) { profile ->
                OneOsSystemCarouselCard(
                    profile = profile,
                    selected = config.profile == profile,
                    onSelect = { onSelectProfile(profile) },
                )
            }
        }

        // Optional expandable row (`oneos_row.xml`) for extra OneOS repo builds
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showMoreBuilds = !showMoreBuilds }
                .testTag("toggle_extra_os_builds"),
            shape = tokens.cardShape,
            color = MaterialTheme.colorScheme.surface,
            border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "More OneOS repo variants (${extraProfiles.size})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "HyperOS Global, OxygenOS, OriginOS, PixelOS, LineageOS & more",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = if (showMoreBuilds) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (showMoreBuilds) "Hide extra builds" else "Show extra builds",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (showMoreBuilds) {
            extraProfiles.forEach { profile ->
                val selected = config.profile == profile
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectProfile(profile) }
                        .testTag("profile_card_${profile.name.lowercase()}"),
                    shape = tokens.cardShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = if (selected) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else if (tokens.cardBorderWidthDp > 0.dp) {
                        BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor)
                    } else {
                        null
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = profile.headerArtworkRes),
                            contentDescription = profile.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(profile.displayName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                RepoFactChip(profile.androidLabel)
                                if (profile.supportsDynamicIsland) RepoFactChip("Dynamic pill")
                                if (profile.supportsEdgePanel) RepoFactChip("Edge panel")
                            }
                        }
                        if (selected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // 5. Third-Party Icon Pack Picker
        IconPackPickerCard(
            selectedPackage = config.iconPackPackage,
            onSelectPack = { pkg -> onUpdateConfig(config.copy(iconPackPackage = pkg)) },
        )

        // 6. OS Experience Modules Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = tokens.cardShape,
            color = MaterialTheme.colorScheme.surface,
            border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
        ) {
            Column(
                modifier = Modifier.padding(tokens.cardPaddingDp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "OS Experience Modules",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Saved in vyom_launcher_prefs -> pseudoOsConfig without wiping apps or folders.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))

                OsToggleRow("Real glass blur (Android 12+)", config.enableGlassBlur, "toggle_glass_blur") {
                    onUpdateConfig(config.copy(enableGlassBlur = it))
                }
                OsToggleRow("OneOS splash animation on switch", config.enableBootOverlay, "toggle_boot") {
                    onUpdateConfig(config.copy(enableBootOverlay = it))
                }
                OsToggleRow("Themed status bar", config.enableFakeStatusBar, "toggle_status_bar") {
                    onUpdateConfig(config.copy(enableFakeStatusBar = it))
                }
                OsToggleRow("Navigation pill", config.enableNavPill, "toggle_nav_pill") {
                    onUpdateConfig(config.copy(enableNavPill = it))
                }
                OsToggleRow("Control centre & quick settings", config.enableControlCentre, "toggle_cc") {
                    onUpdateConfig(config.copy(enableControlCentre = it))
                }
                OsToggleRow("Dynamic pill / island", config.enableDynamicIsland, "toggle_island") {
                    onUpdateConfig(config.copy(enableDynamicIsland = it))
                }
                OsToggleRow("Edge panel / smart sidebar", config.enableEdgePanel, "toggle_edge") {
                    onUpdateConfig(config.copy(enableEdgePanel = it))
                }
                OsToggleRow("Lock screen preview", config.enableLockPreview, "toggle_lock_preview") {
                    onUpdateConfig(config.copy(enableLockPreview = it))
                }
                OsToggleRow("Always-On Display style", config.enableAodStyle, "toggle_aod") {
                    onUpdateConfig(config.copy(enableAodStyle = it))
                }
                OsToggleRow("Charging animation", config.enableChargingAnim, "toggle_charging") {
                    onUpdateConfig(config.copy(enableChargingAnim = it))
                }
                OsToggleRow("Volume & brightness popups", config.enableVolumePopup && config.enableBrightnessPopup, "toggle_popups") {
                    onUpdateConfig(config.copy(enableVolumePopup = it, enableBrightnessPopup = it))
                }
                OsToggleRow("OneOS repo artwork wallpaper", config.enableOsWallpaper, "toggle_wallpaper") {
                    onUpdateConfig(config.copy(enableOsWallpaper = it))
                }
                OsToggleRow("OS icon shape masking", config.enableIconMasking, "toggle_icon_mask") {
                    onUpdateConfig(config.copy(enableIconMasking = it))
                }
                OsToggleRow("Monochrome icon tint", config.enableThemedIconTint, "toggle_icon_tint") {
                    onUpdateConfig(config.copy(enableThemedIconTint = it))
                }
                OsToggleRow("OS motion animations", config.enableOsAnimations, "toggle_animations") {
                    onUpdateConfig(config.copy(enableOsAnimations = it))
                }
                OsToggleRow("System click sounds", config.enableSystemSounds, "toggle_sounds") {
                    onUpdateConfig(config.copy(enableSystemSounds = it))
                }
                OsToggleRow("Haptic feedback", config.enableHaptics, "toggle_haptics") {
                    onUpdateConfig(config.copy(enableHaptics = it))
                }
            }
        }
    }
}

@Composable
private fun OneOsSystemCarouselCard(
    profile: PseudoOsProfile,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Box(
        modifier = Modifier
            .width(214.dp)
            .height(276.dp)
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onSelect)
            .testTag("profile_card_${profile.name.lowercase()}"),
    ) {
        if (profile == PseudoOsProfile.VYOM_DEFAULT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF1F1A10), OneOsRepoTokens.PrebootDark)),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFFF5A623), Color(0xFF6B4200))),
                        ),
                )
            }
        } else {
            Image(
                painter = painterResource(id = profile.headerArtworkRes),
                contentDescription = profile.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                    ),
                ),
        )

        // Top-left badge matching systems_card.xml
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Black.copy(alpha = 0.56f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        ) {
            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
        }

        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Active theme",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(28.dp),
            )
        }

        // Bottom centered pill button matching systems_card.xml
        Button(
            onClick = onSelect,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.92f),
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else Color(0xFF14161A),
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .height(48.dp)
                .width(156.dp),
        ) {
            Text(
                text = if (selected) "Active" else "Apply",
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun OneOsCheckTile(
    icon: ImageVector,
    title: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        modifier = modifier,
        shape = tokens.tileShape,
        color = tokens.tileBg,
        border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun IconPackPickerCard(
    selectedPackage: String,
    onSelectPack: (String) -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    val packs = rememberInstalledIconPacks()

    Surface(
        modifier = Modifier.fillMaxWidth().testTag("icon_pack_picker_card"),
        shape = tokens.cardShape,
        color = MaterialTheme.colorScheme.surface,
        border = if (tokens.cardBorderWidthDp > 0.dp) BorderStroke(tokens.cardBorderWidthDp, tokens.cardBorderColor) else null,
    ) {
        Column(
            modifier = Modifier.padding(tokens.cardPaddingDp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Icon Pack",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Use built-in OS styled icons or any installed launcher icon pack (ADW / Nova / Apex compatible).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val defaultSelected = selectedPackage.isBlank()
            Surface(
                shape = tokens.tileShape,
                color = if (defaultSelected) MaterialTheme.colorScheme.primaryContainer else tokens.tileBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectPack("") }
                    .testTag("icon_pack_default"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        PseudoOsStyledAppIcon(kind = PseudoOsGlyphKind.THEMES, size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Built-in OS Icons", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("Adapts shape, sheen & dot-matrix per OS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (defaultSelected) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (packs.isEmpty()) {
                Text(
                    text = "No third-party icon packs detected yet. Install a One UI, HyperOS, Nothing, or Pixel icon pack from the Play Store and it will appear here.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                packs.forEach { pack ->
                    val isSelected = selectedPackage == pack.packageName
                    Surface(
                        shape = tokens.tileShape,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else tokens.tileBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPack(pack.packageName) }
                            .testTag("icon_pack_${pack.packageName}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                if (pack.previewIcon != null) {
                                    Image(
                                        bitmap = pack.previewIcon,
                                        contentDescription = pack.label,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(tokens.iconShape),
                                    )
                                } else {
                                    PseudoOsStyledAppIcon(kind = PseudoOsGlyphKind.DRAWER, size = 38.dp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(pack.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(pack.packageName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RepoFactChip(text: String) {
    val tokens = LocalPseudoOsTokens.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = tokens.tileBg,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun OsToggleRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
