package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DailyThreatStat
import com.example.ui.theme.LocalAbsoluteColors

@Composable
fun ThreatBarChartCard(
    stats: List<DailyThreatStat>,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAbsoluteColors.current
    val chartCd = stringResource(R.string.cd_threat_chart)
    if (stats.isEmpty()) return

    var selectedIndex by remember { mutableIntStateOf(stats.lastIndex) }
    val clampedIndex = selectedIndex.coerceIn(0, stats.lastIndex)
    val selectedStat = stats[clampedIndex]
    val maxVal = (stats.maxOfOrNull { it.blocked } ?: 100).coerceAtLeast(100)
    val weeklyTotal = stats.sumOf { it.blocked }

    BentoCard(modifier = modifier) {
        BentoDarkHeader(
            title = "7-DAY BLOCKED THREATS",
            trailing = "TOTAL $weeklyTotal",
            accentDot = true,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${selectedStat.dayLabel} INTERCEPTIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${selectedStat.blocked}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ext.accent,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "AVG ${weeklyTotal / stats.size}/DAY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            val inactiveBarColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)

            // Bar canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .semantics { contentDescription = chartCd }
            ) {
                val gridLines = 3
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                for (i in 0..gridLines) {
                    val y = size.height * (i.toFloat() / gridLines)
                    drawLine(
                        color = ext.cardBorder.copy(alpha = 0.7f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                        pathEffect = if (i < gridLines) dash else null,
                    )
                }

                val slotWidth = size.width / stats.size
                val barWidth = slotWidth * 0.56f
                stats.forEachIndexed { idx, stat ->
                    val ratio = (stat.blocked.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f)
                    val barHeight = size.height * ratio * 0.92f
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val y = size.height - barHeight
                    val isSelected = idx == clampedIndex
                    val isToday = idx == stats.lastIndex
                    drawRoundRect(
                        color = when {
                            isSelected -> ext.accent
                            isToday -> ext.accent.copy(alpha = 0.7f)
                            else -> inactiveBarColor
                        },
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                }
            }

            // Interactive day labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                stats.forEachIndexed { idx, stat ->
                    val selected = idx == clampedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { selectedIndex = idx },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stat.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
