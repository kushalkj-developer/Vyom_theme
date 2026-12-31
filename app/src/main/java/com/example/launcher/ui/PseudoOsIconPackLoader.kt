package com.example.launcher.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Xml
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser

@Immutable
data class InstalledIconPack(
    val packageName: String,
    val label: String,
    val previewIcon: ImageBitmap?,
)

@Immutable
data class LoadedIconPack(
    val packageName: String,
    private val resources: Resources,
    private val componentDrawables: Map<String, String>,
    private val packageDrawables: Map<String, String>,
    private val cache: MutableMap<String, ImageBitmap?> = HashMap(),
) {
    fun resolveIcon(packageName: String, componentName: String, sizePx: Int = 144): ImageBitmap? {
        val cacheKey = if (componentName.isNotEmpty()) componentName else packageName
        if (cache.containsKey(cacheKey)) return cache[cacheKey]

        val drawableName = componentDrawables[componentName]
            ?: componentDrawables.entries.firstOrNull { it.key.startsWith("ComponentInfo{$packageName/") }?.value
            ?: packageDrawables[packageName]
            ?: return null

        val resId = runCatching {
            resources.getIdentifier(drawableName, "drawable", this.packageName)
        }.getOrDefault(0)
        if (resId == 0) {
            cache[cacheKey] = null
            return null
        }

        val bitmap = runCatching {
            val drawable = resources.getDrawable(resId, null)
            renderDrawableToBitmap(drawable, sizePx)
        }.getOrNull()
        cache[cacheKey] = bitmap
        return bitmap
    }
}

private val ICON_PACK_ACTIONS = listOf(
    "org.adw.launcher.THEMES",
    "com.novalauncher.THEME",
    "com.anddoes.launcher.THEME",
    "com.gau.go.launcherex.theme",
)

@Composable
fun rememberInstalledIconPacks(): List<InstalledIconPack> {
    val context = LocalContext.current
    var packs by remember { mutableStateOf<List<InstalledIconPack>>(emptyList()) }
    LaunchedEffect(context) {
        packs = withContext(Dispatchers.IO) {
            discoverInstalledIconPacks(context)
        }
    }
    return packs
}

@Composable
fun rememberLoadedIconPack(packageName: String): LoadedIconPack? {
    val context = LocalContext.current
    var loaded by remember(packageName) { mutableStateOf<LoadedIconPack?>(null) }
    LaunchedEffect(context, packageName) {
        loaded = if (packageName.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                loadIconPack(context, packageName)
            }
        }
    }
    return loaded
}

private fun discoverInstalledIconPacks(context: Context): List<InstalledIconPack> {
    val pm = context.packageManager
    val seen = HashSet<String>()
    val result = mutableListOf<InstalledIconPack>()

    for (action in ICON_PACK_ACTIONS) {
        val resolved = runCatching {
            val intent = Intent(action)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        }.getOrDefault(emptyList())

        for (info in resolved) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || !seen.add(pkg)) continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
            val icon = runCatching { renderDrawableToBitmap(info.loadIcon(pm), 120) }.getOrNull()
            result.add(InstalledIconPack(packageName = pkg, label = label, previewIcon = icon))
        }
    }
    return result.sortedBy { it.label.lowercase() }
}

private fun loadIconPack(context: Context, packPackage: String): LoadedIconPack? {
    return runCatching {
        val res = context.packageManager.getResourcesForApplication(packPackage)
        val componentMap = HashMap<String, String>()
        val packageMap = HashMap<String, String>()

        // 1. Try res/xml/appfilter.xml first
        val xmlId = res.getIdentifier("appfilter", "xml", packPackage)
        if (xmlId != 0) {
            res.getXml(xmlId).use { parser ->
                parseAppFilter(parser, componentMap, packageMap)
            }
        } else {
            // 2. Fall back to assets/appfilter.xml
            res.assets.open("appfilter.xml").use { stream ->
                val parser = Xml.newPullParser()
                parser.setInput(stream, "UTF-8")
                parseAppFilter(parser, componentMap, packageMap)
            }
        }

        if (componentMap.isEmpty() && packageMap.isEmpty()) {
            null
        } else {
            LoadedIconPack(
                packageName = packPackage,
                resources = res,
                componentDrawables = componentMap,
                packageDrawables = packageMap,
            )
        }
    }.getOrNull()
}

private fun parseAppFilter(
    parser: XmlPullParser,
    componentMap: MutableMap<String, String>,
    packageMap: MutableMap<String, String>,
) {
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        if (event == XmlPullParser.START_TAG && parser.name == "item") {
            val component = parser.getAttributeValue(null, "component")
            val drawable = parser.getAttributeValue(null, "drawable")
            if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                componentMap[component] = drawable
                // Extract package name from "ComponentInfo{com.pkg/com.pkg.Activity}"
                val start = component.indexOf('{')
                val slash = component.indexOf('/', startIndex = start.coerceAtLeast(0))
                if (start >= 0 && slash > start + 1) {
                    val pkg = component.substring(start + 1, slash)
                    packageMap.putIfAbsent(pkg, drawable)
                }
            }
        }
        event = parser.next()
    }
}

private fun renderDrawableToBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        val bmp = drawable.bitmap
        val scaled = if (bmp.width > sizePx || bmp.height > sizePx) {
            Bitmap.createScaledBitmap(bmp, sizePx, sizePx, true)
        } else {
            bmp
        }
        return scaled.asImageBitmap()
    }
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap.asImageBitmap()
}
