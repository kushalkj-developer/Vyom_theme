package com.example.launcher.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsConfig
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.PseudoOsProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class InstalledDeviceApp(
    val packageName: String,
    val componentName: String,
    val label: String,
    val icon: ImageBitmap?,
)

private val MonochromeColorFilter: ColorFilter by lazy {
    val matrix = ColorMatrix().apply { setToSaturation(0f) }
    ColorFilter.colorMatrix(matrix)
}

/**
 * Loads real launchable apps installed on the user's device via PackageManager
 * (Google Play compliant via <queries> in AndroidManifest.xml — no QUERY_ALL_PACKAGES).
 */
@Composable
fun rememberInstalledDeviceApps(): List<InstalledDeviceApp> {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<InstalledDeviceApp>>(emptyList()) }

    LaunchedEffect(context) {
        apps = withContext(Dispatchers.IO) {
            loadInstalledApps(context)
        }
    }
    return apps
}

private fun loadInstalledApps(context: Context): List<InstalledDeviceApp> {
    return runCatching {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        val seen = HashSet<String>()
        val result = ArrayList<InstalledDeviceApp>(resolved.size)
        for (info in resolved) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == context.packageName || !seen.add(pkg)) continue
            val componentStr = "ComponentInfo{$pkg/${activityInfo.name}}"
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
            val iconBmp = runCatching { drawableToImageBitmap(info.loadIcon(pm), sizePx = 144) }.getOrNull()
            result.add(
                InstalledDeviceApp(
                    packageName = pkg,
                    componentName = componentStr,
                    label = label,
                    icon = iconBmp,
                ),
            )
        }
        result.sortedBy { it.label.lowercase() }
    }.getOrDefault(emptyList())
}

private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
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

fun launchInstalledApp(context: Context, packageName: String): Boolean = runCatching {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
    true
}.getOrDefault(false)

/**
 * Renders a real installed device app icon using the selected third-party icon pack
 * (when available) or the device's own icon, masked to the active OS shape with
 * optional monochrome tint.
 */
@Composable
fun InstalledAppIconBadge(
    app: InstalledDeviceApp,
    size: Dp = 54.dp,
    iconPack: LoadedIconPack? = null,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val config = LocalPseudoOsConfig.current
    val shape = if (config.enableIconMasking) tokens.iconShape else RoundedCornerShape(10.dp)
    val isMono = config.enableThemedIconTint || tokens.profile == PseudoOsProfile.NOTHING_OS
    val resolvedPackIcon = remember(iconPack, app.packageName, app.componentName) {
        iconPack?.resolveIcon(app.packageName, app.componentName)
    }
    val displayBitmap = resolvedPackIcon ?: app.icon

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(if (tokens.isDark) Color(0xFF1F2229) else Color.White)
            .let {
                if (tokens.profile == PseudoOsProfile.NOTHING_OS) {
                    it.border(1.dp, if (tokens.isDark) Color(0xFF3A3A3A) else Color(0xFFD4D4CE), shape)
                } else {
                    it
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (displayBitmap != null) {
            Image(
                bitmap = displayBitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = if (isMono) MonochromeColorFilter else null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (config.enableIconMasking || resolvedPackIcon != null) 0.dp else 4.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primaryContainer),
            )
        }
    }
}
