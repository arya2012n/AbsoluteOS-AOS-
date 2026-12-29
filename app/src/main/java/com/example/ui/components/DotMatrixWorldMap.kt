package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.VpnConnectionState
import com.example.model.VpnNode
import com.example.ui.theme.LocalAbsoluteColors

// Compact 48x22 dot-matrix world continent silhouette mask (1 = land dot)
private val WORLD_MASK = listOf(
    "000000000000000000000000000000000000000000000000",
    "000001111111000000111100000000000000000000000000",
    "000111111111110000111110000110000111111111110000",
    "001111111111111000011100011111111111111111111100",
    "000111111111110000000001111111111111111111111000",
    "000011111111100000000001111111111111111111100000",
    "000001111111000000000001111111111111111111000000",
    "000000111110000000000000111111111111111110000000",
    "000000011100000000000001111111111111111100000000",
    "000000001110000000000011111111111111110000000000",
    "000000000111000000000011111111111110110000000000",
    "000000000011111000000011111110011100010000000000",
    "000000000011111100000001111100001000001000000000",
    "000000000001111110000000111100000000000000000000",
    "000000000001111100000000111100000000011110000000",
    "000000000000111100000000011000000000111111000000",
    "000000000000111000000000011000000000111111000000",
    "000000000000110000000000000000000000011110000000",
    "000000000000100000000000000000000000000000100000",
    "000000000000000000000000000000000000000000000000",
)

@Composable
fun DotMatrixWorldMapCard(
    nodes: List<VpnNode>,
    activeNode: VpnNode,
    vpnState: VpnConnectionState,
    onSelectNode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAbsoluteColors.current
    val mapCd = stringResource(R.string.cd_world_map)
    val pulseTransition = rememberInfiniteTransition(label = "vpnPulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulseVal",
    )

    BentoCard(modifier = modifier) {
        BentoDarkHeader(
            title = "VPN TUNNEL // ${activeNode.countryCode} NODE",
            trailing = when (vpnState) {
                VpnConnectionState.CONNECTED -> "MASKED"
                VpnConnectionState.CONNECTING -> "HANDSHAKE"
                VpnConnectionState.DISCONNECTED -> "EXPOSED"
            },
            accentDot = vpnState == VpnConnectionState.CONNECTED,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, ext.cardBorder, RoundedCornerShape(14.dp))
                    .semantics { contentDescription = mapCd }
                    .padding(10.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val rows = WORLD_MASK.size
                    val cols = WORLD_MASK[0].length
                    val stepX = size.width / cols
                    val stepY = size.height / rows
                    val dotRadius = (minOf(stepX, stepY) * 0.28f).coerceAtLeast(1.8f)

                    for (r in 0 until rows) {
                        val rowStr = WORLD_MASK[r]
                        for (c in 0 until cols) {
                            val isLand = rowStr[c] == '1'
                            val cx = (c + 0.5f) * stepX
                            val cy = (r + 0.5f) * stepY
                            drawCircle(
                                color = if (isLand) {
                                    ext.dotInactive.copy(alpha = 0.95f)
                                } else {
                                    ext.dotInactive.copy(alpha = 0.14f)
                                },
                                radius = if (isLand) dotRadius else dotRadius * 0.5f,
                                center = Offset(cx, cy),
                            )
                        }
                    }

                    val origin = Offset(size.width * 0.22f, size.height * 0.36f)
                    val target = Offset(
                        x = size.width * activeNode.lonNorm,
                        y = size.height * activeNode.latNorm,
                    )

                    if (vpnState != VpnConnectionState.DISCONNECTED) {
                        val control = Offset(
                            x = (origin.x + target.x) * 0.5f,
                            y = minOf(origin.y, target.y) - size.height * 0.22f,
                        )
                        val arcPath = Path().apply {
                            moveTo(origin.x, origin.y)
                            quadraticTo(control.x, control.y, target.x, target.y)
                        }
                        drawPath(
                            path = arcPath,
                            color = ext.accent.copy(alpha = 0.85f),
                            style = Stroke(
                                width = 2.4f,
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), -pulse * 28f),
                            ),
                        )
                    }

                    // Draw inactive node dots
                    nodes.forEach { node ->
                        val p = Offset(size.width * node.lonNorm, size.height * node.latNorm)
                        if (node.id != activeNode.id) {
                            drawCircle(
                                color = ext.dotInactive,
                                radius = dotRadius * 1.4f,
                                center = p,
                            )
                        }
                    }

                    // Origin pin
                    drawCircle(
                        color = ext.darkHeaderText,
                        radius = dotRadius * 1.25f,
                        center = origin,
                    )

                    // Active pulsing exit beacon
                    if (vpnState == VpnConnectionState.CONNECTED) {
                        drawCircle(
                            color = ext.accent.copy(alpha = (1f - pulse) * 0.55f),
                            radius = dotRadius * (2.5f + pulse * 5.2f),
                            center = target,
                        )
                    }
                    drawCircle(
                        color = if (vpnState == VpnConnectionState.DISCONNECTED) ext.dotInactive else ext.accent,
                        radius = dotRadius * 2.1f,
                        center = target,
                    )
                    drawCircle(
                        color = ext.darkHeaderText,
                        radius = dotRadius * 0.8f,
                        center = target,
                    )
                }
            }

            // Masked IP readout row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (vpnState == VpnConnectionState.DISCONNECTED) {
                            "UNMASKED // DIRECT"
                        } else {
                            "MASKED IP · ${activeNode.city.uppercase()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (vpnState == VpnConnectionState.DISCONNECTED) {
                            "---.---.---.---"
                        } else {
                            activeNode.maskedIp
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = if (vpnState == VpnConnectionState.CONNECTED) ext.accent else MaterialTheme.colorScheme.onSurface,
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "PING ${activeNode.latencyMs} MS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "LOAD ${activeNode.loadPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Horizontal node selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                nodes.forEach { node ->
                    val selected = node.id == activeNode.id
                    Box(
                        modifier = Modifier
                            .testTag("node_chip_${node.id}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) ext.accentSoft else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                1.dp,
                                if (selected) ext.accent else ext.cardBorder,
                                RoundedCornerShape(10.dp),
                            )
                            .clickable { onSelectNode(node.id) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) ext.accent else ext.dotInactive)
                            )
                            Text(
                                text = "${node.countryCode} · ${node.city.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) ext.accent else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}
