package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AbsoluteUiState
import com.example.ui.components.BentoCard
import com.example.ui.components.BentoDarkHeader
import com.example.ui.components.DotMatrixWorldMapCard
import com.example.ui.components.RetroClockWidget
import com.example.ui.components.ThreatBarChartCard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.LocalAbsoluteColors

@Composable
fun WidgetsScreen(
    state: AbsoluteUiState,
    onToggleClockFormat: () -> Unit,
    onSelectNode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeNode = state.nodes.find { it.id == state.activeNodeId } ?: state.nodes.first()
    val ext = LocalAbsoluteColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "TELEMETRY // BENTO",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.accent,
                )
                Text(
                    text = "Widgets & Analytics",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // Top Bento row: Stacked Retro Clock + Monochrome Weather Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RetroClockWidget(
                    hourText = state.hourText,
                    minuteText = state.minuteText,
                    secondsValue = state.secondsValue,
                    amPmLabel = state.amPmLabel,
                    is24Hour = state.is24HourClock,
                    dayOfWeek = state.dayOfWeek,
                    dateLabel = state.dateLabel,
                    onToggleFormat = onToggleClockFormat,
                    modifier = Modifier.weight(1.08f).fillMaxHeight(),
                )

                BentoCard(
                    modifier = Modifier.weight(0.92f).fillMaxHeight(),
                ) {
                    BentoDarkHeader(
                        title = "ATMOS",
                        trailing = activeNode.countryCode,
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Cloud,
                                contentDescription = "Weather condition",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = "${state.weather.tempCelsius}°",
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 52.sp,
                                lineHeight = 50.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = state.weather.condition,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.accent,
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("H/L", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${state.weather.highC}°/${state.weather.lowC}°", style = MaterialTheme.typography.labelSmall)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("WIND", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${state.weather.windKmh} KM/H", style = MaterialTheme.typography.labelSmall)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("HUM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${state.weather.humidityPercent}%", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Procedural dot-matrix world map showing active masked VPN exit node & IP
        item {
            DotMatrixWorldMapCard(
                nodes = state.nodes,
                activeNode = activeNode,
                vpnState = state.vpnState,
                onSelectNode = onSelectNode,
            )
        }

        // 7-day blocked threats bar chart with dark header
        item {
            ThreatBarChartCard(stats = state.weeklyStats)
        }
    }
}
