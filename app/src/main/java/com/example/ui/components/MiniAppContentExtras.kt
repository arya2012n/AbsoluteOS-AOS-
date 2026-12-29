package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AbsoluteUiState
import com.example.ui.theme.LocalAbsoluteColors

@Composable
fun CameraMiniApp(
    state: AbsoluteUiState,
    onToggleGrid: () -> Unit,
    onCapture: () -> Unit,
) {
    val ext = LocalAbsoluteColors.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0A0A0C))
                .border(1.dp, ext.cardBorder, RoundedCornerShape(18.dp)),
        ) {
            // Viewfinder reticle
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (state.cameraGridEnabled) {
                    val lineCol = Color.White.copy(alpha = 0.22f)
                    drawLine(lineCol, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1f)
                    drawLine(lineCol, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1f)
                    drawLine(lineCol, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1f)
                    drawLine(lineCol, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1f)
                }
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(ext.accent, radius = 26f, center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                drawCircle(ext.accent, radius = 4f, center = Offset(cx, cy))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("EXIF STRIPPED", style = MaterialTheme.typography.labelSmall, color = ext.accent)
                Text("MONO 35MM · #${state.cameraShutterCount}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onToggleGrid,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                Box(modifier = Modifier.size(6.dp))
                Text(if (state.cameraGridEnabled) "GRID ON" else "GRID OFF", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onCapture,
                modifier = Modifier.weight(1f).testTag("camera_shutter_button"),
                colors = ButtonDefaults.buttonColors(containerColor = ext.accent, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Box(modifier = Modifier.size(6.dp))
                Text("CAPTURE", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun GalleryMiniApp() {
    val ext = LocalAbsoluteColors.current
    val items = listOf(
        Triple(R.drawable.img_gallery_one_1798567238784, "CONCRETE_01.RAW", "EXIF: 0 BYTES · 4.2 MB"),
        Triple(R.drawable.img_gallery_two_1798567239292, "BASALT_COAST.RAW", "EXIF: 0 BYTES · 5.8 MB"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        items.forEach { (resId, name, meta) ->
            val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
            BentoCard {
                AsyncImage(
                    model = resId,
                    contentDescription = name,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(name, style = MaterialTheme.typography.labelLarge)
                        Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("CLEAN", style = MaterialTheme.typography.labelSmall, color = ext.accent)
                }
            }
        }
    }
}

@Composable
fun MapsMiniApp(state: AbsoluteUiState) {
    val ext = LocalAbsoluteColors.current
    val node = state.nodes.find { it.id == state.activeNodeId } ?: state.nodes.first()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BentoCard {
            BentoDarkHeader(
                title = "SPOOFED GPS // ${node.city.uppercase()}",
                trailing = "OFFLINE TILE",
                accentDot = true,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 36f
                    var x = 0f
                    while (x < size.width) {
                        drawLine(ext.cardBorder.copy(alpha = 0.6f), Offset(x, 0f), Offset(x, size.height), 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(ext.cardBorder.copy(alpha = 0.6f), Offset(0f, y), Offset(size.width, y), 1f)
                        y += step
                    }
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    drawCircle(ext.accent.copy(alpha = 0.25f), radius = 48f, center = Offset(cx, cy))
                    drawCircle(ext.accent, radius = 12f, center = Offset(cx, cy))
                    drawCircle(Color.White, radius = 4f, center = Offset(cx, cy))
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ext.darkHeader.copy(alpha = 0.9f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, tint = ext.accent, modifier = Modifier.size(14.dp))
                    Text("${node.city}, ${node.country} · ${node.maskedIp}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FilesMiniApp(
    state: AbsoluteUiState,
    onImportOvpn: () -> Unit,
    onLoadSampleOvpn: () -> Unit,
) {
    val ext = LocalAbsoluteColors.current
    val folders = listOf(
        Triple("vault/vpn-profiles", state.ovpnProfile?.fileName ?: "0 imported", "AES-256"),
        Triple("vault/documents", "14 sealed PDFs", "LOCAL ONLY"),
        Triple("vault/camera-raw", "${state.cameraShutterCount} stripped images", "NO EXIF"),
        Triple("vault/backups", "Last snapshot 09:00", "ZERO-CLOUD"),
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        folders.forEach { (path, info, badge) ->
            BentoCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Folder, contentDescription = null, tint = ext.accent, modifier = Modifier.size(18.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(path, style = MaterialTheme.typography.labelLarge)
                            Text(info, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onImportOvpn,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ext.accent, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Box(modifier = Modifier.size(6.dp))
                Text("IMPORT .OVPN", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = onLoadSampleOvpn,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("LOAD SAMPLE", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun SettingsMiniApp(
    state: AbsoluteUiState,
    onToggleTheme: () -> Unit,
    onToggleClockFormat: () -> Unit,
    onResetFirewall: () -> Unit,
) {
    val ext = LocalAbsoluteColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BentoCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Dark Monochrome Mode", style = MaterialTheme.typography.titleMedium)
                    Text("OLED shoreline wallpaper", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                AbsoluteToggleSwitch(
                    checked = state.isDarkTheme,
                    onCheckedChange = { onToggleTheme() },
                    testTag = "settings_theme_switch",
                )
            }
        }

        BentoCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("24-Hour Clock Format", style = MaterialTheme.typography.titleMedium)
                    Text("Retro stacked display", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                AbsoluteToggleSwitch(
                    checked = state.is24HourClock,
                    onCheckedChange = { onToggleClockFormat() },
                    testTag = "settings_clock_switch",
                )
            }
        }

        BentoCard {
            BentoDarkHeader(title = "SYSTEM BUILD", trailing = "VERIFIED", accentDot = true)
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = ext.accent, modifier = Modifier.size(16.dp))
                    Text("Absolute OS v4.2.0-mono", style = MaterialTheme.typography.labelLarge)
                }
                Text("Zero telemetry · Hardened SELinux · Built-in OpenVPN & Firewall engine", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        OutlinedButton(
            onClick = onResetFirewall,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_reset_firewall"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("RESET SHIELD & FIREWALL DEFAULTS", style = MaterialTheme.typography.labelLarge)
        }
    }
}
