package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TicketEntity
import com.example.data.local.UserEntity
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import com.example.ui.components.DashboardHeroBanner
import com.example.ui.components.EmptyTicketsState
import com.example.ui.components.MetricStatCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TicketCard
import com.example.ui.components.UserInitialsAvatar
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TealSecondary

@Composable
fun CustomerHomeScreen(
    user: UserEntity,
    tickets: List<TicketEntity>,
    unreadCount: Int,
    compactCards: Boolean,
    onSubmitComplaint: () -> Unit,
    onOpenMyComplaints: () -> Unit,
    onOpenTrack: () -> Unit,
    onOpenChatInbox: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenTicket: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val openCount = tickets.count {
        it.status == TicketStatus.SUBMITTED.name ||
            it.status == TicketStatus.UNDER_REVIEW.name ||
            it.status == TicketStatus.ASSIGNED.name
    }
    val inProgressCount = tickets.count { it.status == TicketStatus.IN_PROGRESS.name }
    val resolvedCount = tickets.count { it.status == TicketStatus.RESOLVED.name }
    val closedCount = tickets.count { it.status == TicketStatus.CLOSED.name }

    val firstName = user.fullName.substringBefore(" ")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onSubmitComplaint,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("customer_submit_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Submit complaint")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Bar Greeting
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserInitialsAvatar(name = user.fullName, role = UserRole.CUSTOMER, size = 44.dp)
                            Column {
                                Text(
                                    text = "Hello, $firstName",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Customer Portal • ResolveDesk",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge { Text(unreadCount.coerceAtMost(9).toString()) }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications"
                                )
                            }
                        }
                    }
                }

                // Hero Banner
                item {
                    DashboardHeroBanner {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "AVG RESPONSE SLA: UNDER 2 HRS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TealGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Need help with an order, charge, or service?",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Log a complaint in under a minute and track every update live.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onSubmitComplaint,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0F2E54)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("hero_submit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submit Complaint", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                // Quick Actions Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            label = "New Ticket",
                            icon = Icons.Outlined.AddCircleOutline,
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = onSubmitComplaint,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            label = "Track ID",
                            icon = Icons.Outlined.TrackChanges,
                            tint = TealSecondary,
                            onClick = onOpenTrack,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            label = "Live Chat",
                            icon = Icons.Outlined.ChatBubbleOutline,
                            tint = PriorityHigh,
                            onClick = onOpenChatInbox,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // KPI Metrics 2x2 Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "Ticket Summary")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard(
                                label = "Open / Triage",
                                value = openCount.toString(),
                                icon = Icons.Rounded.ConfirmationNumber,
                                accentColor = PriorityHigh,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenMyComplaints
                            )
                            MetricStatCard(
                                label = "In Progress",
                                value = inProgressCount.toString(),
                                icon = Icons.Rounded.Sync,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenMyComplaints
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard(
                                label = "Resolved",
                                value = resolvedCount.toString(),
                                icon = Icons.Rounded.CheckCircleOutline,
                                accentColor = TealSecondary,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenMyComplaints
                            )
                            MetricStatCard(
                                label = "Closed",
                                value = closedCount.toString(),
                                icon = Icons.Rounded.DoneAll,
                                accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenMyComplaints
                            )
                        }
                    }
                }

                // Recent Complaints Header
                item {
                    SectionHeader(
                        title = "Recent Complaints",
                        actionText = if (tickets.isNotEmpty()) "View All (${tickets.size})" else null,
                        onAction = onOpenMyComplaints
                    )
                }

                if (tickets.isEmpty()) {
                    item {
                        EmptyTicketsState(
                            title = "No complaints yet",
                            description = "Everything looks smooth! Tap Submit Complaint anytime you need support.",
                            actionLabel = "Submit Complaint",
                            onAction = onSubmitComplaint
                        )
                    }
                } else {
                    items(tickets.take(4), key = { it.ticketId }) { ticket ->
                        TicketCard(
                            ticket = ticket,
                            compact = compactCards,
                            onClick = { onOpenTicket(ticket.ticketId) }
                        )
                    }
                }

                // Help & Documentation Card (HCI Principle)
                item {
                    Card(
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Help & FAQ Center",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Learn how SLA timers, attachments, and escalation rules work.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
