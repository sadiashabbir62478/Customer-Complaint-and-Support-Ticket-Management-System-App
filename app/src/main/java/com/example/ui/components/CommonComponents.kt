package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.AssignmentInd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.TicketEntity
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PriorityCritical
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import com.example.ui.theme.StatusAssignedBg
import com.example.ui.theme.StatusAssignedBgDark
import com.example.ui.theme.StatusAssignedFg
import com.example.ui.theme.StatusClosedBg
import com.example.ui.theme.StatusClosedBgDark
import com.example.ui.theme.StatusClosedFg
import com.example.ui.theme.StatusProgressBg
import com.example.ui.theme.StatusProgressBgDark
import com.example.ui.theme.StatusProgressFg
import com.example.ui.theme.StatusResolvedBg
import com.example.ui.theme.StatusResolvedBgDark
import com.example.ui.theme.StatusResolvedFg
import com.example.ui.theme.StatusReviewBg
import com.example.ui.theme.StatusReviewBgDark
import com.example.ui.theme.StatusReviewFg
import com.example.ui.theme.StatusSubmittedBg
import com.example.ui.theme.StatusSubmittedBgDark
import com.example.ui.theme.StatusSubmittedFg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun isAppDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

data class StatusVisuals(
    val fg: Color,
    val bg: Color,
    val dot: Color,
    val icon: ImageVector
)

@Composable
fun ticketStatusVisuals(status: TicketStatus): StatusVisuals {
    val dark = isAppDarkTheme()
    return when (status) {
        TicketStatus.SUBMITTED -> StatusVisuals(
            fg = if (dark) Color(0xFFCBD5E1) else StatusSubmittedFg,
            bg = if (dark) StatusSubmittedBgDark else StatusSubmittedBg,
            dot = Color(0xFF64748B),
            icon = Icons.Rounded.Inbox
        )
        TicketStatus.UNDER_REVIEW -> StatusVisuals(
            fg = if (dark) Color(0xFFFCD34D) else StatusReviewFg,
            bg = if (dark) StatusReviewBgDark else StatusReviewBg,
            dot = Color(0xFFD97706),
            icon = Icons.Rounded.HourglassTop
        )
        TicketStatus.ASSIGNED -> StatusVisuals(
            fg = if (dark) Color(0xFFA5B4FC) else StatusAssignedFg,
            bg = if (dark) StatusAssignedBgDark else StatusAssignedBg,
            dot = Color(0xFF4F46E5),
            icon = Icons.Rounded.AssignmentInd
        )
        TicketStatus.IN_PROGRESS -> StatusVisuals(
            fg = if (dark) Color(0xFF93C5FD) else StatusProgressFg,
            bg = if (dark) StatusProgressBgDark else StatusProgressBg,
            dot = Color(0xFF2563EB),
            icon = Icons.Rounded.Sync
        )
        TicketStatus.RESOLVED -> StatusVisuals(
            fg = if (dark) Color(0xFF6EE7B7) else StatusResolvedFg,
            bg = if (dark) StatusResolvedBgDark else StatusResolvedBg,
            dot = Color(0xFF059669),
            icon = Icons.Rounded.CheckCircle
        )
        TicketStatus.CLOSED -> StatusVisuals(
            fg = if (dark) Color(0xFF94A3B8) else StatusClosedFg,
            bg = if (dark) StatusClosedBgDark else StatusClosedBg,
            dot = Color(0xFF64748B),
            icon = Icons.Rounded.DoneAll
        )
    }
}

fun priorityColor(priority: TicketPriority): Color = when (priority) {
    TicketPriority.LOW -> PriorityLow
    TicketPriority.MEDIUM -> PriorityMedium
    TicketPriority.HIGH -> PriorityHigh
    TicketPriority.CRITICAL -> PriorityCritical
}

fun categoryIcon(iconKey: String): ImageVector = when (iconKey.lowercase()) {
    "billing" -> Icons.Outlined.AccountBalanceWallet
    "technical" -> Icons.Outlined.Build
    "delivery" -> Icons.Outlined.LocalShipping
    "quality" -> Icons.Outlined.Inventory2
    "account" -> Icons.Outlined.Security
    "service" -> Icons.Outlined.SupportAgent
    "warranty" -> Icons.Outlined.VerifiedUser
    else -> Icons.Outlined.HelpOutline
}

fun categoryIconByName(name: String): ImageVector = when {
    name.contains("Billing", true) -> Icons.Outlined.AccountBalanceWallet
    name.contains("Technical", true) -> Icons.Outlined.Build
    name.contains("Delivery", true) -> Icons.Outlined.LocalShipping
    name.contains("Quality", true) -> Icons.Outlined.Inventory2
    name.contains("Account", true) || name.contains("Security", true) -> Icons.Outlined.Security
    name.contains("Service", true) -> Icons.Outlined.SupportAgent
    name.contains("Warranty", true) -> Icons.Outlined.VerifiedUser
    else -> Icons.Outlined.HelpOutline
}

fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val mins = TimeUnit.MILLISECONDS.toMinutes(diff)
    val hrs = TimeUnit.MILLISECONDS.toHours(diff)
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hrs < 24 -> "${hrs}h ago"
        days < 7 -> "${days}d ago"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}

fun formatFullDateTime(timestamp: Long): String =
    SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(timestamp))

fun formatShortDate(timestamp: Long): String =
    SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))

@Composable
fun TicketStatusChip(status: TicketStatus, modifier: Modifier = Modifier) {
    val visuals = ticketStatusVisuals(status)
    Surface(
        modifier = modifier,
        color = visuals.bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(visuals.dot)
            )
            Text(
                text = status.displayName,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = visuals.fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PriorityBadge(priority: TicketPriority, modifier: Modifier = Modifier) {
    val color = priorityColor(priority)
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = priority.displayName,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun RoleBadge(role: UserRole, modifier: Modifier = Modifier) {
    val (bg, fg) = when (role) {
        UserRole.CUSTOMER -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        UserRole.AGENT -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        UserRole.ADMIN -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = role.displayName,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun UserInitialsAvatar(
    name: String,
    role: UserRole = UserRole.CUSTOMER,
    size: Dp = 44.dp
) {
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "RD" }
    val bgColor = when (role) {
        UserRole.CUSTOMER -> MaterialTheme.colorScheme.primary
        UserRole.AGENT -> MaterialTheme.colorScheme.secondary
        UserRole.ADMIN -> MaterialTheme.colorScheme.tertiary
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

@Composable
fun TicketCard(
    ticket: TicketEntity,
    onClick: () -> Unit,
    compact: Boolean = false,
    showCustomerName: Boolean = false,
    modifier: Modifier = Modifier
) {
    val status = TicketStatus.fromString(ticket.status)
    val priority = TicketPriority.fromString(ticket.priority)
    val statusVisuals = ticketStatusVisuals(status)
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(if (compact) 12.dp else 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = ticket.ticketId,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    PriorityBadge(priority = priority)
                }
                TicketStatusChip(status = status)
            }
            Spacer(modifier = Modifier.height(if (compact) 6.dp else 10.dp))
            Text(
                text = ticket.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!compact) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = ticket.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            // Thin progress bar matching 6 ticket steps
            val progress = (status.stepIndex + 1) / 6f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusVisuals.dot)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = categoryIconByName(ticket.category),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (showCustomerName) "${ticket.customerName} • ${ticket.category}" else ticket.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatRelativeTime(ticket.updatedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MetricStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null
) {
    val content: @Composable () -> Unit = {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1
                )
            }
        }
    }

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) { content() }
    } else {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) { content() }
    }
}

@Composable
fun EmptyTicketsState(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_tickets)
    } else {
        null
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = R.drawable.img_empty_tickets,
            contentDescription = title,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(160.dp)
                .clip(RoundedCornerShape(24.dp))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(18.dp))
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        if (actionText != null && onAction != null) {
            androidx.compose.material3.TextButton(onClick = onAction) {
                Text(actionText)
            }
        }
    }
}

@Composable
fun DashboardHeroBanner(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_dashboard_banner)
    } else {
        null
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_dashboard_banner,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2.25f)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color(0x380B1A30))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            content()
        }
    }
}
