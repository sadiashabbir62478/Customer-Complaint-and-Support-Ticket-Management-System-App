package com.example.data.repository

import com.example.data.local.AppPreferences
import com.example.data.local.MessageEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.PasswordHasher
import com.example.data.local.ResolveDeskDatabase
import com.example.data.local.SeedData
import com.example.data.local.SessionPreferences
import com.example.data.local.TicketEntity
import com.example.data.local.TicketEventEntity
import com.example.data.local.UserEntity
import com.example.data.model.ThemePreference
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class ResolveDeskRepository(
    private val database: ResolveDeskDatabase,
    private val prefs: SessionPreferences
) {
    private val userDao = database.userDao()
    private val ticketDao = database.ticketDao()
    private val eventDao = database.ticketEventDao()
    private val messageDao = database.messageDao()
    private val notificationDao = database.notificationDao()

    val appPreferences: Flow<AppPreferences> = prefs.preferencesFlow
    val allUsers: Flow<List<UserEntity>> = userDao.observeAllUsers()
    val allAgents: Flow<List<UserEntity>> = userDao.observeUsersByRole(UserRole.AGENT.name)
    val allCustomers: Flow<List<UserEntity>> = userDao.observeUsersByRole(UserRole.CUSTOMER.name)
    val allTickets: Flow<List<TicketEntity>> = ticketDao.observeAllTickets()
    val allEvents: Flow<List<TicketEventEntity>> = eventDao.observeAllEvents()
    val allMessages: Flow<List<MessageEntity>> = messageDao.observeAllMessages()

    fun observeUserById(userId: String): Flow<UserEntity?> = userDao.observeUserById(userId)
    fun observeCustomerTickets(customerId: String): Flow<List<TicketEntity>> = ticketDao.observeCustomerTickets(customerId)
    fun observeAgentTickets(agentId: String): Flow<List<TicketEntity>> = ticketDao.observeAgentTickets(agentId)
    fun observeTicket(ticketId: String): Flow<TicketEntity?> = ticketDao.observeTicketById(ticketId)
    fun observeEvents(ticketId: String): Flow<List<TicketEventEntity>> = eventDao.observeEventsForTicket(ticketId)
    fun observeMessages(ticketId: String): Flow<List<MessageEntity>> = messageDao.observeMessagesForTicket(ticketId)
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>> = notificationDao.observeNotificationsForUser(userId)
    fun observeUnreadCount(userId: String): Flow<Int> = notificationDao.observeUnreadCount(userId)

    suspend fun ensureSeeded() {
        if (userDao.countUsers() == 0) {
            seedAll()
        }
    }

    suspend fun resetDemoData() {
        notificationDao.clearAll()
        messageDao.clearAll()
        eventDao.clearAll()
        ticketDao.clearAll()
        userDao.clearAll()
        seedAll()
    }

    private suspend fun seedAll() {
        val now = System.currentTimeMillis()
        userDao.insertUsers(SeedData.buildUsers(now))
        ticketDao.insertTickets(SeedData.buildTickets(now))
        eventDao.insertEvents(SeedData.buildEvents(now))
        messageDao.insertMessages(SeedData.buildMessages(now))
        notificationDao.insertNotifications(SeedData.buildNotifications(now))
    }

    suspend fun completeOnboarding() = prefs.setOnboardingCompleted(true)

    suspend fun updateThemePreference(mode: ThemePreference) = prefs.setThemePreference(mode)
    suspend fun updateStatusAlerts(enabled: Boolean) = prefs.setStatusAlerts(enabled)
    suspend fun updateChatAlerts(enabled: Boolean) = prefs.setChatAlerts(enabled)
    suspend fun updateSlaReminders(enabled: Boolean) = prefs.setSlaReminders(enabled)
    suspend fun updateCompactCards(enabled: Boolean) = prefs.setCompactCards(enabled)

    suspend fun login(email: String, password: String, rememberMe: Boolean): AuthResult {
        val trimmedEmail = email.trim()
        val user = userDao.getUserByEmail(trimmedEmail)
            ?: return AuthResult.Error("No account found for \"$trimmedEmail\". Try a demo role or register.")
        if (!PasswordHasher.verify(password, user.passwordHash)) {
            return AuthResult.Error("Incorrect password. Demo password is \"demo1234\".")
        }
        prefs.setCurrentUser(user.id, if (rememberMe) user.email else "")
        return AuthResult.Success(user)
    }

    suspend fun quickLoginDemo(role: UserRole): AuthResult {
        ensureSeeded()
        val id = when (role) {
            UserRole.CUSTOMER -> SeedData.DEMO_CUSTOMER_ID
            UserRole.AGENT -> SeedData.DEMO_AGENT_ID
            UserRole.ADMIN -> SeedData.DEMO_ADMIN_ID
        }
        val user = userDao.getUserById(id)
            ?: return AuthResult.Error("Demo account unavailable. Reset demo data in Settings.")
        prefs.setCurrentUser(user.id, user.email)
        return AuthResult.Success(user)
    }

    suspend fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): AuthResult {
        val trimmedEmail = email.trim().lowercase()
        val existing = userDao.getUserByEmail(trimmedEmail)
        if (existing != null) {
            return AuthResult.Error("An account with this email already exists. Please sign in instead.")
        }
        val newUser = UserEntity(
            id = "usr_${UUID.randomUUID().toString().take(8)}",
            fullName = fullName.trim(),
            email = trimmedEmail,
            passwordHash = PasswordHasher.hash(password),
            phone = phone.trim(),
            address = "",
            department = "Standard Account",
            role = UserRole.CUSTOMER.name,
            createdAt = System.currentTimeMillis()
        )
        userDao.insertUser(newUser)
        prefs.setCurrentUser(null, trimmedEmail)
        return AuthResult.Success(newUser)
    }

    suspend fun logout() {
        prefs.setCurrentUser(null)
    }

    suspend fun updateProfile(
        user: UserEntity,
        fullName: String,
        phone: String,
        address: String,
        department: String
    ): UserEntity {
        val updated = user.copy(
            fullName = fullName.trim(),
            phone = phone.trim(),
            address = address.trim(),
            department = department.trim().ifEmpty { user.department }
        )
        userDao.updateUser(updated)
        return updated
    }

    suspend fun submitComplaint(
        customer: UserEntity,
        title: String,
        category: String,
        description: String,
        priority: TicketPriority,
        attachmentUri: String?,
        attachmentName: String?
    ): TicketEntity {
        val now = System.currentTimeMillis()
        val existingCount = ticketDao.countTickets()
        val ticketNum = 1047 + existingCount
        val ticketId = "RD-2026-$ticketNum"
        val ticket = TicketEntity(
            ticketId = ticketId,
            customerId = customer.id,
            customerName = customer.fullName,
            customerEmail = customer.email,
            title = title.trim(),
            category = category,
            description = description.trim(),
            priority = priority.name,
            status = TicketStatus.SUBMITTED.name,
            attachmentUri = attachmentUri,
            attachmentName = attachmentName,
            createdAt = now,
            updatedAt = now
        )
        ticketDao.insertTicket(ticket)
        eventDao.insertEvent(
            TicketEventEntity(
                ticketId = ticketId,
                status = TicketStatus.SUBMITTED.name,
                title = "Complaint Submitted",
                note = "Ticket created with ${priority.displayName} priority under $category.",
                actorName = customer.fullName,
                actorRole = customer.role,
                timestamp = now
            )
        )
        messageDao.insertMessage(
            MessageEntity(
                ticketId = ticketId,
                senderId = customer.id,
                senderName = customer.fullName,
                senderRole = customer.role,
                body = description.trim(),
                isInternalNote = false,
                timestamp = now
            )
        )
        // Notify customer & admin
        notificationDao.insertNotifications(
            listOf(
                NotificationEntity(
                    userId = customer.id,
                    ticketId = ticketId,
                    title = "Ticket Submitted",
                    message = "Your complaint $ticketId has been received and queued for review.",
                    type = "SUBMITTED",
                    timestamp = now
                ),
                NotificationEntity(
                    userId = SeedData.DEMO_ADMIN_ID,
                    ticketId = ticketId,
                    title = "New ${priority.displayName} Ticket",
                    message = "${customer.fullName} submitted $ticketId — \"${title.trim()}\".",
                    type = "SUBMITTED",
                    timestamp = now
                )
            )
        )
        return ticket
    }

    suspend fun assignAgent(
        ticketId: String,
        agent: UserEntity,
        actor: UserEntity
    ) {
        val current = ticketDao.getTicketById(ticketId) ?: return
        val now = System.currentTimeMillis()
        val nextStatus = if (current.status == TicketStatus.SUBMITTED.name || current.status == TicketStatus.UNDER_REVIEW.name) {
            TicketStatus.ASSIGNED.name
        } else {
            current.status
        }
        ticketDao.updateTicket(
            current.copy(
                assignedAgentId = agent.id,
                assignedAgentName = agent.fullName,
                status = nextStatus,
                updatedAt = now
            )
        )
        eventDao.insertEvent(
            TicketEventEntity(
                ticketId = ticketId,
                status = nextStatus,
                title = "Assigned to ${agent.fullName}",
                note = "Routed by ${actor.fullName} (${UserRole.fromString(actor.role).displayName}).",
                actorName = actor.fullName,
                actorRole = actor.role,
                timestamp = now
            )
        )
        notificationDao.insertNotifications(
            listOf(
                NotificationEntity(
                    userId = current.customerId,
                    ticketId = ticketId,
                    title = "Agent Assigned",
                    message = "${agent.fullName} has been assigned to your ticket $ticketId.",
                    type = "ASSIGNED",
                    timestamp = now
                ),
                NotificationEntity(
                    userId = agent.id,
                    ticketId = ticketId,
                    title = "New Ticket Assigned",
                    message = "$ticketId (${current.priority}) assigned to you by ${actor.fullName}.",
                    type = "ASSIGNED",
                    timestamp = now
                )
            )
        )
    }

    suspend fun updateTicketPriority(
        ticketId: String,
        priority: TicketPriority,
        actor: UserEntity
    ) {
        val current = ticketDao.getTicketById(ticketId) ?: return
        if (current.priority == priority.name) return
        val now = System.currentTimeMillis()
        ticketDao.updateTicket(current.copy(priority = priority.name, updatedAt = now))
        eventDao.insertEvent(
            TicketEventEntity(
                ticketId = ticketId,
                status = current.status,
                title = "Priority Changed to ${priority.displayName}",
                note = "Updated by ${actor.fullName}. Target SLA: ${priority.slaHours}h.",
                actorName = actor.fullName,
                actorRole = actor.role,
                timestamp = now
            )
        )
    }

    suspend fun updateTicketStatus(
        ticketId: String,
        newStatus: TicketStatus,
        note: String,
        actor: UserEntity
    ) {
        val current = ticketDao.getTicketById(ticketId) ?: return
        val now = System.currentTimeMillis()
        val resolvedAt = if (newStatus == TicketStatus.RESOLVED || newStatus == TicketStatus.CLOSED) {
            current.resolvedAt ?: now
        } else {
            null
        }
        ticketDao.updateTicket(
            current.copy(
                status = newStatus.name,
                updatedAt = now,
                resolvedAt = resolvedAt
            )
        )
        eventDao.insertEvent(
            TicketEventEntity(
                ticketId = ticketId,
                status = newStatus.name,
                title = "Status: ${newStatus.displayName}",
                note = note.trim().ifEmpty { newStatus.description },
                actorName = actor.fullName,
                actorRole = actor.role,
                timestamp = now
            )
        )
        val notifType = if (newStatus == TicketStatus.RESOLVED) "RESOLVED" else "STATUS"
        notificationDao.insertNotification(
            NotificationEntity(
                userId = current.customerId,
                ticketId = ticketId,
                title = if (newStatus == TicketStatus.RESOLVED) "Ticket Resolved" else "Status Updated",
                message = "$ticketId is now ${newStatus.displayName}. ${note.trim()}".trim(),
                type = notifType,
                timestamp = now
            )
        )
    }

    suspend fun sendMessage(
        ticketId: String,
        sender: UserEntity,
        body: String,
        isInternalNote: Boolean
    ) {
        val current = ticketDao.getTicketById(ticketId) ?: return
        val now = System.currentTimeMillis()
        messageDao.insertMessage(
            MessageEntity(
                ticketId = ticketId,
                senderId = sender.id,
                senderName = sender.fullName,
                senderRole = sender.role,
                body = body.trim(),
                isInternalNote = isInternalNote,
                timestamp = now
            )
        )
        ticketDao.updateTicket(current.copy(updatedAt = now))
        if (!isInternalNote) {
            val recipientId = if (sender.role == UserRole.CUSTOMER.name) {
                current.assignedAgentId ?: SeedData.DEMO_ADMIN_ID
            } else {
                current.customerId
            }
            notificationDao.insertNotification(
                NotificationEntity(
                    userId = recipientId,
                    ticketId = ticketId,
                    title = "New Reply on $ticketId",
                    message = "${sender.fullName}: ${body.trim().take(80)}",
                    type = "MESSAGE",
                    timestamp = now
                )
            )
        }
    }

    suspend fun markNotificationRead(id: Long) = notificationDao.markRead(id)
    suspend fun markAllNotificationsRead(userId: String) = notificationDao.markAllRead(userId)
    suspend fun deleteNotification(id: Long) = notificationDao.deleteById(id)

    suspend fun getFirstUserId(): String? = appPreferences.first().currentUserId
}
