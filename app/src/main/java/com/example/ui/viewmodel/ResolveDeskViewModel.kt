package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.MessageEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.TicketEntity
import com.example.data.local.TicketEventEntity
import com.example.data.local.UserEntity
import com.example.data.model.ThemePreference
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import com.example.data.repository.AuthResult
import com.example.data.repository.ResolveDeskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class SessionState {
    data object Loading : SessionState()
    data class Authenticated(val user: UserEntity) : SessionState()
    data object Unauthenticated : SessionState()
}

@OptIn(ExperimentalCoroutinesApi::class)
class ResolveDeskViewModel(
    private val repository: ResolveDeskRepository
) : ViewModel() {

    private val _isSeeded = MutableStateFlow(false)
    val isSeeded: StateFlow<Boolean> = _isSeeded.asStateFlow()

    val preferences: StateFlow<AppPreferences> = repository.appPreferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    val currentUser: StateFlow<UserEntity?> = preferences
        .flatMapLatest { prefs ->
            val id = prefs.currentUserId
            if (id.isNullOrBlank()) flowOf(null) else repository.observeUserById(id)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val allTickets: StateFlow<List<TicketEntity>> = repository.allTickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEvents: StateFlow<List<TicketEventEntity>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAgents: StateFlow<List<UserEntity>> = repository.allAgents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomers: StateFlow<List<UserEntity>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMessages: StateFlow<List<MessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentUserTickets: StateFlow<List<TicketEntity>> = currentUser
        .flatMapLatest { user ->
            when {
                user == null -> flowOf(emptyList())
                user.role == UserRole.CUSTOMER.name -> repository.observeCustomerTickets(user.id)
                user.role == UserRole.AGENT.name -> repository.observeAgentTickets(user.id)
                else -> repository.allTickets
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentNotifications: StateFlow<List<NotificationEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeNotifications(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(0) else repository.observeUnreadCount(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow("billing")
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeded.value = true
        }
    }

    fun clearAuthMessage() {
        _authMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun observeTicket(ticketId: String): StateFlow<TicketEntity?> =
        repository.observeTicket(ticketId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun observeTicketEvents(ticketId: String): StateFlow<List<TicketEventEntity>> =
        repository.observeEvents(ticketId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeTicketMessages(ticketId: String): StateFlow<List<MessageEntity>> =
        repository.observeMessages(ticketId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.completeOnboarding()
            onDone()
        }
    }

    fun login(
        email: String,
        password: String,
        rememberMe: Boolean,
        onSuccess: (UserEntity) -> Unit
    ) {
        viewModelScope.launch {
            _authMessage.value = null
            when (val result = repository.login(email, password, rememberMe)) {
                is AuthResult.Success -> onSuccess(result.user)
                is AuthResult.Error -> _authMessage.value = result.message
            }
        }
    }

    fun quickDemoLogin(role: UserRole, onSuccess: (UserEntity) -> Unit) {
        viewModelScope.launch {
            _authMessage.value = null
            when (val result = repository.quickLoginDemo(role)) {
                is AuthResult.Success -> {
                    _toastMessage.value = "Signed in as ${result.user.fullName} (${role.displayName})"
                    onSuccess(result.user)
                }
                is AuthResult.Error -> _authMessage.value = result.message
            }
        }
    }

    fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authMessage.value = null
            when (val result = repository.registerCustomer(fullName, email, phone, password)) {
                is AuthResult.Success -> {
                    _toastMessage.value = "Account created! Please sign in with your new credentials."
                    onSuccess()
                }
                is AuthResult.Error -> _authMessage.value = result.message
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onDone()
        }
    }

    fun updateProfile(
        fullName: String,
        phone: String,
        address: String,
        department: String,
        onSuccess: () -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.updateProfile(user, fullName, phone, address, department)
            _toastMessage.value = "Profile saved successfully"
            onSuccess()
        }
    }

    fun submitComplaint(
        title: String,
        category: String,
        description: String,
        priority: TicketPriority,
        attachmentUri: String?,
        attachmentName: String?,
        onCreated: (TicketEntity) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val ticket = repository.submitComplaint(
                customer = user,
                title = title,
                category = category,
                description = description,
                priority = priority,
                attachmentUri = attachmentUri,
                attachmentName = attachmentName
            )
            _toastMessage.value = "Ticket ${ticket.ticketId} submitted!"
            onCreated(ticket)
        }
    }

    fun assignAgent(ticketId: String, agent: UserEntity) {
        val actor = currentUser.value ?: return
        viewModelScope.launch {
            repository.assignAgent(ticketId, agent, actor)
            _toastMessage.value = "Assigned $ticketId to ${agent.fullName}"
        }
    }

    fun updatePriority(ticketId: String, priority: TicketPriority) {
        val actor = currentUser.value ?: return
        viewModelScope.launch {
            repository.updateTicketPriority(ticketId, priority, actor)
            _toastMessage.value = "Priority updated to ${priority.displayName}"
        }
    }

    fun updateStatus(ticketId: String, newStatus: TicketStatus, note: String) {
        val actor = currentUser.value ?: return
        viewModelScope.launch {
            repository.updateTicketStatus(ticketId, newStatus, note, actor)
            _toastMessage.value = "Ticket marked ${newStatus.displayName}"
        }
    }

    fun sendMessage(ticketId: String, body: String, isInternalNote: Boolean) {
        val sender = currentUser.value ?: return
        if (body.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(ticketId, sender, body, isInternalNote)
            if (isInternalNote) {
                _toastMessage.value = "Internal note added (visible to staff only)"
            }
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.markAllNotificationsRead(user.id)
            _toastMessage.value = "All notifications marked read"
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            repository.deleteNotification(id)
            _toastMessage.value = "Notification removed"
        }
    }

    fun updateTheme(mode: ThemePreference) {
        viewModelScope.launch { repository.updateThemePreference(mode) }
    }

    fun updateStatusAlerts(enabled: Boolean) {
        viewModelScope.launch { repository.updateStatusAlerts(enabled) }
    }

    fun updateChatAlerts(enabled: Boolean) {
        viewModelScope.launch { repository.updateChatAlerts(enabled) }
    }

    fun updateSlaReminders(enabled: Boolean) {
        viewModelScope.launch { repository.updateSlaReminders(enabled) }
    }

    fun updateCompactCards(enabled: Boolean) {
        viewModelScope.launch { repository.updateCompactCards(enabled) }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            _toastMessage.value = "Sample tickets and demo records restored"
        }
    }

    class Factory(private val repository: ResolveDeskRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ResolveDeskViewModel(repository) as T
        }
    }
}
