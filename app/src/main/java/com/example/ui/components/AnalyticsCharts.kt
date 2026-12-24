package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TicketEntity
import com.example.data.local.UserEntity
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.TealSecondary

data class ChartSlice(
    val label: String,
    val count: Int,
    val color: Color
)

@Composable
fun StatusDonutChart(
    tickets: List<TicketEntity>,
    modifier: Modifier = Modifier
) {
    val total = tickets.size.coerceAtLeast(1)
    val slices = TicketStatus.entries.map { status ->
        ChartSlice(
            label = status.displayName,
            count = tickets.count { it.status == status.name },
            color = ticketStatusVisuals(status).dot
        )
    }.filter { it.count > 0 }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(138.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(138.dp)) {
                val strokeWidth = 22.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = (slice.count.toFloat() / total.toFloat()) * 360f
                    val gap = if (slices.size > 1) 2.5f else 0f
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle + gap / 2f,
                        sweepAngle = (sweep - gap).coerceAtLeast(1f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = tickets.size.toString(),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tickets",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TicketStatus.entries.forEach { status ->
                val count = tickets.count { it.status == status.name }
                val visuals = ticketStatusVisuals(status)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(visuals.dot)
                        )
                        Text(
                            text = status.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryBarChart(
    tickets: List<TicketEntity>,
    modifier: Modifier = Modifier
) {
    val grouped = tickets
        .groupBy { it.category }
        .map { (cat, list) -> cat to list.size }
        .sortedByDescending { it.second }
    val maxCount = (grouped.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (grouped.isEmpty()) {
            Text(
                "No ticket data yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            grouped.forEachIndexed { idx, (category, count) ->
                val fraction = count.toFloat() / maxCount.toFloat()
                val barColor = when (idx % 3) {
                    0 -> MaterialTheme.colorScheme.primary
                    1 -> TealSecondary
                    else -> Color(0xFF4F46E5)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = barColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction.coerceIn(0.06f, 1f))
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(barColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PriorityColumnChart(
    tickets: List<TicketEntity>,
    modifier: Modifier = Modifier
) {
    val entries = TicketPriority.entries.map { p ->
        p to tickets.count { it.priority == p.name }
    }
    val maxCount = (entries.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        entries.forEach { (priority, count) ->
            val pColor = priorityColor(priority)
            val ratio = (count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = pColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height((90f * ratio).dp.coerceAtLeast(6.dp))
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(pColor)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = priority.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun AgentWorkloadChart(
    agents: List<UserEntity>,
    tickets: List<TicketEntity>,
    modifier: Modifier = Modifier
) {
    val maxAssigned = agents
        .maxOfOrNull { a -> tickets.count { it.assignedAgentId == a.id } }
        ?.coerceAtLeast(1) ?: 1

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        agents.forEach { agent ->
            val assigned = tickets.count { it.assignedAgentId == agent.id }
            val resolved = tickets.count {
                it.assignedAgentId == agent.id &&
                    (it.status == TicketStatus.RESOLVED.name || it.status == TicketStatus.CLOSED.name)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = agent.fullName,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "$resolved / $assigned resolved",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = TealSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((assigned.toFloat() / maxAssigned).coerceIn(0.05f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    )
                    if (resolved > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((resolved.toFloat() / maxAssigned).coerceIn(0.05f, 1f))
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(TealSecondary)
                        )
                    }
                }
            }
        }
    }
}
