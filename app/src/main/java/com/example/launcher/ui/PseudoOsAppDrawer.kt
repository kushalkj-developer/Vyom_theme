package com.example.launcher.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.launcher.ActiveOverlay
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.OneOsRepoTokens
import com.example.launcher.theme.PseudoOsDrawerStyle
import com.example.launcher.theme.PseudoOsMiniApp
import kotlinx.coroutines.launch

private sealed interface DrawerItem {
    val key: String
    val label: String
    val subtitle: String
    val onClick: () -> Unit

    data class OsTool(
        override val key: String,
        override val label: String,
        override val subtitle: String,
        val glyphKind: PseudoOsGlyphKind,
        override val onClick: () -> Unit,
    ) : DrawerItem

    data class DeviceApp(
        override val key: String,
        val app: InstalledDeviceApp,
        override val onClick: () -> Unit,
    ) : DrawerItem {
        override val label: String get() = app.label
        override val subtitle: String get() = app.packageName
    }
}

private fun glyphForDrawerMiniApp(app: PseudoOsMiniApp): PseudoOsGlyphKind = when (app) {
    PseudoOsMiniApp.DIALER -> PseudoOsGlyphKind.PHONE
    PseudoOsMiniApp.MESSAGES -> PseudoOsGlyphKind.MESSAGES
    PseudoOsMiniApp.GALLERY -> PseudoOsGlyphKind.GALLERY
    PseudoOsMiniApp.CLOCK -> PseudoOsGlyphKind.CLOCK
    PseudoOsMiniApp.CALCULATOR -> PseudoOsGlyphKind.CALCULATOR
    PseudoOsMiniApp.WEATHER -> PseudoOsGlyphKind.WEATHER
    PseudoOsMiniApp.CAMERA -> PseudoOsGlyphKind.CAMERA
}

/**
 * 6 genuinely distinct App Drawer layouts matched to the active OS theme:
 * - ONE_UI_PAGED: Horizontal paged 4x4 grid + page dots + bottom Finder search
 * - HYPER_OS_VERTICAL: Category filter chips + frosted vertical 4-col grid + bottom search
 * - COLOR_OS_CATEGORIES: Letter-grouped grid + right-edge A-Z jump rail
 * - NOTHING_MINIMAL: Stark monochrome vertical list + red indicator dots + bottom search
 * - PIXEL_ALL_APPS: Top search pill + suggested row + airy 4-col circular grid
 * - VYOM_DEFAULT: Dark HUD split sections (OS Tools & Device Apps) in crisp 4-col grids
 */
@Composable
fun PseudoOsAppDrawer(
    installedApps: List<InstalledDeviceApp>,
    iconPack: LoadedIconPack?,
    onLaunchInstalledApp: (String) -> Unit,
    onOpenMiniApp: (PseudoOsMiniApp) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    var query by remember { mutableStateOf("") }

    val osItems = remember(onOpenMiniApp, onOpenOverlay) {
        PseudoOsMiniApp.entries.map {
            DrawerItem.OsTool("os_${it.name}", it.title, "Built-in OS screen", glyphForDrawerMiniApp(it)) {
                onOpenMiniApp(it)
            }
        } + listOf(
            DrawerItem.OsTool("os_themes", "OS Themes", "OneOS 5+1 switcher", PseudoOsGlyphKind.THEMES) { onOpenOverlay(ActiveOverlay.SETTINGS) },
            DrawerItem.OsTool("os_cc", "Controls", "Quick panel & sliders", PseudoOsGlyphKind.CONTROLS) { onOpenOverlay(ActiveOverlay.CONTROL_CENTRE) },
            DrawerItem.OsTool("os_notif", "Notifications", "Shade preview", PseudoOsGlyphKind.MESSAGES) { onOpenOverlay(ActiveOverlay.NOTIFICATIONS) },
            DrawerItem.OsTool("os_widgets", "Widgets", "Pin home cards", PseudoOsGlyphKind.WIDGETS) { onOpenOverlay(ActiveOverlay.WIDGET_PICKER) },
            DrawerItem.OsTool("os_lock", "Lock", "Lock preview", PseudoOsGlyphKind.LOCK) { onOpenOverlay(ActiveOverlay.LOCK_PREVIEW) },
            DrawerItem.OsTool("os_aod", "AOD", "Always-On preview", PseudoOsGlyphKind.AOD) { onOpenOverlay(ActiveOverlay.AOD) },
            DrawerItem.OsTool("os_charge", "Charging", "Live battery view", PseudoOsGlyphKind.CHARGING) { onOpenOverlay(ActiveOverlay.CHARGING) },
            DrawerItem.OsTool("os_power", "Power", "Power menu preview", PseudoOsGlyphKind.POWER) { onOpenOverlay(ActiveOverlay.POWER_MENU) },
            DrawerItem.OsTool("os_recents", "Recents", "Mini-app switcher", PseudoOsGlyphKind.DRAWER) { onOpenOverlay(ActiveOverlay.RECENTS) },
        )
    }

    val deviceItems = remember(installedApps, onLaunchInstalledApp) {
        installedApps.map { app ->
            DrawerItem.DeviceApp("pkg_${app.packageName}", app) { onLaunchInstalledApp(app.packageName) }
        }
    }

    val allItems = remember(osItems, deviceItems) { osItems + deviceItems }
    val filteredItems = remember(query, allItems) {
        if (query.isBlank()) allItems
        else allItems.filter {
            it.label.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
        }
    }
    val filteredOs = remember(query, osItems) {
        if (query.isBlank()) osItems else osItems.filter { it.label.contains(query, ignoreCase = true) }
    }
    val filteredDevice = remember(query, deviceItems) {
        if (query.isBlank()) deviceItems
        else deviceItems.filter {
            it.label.contains(query, ignoreCase = true) || it.subtitle.contains(query, ignoreCase = true)
        }
    }

    val drawerBg = when (tokens.drawerStyle) {
        PseudoOsDrawerStyle.NOTHING_MINIMAL -> if (tokens.isDark) Color(0xF0080808) else Color(0xF2F4F4F0)
        PseudoOsDrawerStyle.VYOM_DEFAULT -> MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
        else -> MaterialTheme.colorScheme.background.copy(alpha = if (tokens.isDark) 0.72f else 0.80f)
    }

    Surface(
        modifier = modifier.fillMaxSize().testTag("app_drawer_overlay"),
        color = drawerBg,
    ) {
        when (tokens.drawerStyle) {
            PseudoOsDrawerStyle.ONE_UI_PAGED -> OneUiPagedDrawer(
                items = filteredItems,
                query = query,
                onQueryChange = { query = it },
                iconPack = iconPack,
                onDismiss = onDismiss,
            )

            PseudoOsDrawerStyle.HYPER_OS_VERTICAL -> HyperOsCategoryDrawer(
                osItems = filteredOs,
                deviceItems = filteredDevice,
                query = query,
                onQueryChange = { query = it },
                iconPack = iconPack,
                onDismiss = onDismiss,
            )

            PseudoOsDrawerStyle.COLOR_OS_CATEGORIES -> ColorOsAlphaDrawer(
                items = filteredItems,
                query = query,
                onQueryChange = { query = it },
                iconPack = iconPack,
                onDismiss = onDismiss,
            )

            PseudoOsDrawerStyle.NOTHING_MINIMAL -> NothingListDrawer(
                osItems = filteredOs,
                deviceItems = filteredDevice,
                query = query,
                onQueryChange = { query = it },
                iconPack = iconPack,
                onDismiss = onDismiss,
            )

            PseudoOsDrawerStyle.PIXEL_ALL_APPS -> PixelAllAppsDrawer(
                osItems = filteredOs,
                deviceItems = filteredDevice,
                allItems = filteredItems,
                query = query,
                onQueryChange = { query = it },
                iconPack = iconPack,
                onDismiss = onDismiss,
            )

            PseudoOsDrawerStyle.VYOM_DEFAULT -> VyomHudDrawer(
                osItems = filteredOs,
                deviceItems = filteredDevice,
                query = query,
                onQueryChange = { query = it },
                iconPack = iconPack,
                onDismiss = onDismiss,
            )
        }
    }
}

/* ---------------- 1. ONE UI — Horizontal Paged 4x4 + Bottom Finder ---------------- */
@Composable
private fun OneUiPagedDrawer(
    items: List<DrawerItem>,
    query: String,
    onQueryChange: (String) -> Unit,
    iconPack: LoadedIconPack?,
    onDismiss: () -> Unit,
) {
    val pages = remember(items) { items.chunked(16).ifEmpty { listOf(emptyList()) } }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val tokens = LocalPseudoOsTokens.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        DrawerHeader(title = "Apps", subtitle = "Page ${pagerState.currentPage + 1} of ${pages.size}", onDismiss = onDismiss)
        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                DrawerEmptyText(query)
            }
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { pageIndex ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    pages[pageIndex].chunked(4).forEach { row ->
                        DrawerGridRow(row = row, iconSize = 56.dp, iconPack = iconPack)
                    }
                }
            }
        }

        // Page indicator dots
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(pages.size) { idx ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (idx == pagerState.currentPage) 9.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (idx == pagerState.currentPage) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                        ),
                )
            }
        }

        // One UI Finder search bar at the bottom for easy thumb reach
        DrawerSearchField(query = query, onQueryChange = onQueryChange, placeholder = "Finder search…", shape = CircleShape)
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (tokens.isDark) "Swipe left or right for more pages" else "Swipe pages • One UI Drawer",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        )
    }
}

/* ---------------- 2. HYPEROS — Category Tabs + Frosted 4-Col Grid + Bottom Search ---------------- */
@Composable
private fun HyperOsCategoryDrawer(
    osItems: List<DrawerItem>,
    deviceItems: List<DrawerItem>,
    query: String,
    onQueryChange: (String) -> Unit,
    iconPack: LoadedIconPack?,
    onDismiss: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("All", "OS Tools", "Installed")
    val displayed = remember(selectedTab, osItems, deviceItems) {
        when (selectedTab) {
            1 -> osItems
            2 -> deviceItems
            else -> osItems + deviceItems
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DrawerHeader(title = "All Apps", subtitle = "${displayed.size} items", onDismiss = onDismiss)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs.size) { index ->
                FilterChip(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    label = { Text(tabs[index]) },
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 6.dp),
        ) {
            if (displayed.isEmpty()) {
                item { DrawerEmptyText(query) }
            } else {
                items(displayed.chunked(4)) { row ->
                    DrawerGridRow(row = row, iconSize = 52.dp, iconPack = iconPack)
                }
            }
        }
        DrawerSearchField(query = query, onQueryChange = onQueryChange, placeholder = "Search apps…", shape = RoundedCornerShape(22.dp))
    }
}

/* ---------------- 3. COLOROS — Alphabetical Groups + A-Z Jump Rail ---------------- */
@Composable
private fun ColorOsAlphaDrawer(
    items: List<DrawerItem>,
    query: String,
    onQueryChange: (String) -> Unit,
    iconPack: LoadedIconPack?,
    onDismiss: () -> Unit,
) {
    val grouped = remember(items) {
        items.sortedBy { it.label.lowercase() }
            .groupBy { ch ->
                val first = ch.label.firstOrNull()?.uppercaseChar() ?: '#'
                if (first in 'A'..'Z') first.toString() else "#"
            }
    }
    val letters = remember(grouped) { grouped.keys.toList() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val letterIndexMap = remember(grouped) {
        val map = mutableMapOf<String, Int>()
        var idx = 0
        for ((letter, group) in grouped) {
            map[letter] = idx
            idx += 1 + group.chunked(4).size
        }
        map
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 18.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DrawerHeader(title = "Drawer", subtitle = "A–Z index • ${items.size} apps", onDismiss = onDismiss)
        Box(modifier = Modifier.padding(end = 12.dp)) {
            DrawerSearchField(query = query, onQueryChange = onQueryChange, placeholder = "Search A–Z…", shape = CircleShape)
        }
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                if (grouped.isEmpty()) {
                    item { DrawerEmptyText(query) }
                } else {
                    grouped.forEach { (letter, group) ->
                        item(key = "hdr_$letter") {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 6.dp, top = 4.dp),
                            )
                        }
                        items(group.chunked(4)) { row ->
                            DrawerGridRow(row = row, iconSize = 50.dp, iconPack = iconPack)
                        }
                    }
                }
            }
            // Right-edge A-Z jump rail (minimum touch width friendly)
            if (letters.size > 1) {
                Column(
                    modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    letters.forEach { letter ->
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    letterIndexMap[letter]?.let { target ->
                                        scope.launch { listState.animateScrollToItem(target) }
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

/* ---------------- 4. NOTHING OS — Stark Monochrome Vertical List ---------------- */
@Composable
private fun NothingListDrawer(
    osItems: List<DrawerItem>,
    deviceItems: List<DrawerItem>,
    query: String,
    onQueryChange: (String) -> Unit,
    iconPack: LoadedIconPack?,
    onDismiss: () -> Unit,
) {
    val signalRed = OneOsRepoTokens.BlockLight
    val tokens = LocalPseudoOsTokens.current
    val dividerColor = if (tokens.isDark) Color(0xFF2B2B2B) else Color(0xFFD5D5CF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DrawerHeader(title = "ALL APPS", subtitle = "${osItems.size + deviceItems.size} INDEXED", onDismiss = onDismiss)
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (osItems.isNotEmpty()) {
                item(key = "nth_os_hdr") {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(signalRed))
                        Spacer(Modifier.width(8.dp))
                        Text("OS MODULES", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(osItems, key = { it.key }) { item ->
                    DrawerListRow(item = item, iconPack = iconPack, dividerColor = dividerColor)
                }
            }
            if (deviceItems.isNotEmpty()) {
                item(key = "nth_dev_hdr") {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 14.dp, bottom = 8.dp)) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onBackground))
                        Spacer(Modifier.width(8.dp))
                        Text("INSTALLED APPS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(deviceItems, key = { it.key }) { item ->
                    DrawerListRow(item = item, iconPack = iconPack, dividerColor = dividerColor)
                }
            }
            if (osItems.isEmpty() && deviceItems.isEmpty()) {
                item { DrawerEmptyText(query) }
            }
        }
        DrawerSearchField(query = query, onQueryChange = onQueryChange, placeholder = "SEARCH APPS", shape = CircleShape)
    }
}

/* ---------------- 5. PIXEL — Top Search + Suggested Row + 4-Col Circles ---------------- */
@Composable
private fun PixelAllAppsDrawer(
    osItems: List<DrawerItem>,
    deviceItems: List<DrawerItem>,
    allItems: List<DrawerItem>,
    query: String,
    onQueryChange: (String) -> Unit,
    iconPack: LoadedIconPack?,
    onDismiss: () -> Unit,
) {
    val suggested = remember(osItems, deviceItems) {
        (deviceItems.take(2) + osItems.take(4)).take(4)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                DrawerSearchField(query = query, onQueryChange = onQueryChange, placeholder = "Search your phone…", shape = CircleShape)
            }
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("drawer_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Close drawer")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            if (query.isBlank() && suggested.isNotEmpty()) {
                item(key = "pxl_suggested") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
                            DrawerGridRow(row = suggested, iconSize = 52.dp, iconPack = iconPack)
                        }
                    }
                }
            }
            if (allItems.isEmpty()) {
                item { DrawerEmptyText(query) }
            } else {
                items(allItems.chunked(4)) { row ->
                    DrawerGridRow(row = row, iconSize = 54.dp, iconPack = iconPack)
                }
            }
        }
    }
}

/* ---------------- 6. VYOM DEFAULT — Dark HUD Split Section Grids ---------------- */
@Composable
private fun VyomHudDrawer(
    osItems: List<DrawerItem>,
    deviceItems: List<DrawerItem>,
    query: String,
    onQueryChange: (String) -> Unit,
    iconPack: LoadedIconPack?,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DrawerHeader(title = "Vyom Launcher", subtitle = "${osItems.size + deviceItems.size} ready", onDismiss = onDismiss)
        DrawerSearchField(query = query, onQueryChange = onQueryChange, placeholder = "Search launcher & tools…", shape = RoundedCornerShape(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            if (osItems.isNotEmpty()) {
                item(key = "vyom_os_sec") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("OS TOOLS (${osItems.size})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            osItems.chunked(4).forEach { row ->
                                DrawerGridRow(row = row, iconSize = 48.dp, iconPack = iconPack)
                            }
                        }
                    }
                }
            }
            if (deviceItems.isNotEmpty()) {
                item(key = "vyom_dev_sec") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("DEVICE APPS (${deviceItems.size})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            deviceItems.chunked(4).forEach { row ->
                                DrawerGridRow(row = row, iconSize = 48.dp, iconPack = iconPack)
                            }
                        }
                    }
                }
            }
            if (osItems.isEmpty() && deviceItems.isEmpty()) {
                item { DrawerEmptyText(query) }
            }
        }
    }
}

/* ---------------- Shared Drawer Components ---------------- */
@Composable
private fun DrawerHeader(title: String, subtitle: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("drawer_close_button")) {
            Icon(Icons.Rounded.Close, contentDescription = "Close drawer")
        }
    }
}

@Composable
private fun DrawerSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    shape: androidx.compose.ui.graphics.Shape,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        shape = shape,
        modifier = Modifier.fillMaxWidth().testTag("drawer_search_input"),
    )
}

@Composable
private fun DrawerGridRow(row: List<DrawerItem>, iconSize: Dp, iconPack: LoadedIconPack?) {
    val tokens = LocalPseudoOsTokens.current
    Row(modifier = Modifier.fillMaxWidth()) {
        for (i in 0 until 4) {
            val item = row.getOrNull(i)
            if (item == null) {
                Spacer(Modifier.weight(1f))
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(tokens.tileShape)
                        .clickable(onClick = item.onClick)
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                        .testTag("drawer_item_${item.key}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when (item) {
                        is DrawerItem.OsTool -> PseudoOsStyledAppIcon(kind = item.glyphKind, size = iconSize)
                        is DrawerItem.DeviceApp -> InstalledAppIconBadge(app = item.app, size = iconSize, iconPack = iconPack)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerListRow(item: DrawerItem, iconPack: LoadedIconPack?, dividerColor: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = item.onClick)
                .padding(vertical = 10.dp, horizontal = 4.dp)
                .testTag("drawer_item_${item.key}"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (item) {
                is DrawerItem.OsTool -> PseudoOsStyledAppIcon(kind = item.glyphKind, size = 44.dp)
                is DrawerItem.DeviceApp -> InstalledAppIconBadge(app = item.app, size = 44.dp, iconPack = iconPack)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label.uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        HorizontalDivider(color = dividerColor, thickness = 0.75.dp)
    }
}

@Composable
private fun DrawerEmptyText(query: String) {
    Text(
        text = "No apps match \"$query\"",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 28.dp, horizontal = 4.dp),
    )
}
