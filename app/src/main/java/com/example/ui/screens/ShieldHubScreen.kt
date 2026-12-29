package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AbsoluteUiState
import com.example.model.MiniAppId
import com.example.model.ShieldToggles
import com.example.model.ThreatCategory
import com.example.model.VpnConnectionState
import com.example.ui.components.AbsoluteToggleSwitch
import com.example.ui.components.BentoCard
import com.example.ui.components.BentoDarkHeader
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAbsoluteColors
import java.util.Locale

@Composable
fun ShieldHubScreen(
    state: AbsoluteUiState,
    onToggleVpn: () -> Unit,
    onImportOvpn: () -> Unit,
    onLoadSampleOvpn: () -> Unit,
    onUpdateShield: ((ShieldToggles) -> ShieldToggles) -> Unit,
    onToggleAppFirewall: (MiniAppId) -> Unit,
    onTriggerBurst: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAbsoluteColors.current
    val activeNode = state.nodes.find { it.id == state.activeNodeId } ?: state.nodes.first()
    val isConnected = state.vpnState == VpnConnectionState.CONNECTED
    val isConnecting = state.vpnState == VpnConnectionState.CONNECTING
    val powerCd = stringResource(R.string.cd_vpn_power)

    val powerBg by animateColorAsState(
        targetValue = when {
            isConnected -> ext.accent
            isConnecting -> ext.accent.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "powerBg",
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header with Test Burst button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("OPENVPN // FIREWALL", style = MaterialTheme.typography.labelSmall, color = ext.accent)
                    Text("Absolute Shield", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                }
                Button(
                    onClick = onTriggerBurst,
                    enabled = !state.burstInProgress,
                    modifier = Modifier.testTag("test_burst_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.accent,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (state.burstInProgress) "BURST..." else "TEST BURST",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // OpenVPN Hero Control Card with manual power toggle & session timer
        item {
            BentoCard(borderColor = if (isConnected) ext.accentBorder else ext.cardBorder) {
                BentoDarkHeader(
                    title = when (state.vpnState) {
                        VpnConnectionState.CONNECTED -> "OPENVPN TUNNEL ACTIVE"
                        VpnConnectionState.CONNECTING -> "NEGOTIATING TLS 1.3..."
                        VpnConnectionState.DISCONNECTED -> "OPENVPN DISCONNECTED"
                    },
                    trailing = formatDuration(state.vpnSessionSeconds),
                    accentDot = isConnected,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = if (isConnected) activeNode.maskedIp else "EXPOSED ROUTE",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = if (isConnected) ext.accent else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = state.ovpnProfile?.let {
                                "${it.remoteHost}:${it.remotePort} · ${it.proto}"
                            } ?: "${activeNode.host}:1194 · UDP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MiniBadge(state.ovpnProfile?.cipher ?: "AES-256-GCM")
                            MiniBadge(state.ovpnProfile?.auth ?: "SHA512")
                            MiniBadge(state.ovpnProfile?.dev?.uppercase() ?: "TUN0")
                        }
                    }

                    // Tactile Power Button
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .testTag("vpn_power_button")
                            .clip(CircleShape)
                            .background(powerBg)
                            .border(
                                width = 2.dp,
                                color = if (isConnected) ext.accent.copy(alpha = 0.45f) else ext.cardBorder,
                                shape = CircleShape,
                            )
                            .clickable(onClick = onToggleVpn)
                            .semantics { contentDescription = powerCd },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PowerSettingsNew,
                            contentDescription = null,
                            tint = if (isConnected || isConnecting) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }

        // .ovpn Config Importer & Parser Card
        item {
            BentoCard {
                BentoDarkHeader(
                    title = ".OVPN CONFIG PARSER",
                    trailing = if (state.ovpnProfile != null) "${state.ovpnProfile.directiveCount} DIRECTIVES" else "READY",
                    accentDot = state.ovpnProfile != null,
                )
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onImportOvpn,
                            modifier = Modifier.weight(1f).testTag("import_ovpn_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface, contentColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("IMPORT .OVPN", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = onLoadSampleOvpn,
                            modifier = Modifier.weight(1f).testTag("load_sample_ovpn_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("LOAD SAMPLE", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    state.ovpnProfile?.let { profile ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = profile.fileName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (profile.isSample) {
                                    Text("SAMPLE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            ParsedRow("REMOTE", "${profile.remoteHost}:${profile.remotePort}")
                            ParsedRow("PROTO / DEV", "${profile.proto} · ${profile.dev}")
                            ParsedRow("CIPHER / AUTH", "${profile.cipher} · ${profile.auth}")
                            ParsedRow("TLS / CA", "${if (profile.hasTlsAuth) "YES" else "NO"} · ${if (profile.hasEmbeddedCa) "EMBEDDED" else "EXT"}")
                        }
                    } ?: Text(
                        text = "Select a local .ovpn configuration to extract remote host, port, protocol, cipher, auth digest, and tun device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Brave-style Protection Suite Toggles
        item {
            BentoCard {
                BentoDarkHeader(
                    title = "PROTECTION SUITE",
                    trailing = "${state.shieldToggles.activeCount}/6 ACTIVE",
                    accentDot = true,
                )
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ShieldSwitchRow("Global Ad Blocker", "Drops banner & video ad networks", state.shieldToggles.globalAdBlocker, "sw_adblock") { v ->
                        onUpdateShield { it.copy(globalAdBlocker = v) }
                    }
                    RowDivider()
                    ShieldSwitchRow("Cross-App Tracker Shield", "Strips telemetry & analytics SDKs", state.shieldToggles.crossAppTrackerShield, "sw_trackers") { v ->
                        onUpdateShield { it.copy(crossAppTrackerShield = v) }
                    }
                    RowDivider()
                    ShieldSwitchRow("DNS-over-HTTPS (DoH)", "Encrypts all domain lookups", state.shieldToggles.dnsOverHttps, "sw_doh") { v ->
                        onUpdateShield { it.copy(dnsOverHttps = v) }
                    }
                    RowDivider()
                    ShieldSwitchRow("Kill Switch", "Blocks traffic if tunnel drops", state.shieldToggles.killSwitch, "sw_kill") { v ->
                        onUpdateShield { it.copy(killSwitch = v) }
                    }
                    RowDivider()
                    ShieldSwitchRow("Anti-Fingerprinting", "Randomizes canvas & UA entropy", state.shieldToggles.antiFingerprinting, "sw_fp") { v ->
                        onUpdateShield { it.copy(antiFingerprinting = v) }
                    }
                    RowDivider()
                    ShieldSwitchRow("Auto-Connect on Boot", "Starts OpenVPN on OS launch", state.shieldToggles.autoConnectOnBoot, "sw_autoconnect") { v ->
                        onUpdateShield { it.copy(autoConnectOnBoot = v) }
                    }
                }
            }
        }

        // Per-App Firewall Toggles with Live Counts
        item {
            BentoCard {
                BentoDarkHeader(
                    title = "PER-APP FIREWALL",
                    trailing = "${state.apps.count { !it.firewallAllowed }} LOCKED",
                )
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    state.apps.forEachIndexed { idx, app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${app.blockedCount} blocked · ${if (app.firewallAllowed) "TUNNELED" else "OFFLINE ONLY"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (app.firewallAllowed) MaterialTheme.colorScheme.onSurfaceVariant else ext.accent,
                                )
                            }
                            AbsoluteToggleSwitch(
                                checked = app.firewallAllowed,
                                onCheckedChange = { onToggleAppFirewall(app.id) },
                                testTag = "fw_${app.id.name.lowercase()}",
                            )
                        }
                        if (idx < state.apps.lastIndex) RowDivider()
                    }
                }
            }
        }

        // Live Block Log Feed
        item {
            BentoCard {
                BentoDarkHeader(
                    title = "LIVE BLOCK LOG",
                    trailing = "${state.totalBlocked} TOTAL",
                    accentDot = true,
                )
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.blockLogs.take(10).forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = entry.domain,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${entry.timestamp} · ${entry.appName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (entry.category == ThreatCategory.FINGERPRINT || entry.category == ThreatCategory.FIREWALL) {
                                            ext.accentSoft
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = entry.category.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.category == ThreatCategory.FINGERPRINT || entry.category == ThreatCategory.FIREWALL) {
                                        ext.accent
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShieldSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AbsoluteToggleSwitch(checked = checked, onCheckedChange = onCheckedChange, testTag = testTag)
    }
}

@Composable
private fun RowDivider() {
    val ext = LocalAbsoluteColors.current
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = ext.cardBorder.copy(alpha = 0.6f),
        thickness = 0.7.dp,
    )
}

@Composable
private fun MiniBadge(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ParsedRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(key, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

private fun formatDuration(totalSeconds: Long): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
