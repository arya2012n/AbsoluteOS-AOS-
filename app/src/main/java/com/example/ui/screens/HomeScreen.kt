package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AbsoluteUiState
import com.example.model.MiniAppId
import com.example.model.OsApp
import com.example.model.VpnConnectionState
import com.example.ui.components.BentoCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAbsoluteColors
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun HomeScreen(
    state: AbsoluteUiState,
    onOpenSearch: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenShield: () -> Unit,
    onLaunchApp: (MiniAppId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAbsoluteColors.current
    val activeNode = state.nodes.find { it.id == state.activeNodeId } ?: state.nodes.first()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Minimalist OS header with Day/Date + quick search & theme buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = state.dayOfWeek,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        lineHeight = 36.sp,
                        letterSpacing = (-1.2).sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = state.dateLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.accent,
                        )
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "${state.hourText}:${state.minuteText}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("home_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("home_theme_toggle"),
                    ) {
                        Icon(
                            imageVector = if (state.isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = stringResource(R.string.cd_theme_toggle),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }

        // Live Absolute Shield status pill
        item {
            val isConnected = state.vpnState == VpnConnectionState.CONNECTED
            val isConnecting = state.vpnState == VpnConnectionState.CONNECTING
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shield_status_pill")
                    .clip(RoundedCornerShape(100.dp))
                    .background(ext.cardGlass)
                    .border(
                        width = 1.dp,
                        color = if (isConnected) ext.accentBorder else ext.cardBorder,
                        shape = RoundedCornerShape(100.dp),
                    )
                    .clickable(onClick = onOpenShield)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isConnected) ext.accentSoft else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = if (isConnected || isConnecting) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = when (state.vpnState) {
                                VpnConnectionState.CONNECTED -> "ABSOLUTE SHIELD · ${activeNode.countryCode}"
                                VpnConnectionState.CONNECTING -> "ESTABLISHING OPENVPN..."
                                VpnConnectionState.DISCONNECTED -> "SHIELD STANDBY · VPN OFF"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isConnected) ext.accent else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${state.totalBlocked} threats blocked · ${state.shieldToggles.activeCount}/6 modules",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Shield Hub",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // Quick Search bar trigger
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_bar")
                    .clip(RoundedCornerShape(14.dp))
                    .background(ext.cardGlass.copy(alpha = 0.72f))
                    .border(1.dp, ext.cardBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Launch app or query shield...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "⌘K",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textTertiary,
                )
            }
        }

        // Section label
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "PRIVACY-FIRST APPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${state.apps.size} SANDBOXED",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textTertiary,
                )
            }
        }

        // Single-column vertical monochrome app launcher list inside a matte bento container
        item {
            BentoCard(cornerRadius = 22.dp) {
                state.apps.forEachIndexed { index, app ->
                    AppLauncherRow(
                        app = app,
                        onClick = { onLaunchApp(app.id) },
                    )
                    if (index < state.apps.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 60.dp, end = 16.dp),
                            color = ext.cardBorder.copy(alpha = 0.65f),
                            thickness = 0.8.dp,
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SWIPE LEFT FOR WIDGETS & SHIELD HUB",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textTertiary,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

@Composable
private fun AppLauncherRow(
    app: OsApp,
    onClick: () -> Unit,
) {
    val ext = LocalAbsoluteColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("app_row_${app.id.name.lowercase()}")
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = appIconFor(app.id),
                    contentDescription = app.name,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = app.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!app.firewallAllowed) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(ext.accent)
                )
            }
            Text(
                text = "${app.blockedCount}",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = ext.textTertiary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private fun appIconFor(id: MiniAppId): ImageVector = when (id) {
    MiniAppId.BROWSER -> Icons.Filled.Public
    MiniAppId.PHONE -> Icons.Filled.Call
    MiniAppId.MESSAGES -> Icons.Filled.ChatBubbleOutline
    MiniAppId.CAMERA -> Icons.Filled.CameraAlt
    MiniAppId.GALLERY -> Icons.Filled.PhotoLibrary
    MiniAppId.MAPS -> Icons.Filled.Map
    MiniAppId.FILES -> Icons.Filled.Folder
    MiniAppId.SETTINGS -> Icons.Filled.Settings
}
