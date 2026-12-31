package com.example.launcher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.launcher.theme.LocalPseudoOsConfig
import com.example.launcher.theme.LocalPseudoOsTokens
import com.example.launcher.theme.PseudoOsMiniApp

/**
 * Edge Panel / Smart Sidebar handle + drawer for One UI, HyperOS, and ColorOS.
 */
@Composable
fun PseudoOsEdgePanel(
    expanded: Boolean,
    onToggle: (Boolean) -> Unit,
    onLaunchMiniApp: (PseudoOsMiniApp) -> Unit,
    onScreenshotClick: () -> Unit,
    onLockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPseudoOsTokens.current
    val config = LocalPseudoOsConfig.current
    if (!tokens.useEdgeSidebar || !config.enableEdgePanel) return

    Box(modifier = modifier.fillMaxSize()) {
        // Collapsed handle tab on right edge
        if (!expanded) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .minimumInteractiveComponentSize()
                    .clickable { onToggle(true) }
                    .padding(vertical = 12.dp, horizontal = 2.dp)
                    .testTag("edge_panel_handle"),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(74.dp)
                        .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.42f)),
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
            exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it }),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable { onToggle(false) },
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp)
                        .width(84.dp)
                        .testTag("edge_panel_drawer"),
                    shape = tokens.cardShape,
                    color = tokens.glassSurface,
                    border = BorderStroke(1.dp, tokens.dockBorder),
                    tonalElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        EdgeShortcutButton(Icons.Rounded.Calculate, "Calc") {
                            onToggle(false); onLaunchMiniApp(PseudoOsMiniApp.CALCULATOR)
                        }
                        EdgeShortcutButton(Icons.Rounded.PhotoLibrary, "Photos") {
                            onToggle(false); onLaunchMiniApp(PseudoOsMiniApp.GALLERY)
                        }
                        EdgeShortcutButton(Icons.Rounded.CameraAlt, "Cam") {
                            onToggle(false); onLaunchMiniApp(PseudoOsMiniApp.CAMERA)
                        }
                        EdgeShortcutButton(Icons.Rounded.Screenshot, "Shot") {
                            onToggle(false); onScreenshotClick()
                        }
                        EdgeShortcutButton(Icons.Rounded.Lock, "Lock") {
                            onToggle(false); onLockClick()
                        }
                        Spacer(Modifier.height(2.dp))
                        EdgeShortcutButton(Icons.Rounded.Close, "Close") {
                            onToggle(false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EdgeShortcutButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val tokens = LocalPseudoOsTokens.current
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(tokens.tileShape)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(tokens.iconShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}
