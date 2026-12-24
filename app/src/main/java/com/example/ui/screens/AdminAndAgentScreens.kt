package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AssignmentLate
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TicketEntity
import com.example.data.local.UserEntity
import com.example.data.model.ComplaintCategories
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import com.example.ui.components.AgentWorkloadChart
import com.example.ui.components.CategoryBarChart
import com.example.ui.components.DashboardHeroBanner
import com.example.ui.components.EmptyTicketsState
import com.example.ui.components.MetricStatCard
import com.example.ui.components.PriorityColumnChart
import com.example.ui.components.RoleBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusDonutChart
import com.example.ui.components.TicketCard
import com.example.ui.components.UserInitialsAvatar
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PriorityCritical
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.TealGlow
import com.example.ui.theme.TealSecondary

@Composable
fun AdminDashboardScreen(
    admin: UserEntity,
    allTickets: List<TicketEntity>,
    customers: List<UserEntity>,
    agents: List<UserEntity>,
    unreadCount: Int,
    onOpenTickets: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenTicket: (String) -> Unit,
    onOpenNotifications: () -> Unit
) {
    val unassignedCount = allTickets.count { it.assignedAgentId == null && it.status != TicketStatus.CLOSED.name }
    val urgentCount = allTickets.count {
        (it.priority == TicketPriority.HIGH.name || it.priority == TicketPriority.CRITICAL.name) &&
            it.status != TicketStatus.RESOLVED.name && it.status != TicketStatus.CLOSED.name
    }
    val resolvedCount = allTickets.count {
        it.status == TicketStatus.RESOLVED.name || it.status == TicketStatus.CLOSED.name
    }
    val resolutionRate = if (allTickets.isEmpty()) 0 else ((resolvedCount * 100f) / allTickets.size).toInt()
    val triageQueue = allTickets
        .filter { it.status != TicketStatus.RESOLVED.name && it.status != TicketStatus.CLOSED.name }
        .sortedByDescending { TicketPriority.fromString(it.priority).sortOrder }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                            UserInitialsAvatar(admin.fullName, UserRole.ADMIN, size = 44.dp)
                            Column {
                                Text(
                                    text = "Admin Console",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${customers.size} customers • ${agents.size} agents online",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = onOpenNotifications) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge { Text(unreadCount.coerceAtMost(9).toString()) }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                            }
                        }
                    }
                }

                // Hero Summary Banner
                item {
                    DashboardHeroBanner {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "SYSTEM HEALTH • LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TealGlow,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "$resolutionRate% Resolution Rate",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Text(
                                    text = "$unassignedCount awaiting assignment • $urgentCount urgent active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                            Surface(
                                onClick = onOpenAnalytics,
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Outlined.Assessment, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Text("Reports", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // KPI Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard(
                                label = "Total Tickets",
                                value = allTickets.size.toString(),
                                icon = Icons.Rounded.ConfirmationNumber,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenTickets
                            )
                            MetricStatCard(
                                label = "Unassigned",
                                value = unassignedCount.toString(),
                                icon = Icons.Rounded.AssignmentLate,
                                accentColor = PriorityHigh,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenTickets
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard(
                                label = "Urgent Active",
                                value = urgentCount.toString(),
                                icon = Icons.Rounded.PriorityHigh,
                                accentColor = PriorityCritical,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenTickets
                            )
                            MetricStatCard(
                                label = "Resolved / Closed",
                                value = resolvedCount.toString(),
                                icon = Icons.Rounded.CheckCircleOutline,
                                accentColor = TealSecondary,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenAnalytics
                            )
                        }
                    }
                }

                // Status Donut Chart
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SectionHeader(
                                title = "Status Distribution",
                                actionText = "Analytics",
                                onAction = onOpenAnalytics
                            )
                            StatusDonutChart(tickets = allTickets)
                        }
                    }
                }

                // Category Volume Bar Chart
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Complaints by Category",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            CategoryBarChart(tickets = allTickets)
                        }
                    }
                }

                // Priority Escalation Queue
                item {
                    SectionHeader(
                        title = "Priority Triage Queue",
                        actionText = "Manage All",
                        onAction = onOpenTickets
                    )
                }

                items(triageQueue.take(4), key = { it.ticketId }) { ticket ->
                    TicketCard(
                        ticket = ticket,
                        showCustomerName = true,
                        onClick = { onOpenTicket(ticket.ticketId) }
                    )
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
fun AdminUsersScreen(
    customers: List<UserEntity>,
    agents: List<UserEntity>,
    allTickets: List<TicketEntity>
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Customers (${customers.size})", "Support Agents (${agents.size})")

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        text = "Team & Customers",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Directory of registered customers and active support specialists.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label) }
                        )
                    }
                }

                val list = if (selectedTab == 0) customers else agents
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.id }) { person ->
                        val role = UserRole.fromString(person.role)
                        val count = if (role == UserRole.CUSTOMER) {
                            allTickets.count { it.customerId == person.id }
                        } else {
                            allTickets.count { it.assignedAgentId == person.id }
                        }
                        val resolved = if (role == UserRole.CUSTOMER) {
                            allTickets.count { it.customerId == person.id && (it.status == TicketStatus.RESOLVED.name || it.status == TicketStatus.CLOSED.name) }
                        } else {
                            allTickets.count { it.assignedAgentId == person.id && (it.status == TicketStatus.RESOLVED.name || it.status == TicketStatus.CLOSED.name) }
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                UserInitialsAvatar(person.fullName, role, size = 48.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(person.fullName, style = MaterialTheme.typography.titleSmall)
                                        RoleBadge(role)
                                    }
                                    Text(
                                        person.department,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Outlined.Email, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(person.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Outlined.Phone, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(person.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFamily),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (role == UserRole.CUSTOMER) "Tickets" else "Assigned",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$resolved resolved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TealSecondary
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
fun AdminAnalyticsScreen(
    allTickets: List<TicketEntity>,
    agents: List<UserEntity>
) {
    var showExportDialog by remember { mutableStateOf(false) }

    val resolvedCount = allTickets.count {
        it.status == TicketStatus.RESOLVED.name || it.status == TicketStatus.CLOSED.name
    }
    val rate = if (allTickets.isEmpty()) 0 else ((resolvedCount * 100f) / allTickets.size).toInt()
    val criticalCount = allTickets.count { it.priority == TicketPriority.CRITICAL.name }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Analytics Snapshot") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Total Logged Complaints: ${allTickets.size}", style = MaterialTheme.typography.bodyMedium)
                    Text("Resolved / Closed: $resolvedCount ($rate%)", style = MaterialTheme.typography.bodyMedium)
                    Text("Critical Severity Tickets: $criticalCount", style = MaterialTheme.typography.bodyMedium)
                    Text("Active Support Agents: ${agents.size}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Connect a backend API in ResolveDeskRepository to export CSV/PDF reports.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showExportDialog = false }) { Text("Done") }
            }
        )
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Reports & Analytics", style = MaterialTheme.typography.headlineLarge)
                            Text(
                                "Live performance metrics across all queues",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showExportDialog = true },
                            modifier = Modifier.testTag("export_analytics_btn")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = "View summary report")
                        }
                    }
                }

                // Highlight Resolution Rate Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = TealSecondary)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Overall Resolution Rate",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                                Text(
                                    "$rate%",
                                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    color = Color.White
                                )
                                Text(
                                    "$resolvedCount of ${allTickets.size} complaints resolved or closed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.TrendingUp, null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                }

                // Priority Breakdown Column Chart
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Tickets by Priority",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            PriorityColumnChart(tickets = allTickets)
                        }
                    }
                }

                // Agent Performance Chart
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                "Agent Performance Leaderboard",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "Teal fill indicates resolved tickets out of total assigned.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AgentWorkloadChart(agents = agents, tickets = allTickets)
                        }
                    }
                }

                // Category SLA Summary
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "Category Breakdown & Target SLA",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            CategoryBarChart(tickets = allTickets)
                            Spacer(modifier = Modifier.height(4.dp))
                            ComplaintCategories.all.take(4).forEach { cat ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cat.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(cat.slaLabel, style = MaterialTheme.typography.labelSmall, color = TealSecondary)
                                }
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
fun AgentDashboardScreen(
    agent: UserEntity,
    assignedTickets: List<TicketEntity>,
    unreadCount: Int,
    compactCards: Boolean,
    onOpenTicket: (String) -> Unit,
    onOpenNotifications: () -> Unit
) {
    var filterStatus by rememberSaveable { mutableStateOf<String?>(null) }

    val inProgressCount = assignedTickets.count { it.status == TicketStatus.IN_PROGRESS.name }
    val pendingAction = assignedTickets.count { it.status == TicketStatus.ASSIGNED.name }
    val resolvedCount = assignedTickets.count {
        it.status == TicketStatus.RESOLVED.name || it.status == TicketStatus.CLOSED.name
    }

    val filtered = remember(assignedTickets, filterStatus) {
        assignedTickets
            .filter { filterStatus == null || it.status == filterStatus }
            .sortedByDescending { TicketPriority.fromString(it.priority).sortOrder }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                            UserInitialsAvatar(agent.fullName, UserRole.AGENT, size = 44.dp)
                            Column {
                                Text(
                                    text = "Agent Queue",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${agent.fullName} • ${agent.department}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = onOpenNotifications) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge { Text(unreadCount.coerceAtMost(9).toString()) }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                            }
                        }
                    }
                }

                // KPI Cards
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricStatCard(
                            label = "Assigned",
                            value = assignedTickets.size.toString(),
                            icon = Icons.Rounded.ConfirmationNumber,
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatCard(
                            label = "In Progress",
                            value = inProgressCount.toString(),
                            icon = Icons.Rounded.Sync,
                            accentColor = PriorityHigh,
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatCard(
                            label = "Resolved",
                            value = resolvedCount.toString(),
                            icon = Icons.Rounded.CheckCircleOutline,
                            accentColor = TealSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterStatus == null,
                            onClick = { filterStatus = null },
                            label = { Text("All (${assignedTickets.size})") }
                        )
                        FilterChip(
                            selected = filterStatus == TicketStatus.ASSIGNED.name,
                            onClick = { filterStatus = TicketStatus.ASSIGNED.name },
                            label = { Text("New Assigned ($pendingAction)") }
                        )
                        FilterChip(
                            selected = filterStatus == TicketStatus.IN_PROGRESS.name,
                            onClick = { filterStatus = TicketStatus.IN_PROGRESS.name },
                            label = { Text("In Progress ($inProgressCount)") }
                        )
                        FilterChip(
                            selected = filterStatus == TicketStatus.RESOLVED.name,
                            onClick = { filterStatus = TicketStatus.RESOLVED.name },
                            label = { Text("Resolved ($resolvedCount)") }
                        )
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyTicketsState(
                            title = "Queue is clear",
                            description = "No complaints match the selected filter right now."
                        )
                    }
                } else {
                    items(filtered, key = { it.ticketId }) { ticket ->
                        TicketCard(
                            ticket = ticket,
                            compact = compactCards,
                            showCustomerName = true,
                            onClick = { onOpenTicket(ticket.ticketId) }
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}
