package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val phone: String,
    val address: String,
    val department: String,
    val role: String, // UserRole.name
    val isActive: Boolean = true,
    val createdAt: Long
)

@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey val ticketId: String, // e.g., RD-2026-1042
    val customerId: String,
    val customerName: String,
    val customerEmail: String,
    val title: String,
    val category: String,
    val description: String,
    val priority: String, // TicketPriority.name
    val status: String,   // TicketStatus.name
    val assignedAgentId: String? = null,
    val assignedAgentName: String? = null,
    val attachmentUri: String? = null,
    val attachmentName: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val resolvedAt: Long? = null
)

@Entity(tableName = "ticket_events")
data class TicketEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ticketId: String,
    val status: String,
    val title: String,
    val note: String,
    val actorName: String,
    val actorRole: String,
    val timestamp: Long
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ticketId: String,
    val senderId: String,
    val senderName: String,
    val senderRole: String,
    val body: String,
    val isInternalNote: Boolean = false,
    val timestamp: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val ticketId: String?,
    val title: String,
    val message: String,
    val type: String, // SUBMITTED, STATUS, ASSIGNED, MESSAGE, RESOLVED
    val isRead: Boolean = false,
    val timestamp: Long
)
