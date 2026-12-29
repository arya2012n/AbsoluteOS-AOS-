package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AbsoluteUiState
import com.example.model.MiniAppId
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAbsoluteColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniAppBottomSheet(
    appId: MiniAppId,
    state: AbsoluteUiState,
    onDismiss: () -> Unit,
    onSelectBrowserUrl: (String) -> Unit,
    onTriggerBurst: () -> Unit,
    onDialDigit: (String) -> Unit,
    onDialDelete: () -> Unit,
    onToggleCall: () -> Unit,
    onSendMessage: (String) -> Unit,
    onToggleCameraGrid: () -> Unit,
    onCapturePhoto: () -> Unit,
    onImportOvpn: () -> Unit,
    onLoadSampleOvpn: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleClockFormat: () -> Unit,
    onResetFirewall: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ext = LocalAbsoluteColors.current
    val app = state.apps.find { it.id == appId }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ext.cardBorder)
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Sheet header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = app?.packageTag?.uppercase() ?: "OS.ABS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.accent,
                    )
                    Text(
                        text = app?.name ?: appId.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("mini_app_close"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            when (appId) {
                MiniAppId.BROWSER -> BrowserMiniApp(state, onSelectBrowserUrl, onTriggerBurst)
                MiniAppId.PHONE -> PhoneMiniApp(state, onDialDigit, onDialDelete, onToggleCall)
                MiniAppId.MESSAGES -> MessagesMiniApp(state, onSendMessage)
                MiniAppId.CAMERA -> CameraMiniApp(state, onToggleCameraGrid, onCapturePhoto)
                MiniAppId.GALLERY -> GalleryMiniApp()
                MiniAppId.MAPS -> MapsMiniApp(state)
                MiniAppId.FILES -> FilesMiniApp(state, onImportOvpn, onLoadSampleOvpn)
                MiniAppId.SETTINGS -> SettingsMiniApp(
                    state = state,
                    onToggleTheme = onToggleTheme,
                    onToggleClockFormat = onToggleClockFormat,
                    onResetFirewall = onResetFirewall,
                )
            }
        }
    }
}

@Composable
private fun BrowserMiniApp(
    state: AbsoluteUiState,
    onSelectUrl: (String) -> Unit,
    onTriggerBurst: () -> Unit,
) {
    val ext = LocalAbsoluteColors.current
    val bookmarks = listOf(
        "duck.abs/search" to "Private Search Engine",
        "wire.abs/news" to "Tracker-Free World Dispatch",
        "docs.abs/crypto" to "Zero-Knowledge Spec Vault",
        "status.abs/node" to "Encrypted Exit Node Monitor",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, ext.cardBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Encrypted connection",
                tint = ext.accent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "https://${state.browserUrl}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(ext.accentSoft)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Shield count",
                        tint = ext.accent,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "${state.browserBlockedOnPage}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.accent,
                    )
                }
            }
        }

        BentoCard {
            BentoDarkHeader(title = "SANDBOXED VIEWPORT", trailing = "HTTPS / DoH", accentDot = true)
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = state.browserUrl.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Text(
                    text = "Cookies isolated per session. Canvas fingerprint noise active. ${state.browserBlockedOnPage} third-party scripts neutralized before execution.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        bookmarks.forEach { (url, desc) ->
            val active = url == state.browserUrl
            BentoCard(
                borderColor = if (active) ext.accent else ext.cardBorder,
                onClick = { onSelectUrl(url) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = url, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = if (active) "OPEN" else "VISIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onTriggerBurst,
            modifier = Modifier.fillMaxWidth().testTag("browser_block_test"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("SIMULATE AD & TRACKER BURST", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PhoneMiniApp(
    state: AbsoluteUiState,
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onToggleCall: () -> Unit,
) {
    val ext = LocalAbsoluteColors.current
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("*", "0", "#"),
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BentoCard {
            BentoDarkHeader(
                title = if (state.activeCallLabel != null) "ENCRYPTED CALL ACTIVE" else "SRTP / ZRTP READY",
                trailing = "NO SIM LEAK",
                accentDot = state.activeCallLabel != null,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 22.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.activeCallLabel ?: state.dialNumber.ifBlank { "ENTER NUMBER" },
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = if (state.activeCallLabel != null) ext.accent else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { key ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, ext.cardBorder, RoundedCornerShape(16.dp))
                            .clickable { onDigit(key) }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = key,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onToggleCall,
                modifier = Modifier.weight(1f).testTag("voip_call_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.activeCallLabel != null) Color(0xFFE53935) else ext.accent,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = if (state.activeCallLabel != null) Icons.Filled.CallEnd else Icons.Filled.Call,
                    contentDescription = "Toggle encrypted call",
                    modifier = Modifier.size(18.dp),
                )
                Box(modifier = Modifier.size(8.dp))
                Text(
                    text = if (state.activeCallLabel != null) "END TUNNEL CALL" else "PLACE VOIP CALL",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Delete digit",
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun MessagesMiniApp(
    state: AbsoluteUiState,
    onSendMessage: (String) -> Unit,
) {
    val ext = LocalAbsoluteColors.current
    var draft by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BentoCard {
            BentoDarkHeader(title = "DOUBLE RATCHET // E2EE", trailing = "VERIFIED", accentDot = true)
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.chatMessages.forEach { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start,
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (msg.isOutgoing) ext.accent else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "${msg.sender} · ${msg.time}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isOutgoing) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isOutgoing) Color.White else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f).testTag("message_input"),
                placeholder = { Text("Sealed message...", style = MaterialTheme.typography.bodyMedium) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            IconButton(
                onClick = {
                    onSendMessage(draft)
                    draft = ""
                },
                modifier = Modifier
                    .testTag("message_send")
                    .clip(CircleShape)
                    .background(ext.accent),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send encrypted message",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
