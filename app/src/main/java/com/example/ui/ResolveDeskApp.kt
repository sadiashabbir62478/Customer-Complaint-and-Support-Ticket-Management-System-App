package com.example.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.UserEntity
import com.example.data.model.ComplaintCategories
import com.example.data.model.ThemePreference
import com.example.data.model.UserRole
import com.example.ui.screens.AdminAnalyticsScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminUsersScreen
import com.example.ui.screens.AgentDashboardScreen
import com.example.ui.screens.ChatInboxScreen
import com.example.ui.screens.ComplaintDetailsScreen
import com.example.ui.screens.CustomerHomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MyComplaintsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SelectCategoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SubmitComplaintScreen
import com.example.ui.screens.SupportChatScreen
import com.example.ui.screens.TrackTicketScreen
import com.example.ui.theme.ResolveDeskTheme
import com.example.ui.viewmodel.ResolveDeskViewModel

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CUSTOMER_HOME = "customer_home"
    const val SELECT_CATEGORY = "select_category"
    const val SUBMIT_COMPLAINT = "submit_complaint"
    const val MY_COMPLAINTS = "my_complaints"
    const val COMPLAINT_DETAILS = "complaint_details/{ticketId}"
    const val TRACK_TICKET = "track_ticket?ticketId={ticketId}"
    const val CHAT_INBOX = "chat_inbox"
    const val SUPPORT_CHAT = "support_chat/{ticketId}"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_COMPLAINTS = "admin_complaints"
    const val ADMIN_USERS = "admin_users"
    const val ADMIN_ANALYTICS = "admin_analytics"
    const val AGENT_DASHBOARD = "agent_dashboard"

    fun complaintDetails(ticketId: String) = "complaint_details/$ticketId"
    fun trackTicket(ticketId: String? = null) =
        if (ticketId.isNullOrBlank()) "track_ticket" else "track_ticket?ticketId=$ticketId"
    fun supportChat(ticketId: String) = "support_chat/$ticketId"
}

private data class NavTabItem(
    val route: String,
    val matchPrefix: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showBadge: Boolean = false
)

private fun homeRouteForRole(role: UserRole): String = when (role) {
    UserRole.CUSTOMER -> Routes.CUSTOMER_HOME
    UserRole.AGENT -> Routes.AGENT_DASHBOARD
    UserRole.ADMIN -> Routes.ADMIN_DASHBOARD
}

private fun tabsForRole(role: UserRole): List<NavTabItem> = when (role) {
    UserRole.CUSTOMER -> listOf(
        NavTabItem(Routes.CUSTOMER_HOME, Routes.CUSTOMER_HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
        NavTabItem(Routes.MY_COMPLAINTS, Routes.MY_COMPLAINTS, "Tickets", Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber),
        NavTabItem(Routes.trackTicket(), "track_ticket", "Track", Icons.Rounded.TrackChanges, Icons.Outlined.TrackChanges),
        NavTabItem(Routes.NOTIFICATIONS, Routes.NOTIFICATIONS, "Alerts", Icons.Rounded.Notifications, Icons.Outlined.Notifications, showBadge = true),
        NavTabItem(Routes.PROFILE, Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
    )
    UserRole.AGENT -> listOf(
        NavTabItem(Routes.AGENT_DASHBOARD, Routes.AGENT_DASHBOARD, "Queue", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
        NavTabItem(Routes.CHAT_INBOX, Routes.CHAT_INBOX, "Chat", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
        NavTabItem(Routes.trackTicket(), "track_ticket", "Track", Icons.Rounded.TrackChanges, Icons.Outlined.TrackChanges),
        NavTabItem(Routes.NOTIFICATIONS, Routes.NOTIFICATIONS, "Alerts", Icons.Rounded.Notifications, Icons.Outlined.Notifications, showBadge = true),
        NavTabItem(Routes.PROFILE, Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
    )
    UserRole.ADMIN -> listOf(
        NavTabItem(Routes.ADMIN_DASHBOARD, Routes.ADMIN_DASHBOARD, "Overview", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
        NavTabItem(Routes.ADMIN_COMPLAINTS, Routes.ADMIN_COMPLAINTS, "Tickets", Icons.Rounded.ConfirmationNumber, Icons.Outlined.ConfirmationNumber),
        NavTabItem(Routes.ADMIN_USERS, Routes.ADMIN_USERS, "Team", Icons.Rounded.Group, Icons.Outlined.Group),
        NavTabItem(Routes.ADMIN_ANALYTICS, Routes.ADMIN_ANALYTICS, "Reports", Icons.Rounded.Assessment, Icons.Outlined.Assessment),
        NavTabItem(Routes.PROFILE, Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
    )
}

@Composable
fun ResolveDeskApp(viewModel: ResolveDeskViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isSeeded by viewModel.isSeeded.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val authMessage by viewModel.authMessage.collectAsStateWithLifecycle()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsStateWithLifecycle()
    val allTickets by viewModel.allTickets.collectAsStateWithLifecycle()
    val allEvents by viewModel.allEvents.collectAsStateWithLifecycle()
    val currentUserTickets by viewModel.currentUserTickets.collectAsStateWithLifecycle()
    val allAgents by viewModel.allAgents.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()
    val allMessages by viewModel.allMessages.collectAsStateWithLifecycle()
    val notifications by viewModel.currentNotifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()

    val darkTheme = when (prefs.themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    ResolveDeskTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        LaunchedEffect(toastMessage) {
            val msg = toastMessage
            if (msg != null) {
                snackbarHostState.showSnackbar(msg)
                viewModel.clearToast()
            }
        }

        val activeUser = currentUser
        val activeRole = activeUser?.let { UserRole.fromString(it.role) } ?: UserRole.CUSTOMER
        val topLevelPrefixes = remember(activeRole) {
            tabsForRole(activeRole).map { it.matchPrefix }.toSet()
        }
        val showChrome = activeUser != null && currentRoute != null && topLevelPrefixes.any { currentRoute.startsWith(it) }

        fun navigateAfterAuth(user: UserEntity) {
            val target = homeRouteForRole(UserRole.fromString(user.role))
            navController.navigate(target) {
                popUpTo(0) { inclusive = true }
            }
        }

        fun navigateToTab(nav: NavHostController, route: String) {
            nav.navigate(route) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showChrome && !useRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            tabsForRole(activeRole).forEach { tab ->
                                val selected = currentRoute?.startsWith(tab.matchPrefix) == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(navController, tab.route) },
                                    modifier = Modifier.testTag("nav_${tab.label.lowercase()}"),
                                    icon = {
                                        if (tab.showBadge && unreadCount > 0) {
                                            BadgedBox(badge = { Badge { Text(unreadCount.coerceAtMost(9).toString()) } }) {
                                                Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label)
                                            }
                                        } else {
                                            Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label)
                                        }
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }
                }
            ) { outerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(outerPadding)
                ) {
                    if (showChrome && useRail) {
                        NavigationRail {
                            tabsForRole(activeRole).forEach { tab ->
                                val selected = currentRoute?.startsWith(tab.matchPrefix) == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(navController, tab.route) },
                                    icon = {
                                        if (tab.showBadge && unreadCount > 0) {
                                            BadgedBox(badge = { Badge { Text(unreadCount.coerceAtMost(9).toString()) } }) {
                                                Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label)
                                            }
                                        } else {
                                            Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.label)
                                        }
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.SPLASH
                        ) {
                            composable(Routes.SPLASH) {
                                SplashScreen(
                                    isReady = isSeeded,
                                    onFinished = {
                                        val user = currentUser
                                        val destination = when {
                                            user != null -> homeRouteForRole(UserRole.fromString(user.role))
                                            !prefs.hasCompletedOnboarding -> Routes.ONBOARDING
                                            else -> Routes.LOGIN
                                        }
                                        navController.navigate(destination) {
                                            popUpTo(Routes.SPLASH) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(Routes.ONBOARDING) {
                                OnboardingScreen(
                                    onGetStarted = {
                                        viewModel.completeOnboarding {
                                            navController.navigate(Routes.LOGIN) {
                                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            }

                            composable(Routes.LOGIN) {
                                LoginScreen(
                                    rememberedEmail = prefs.rememberEmail,
                                    authError = authMessage,
                                    onClearError = { viewModel.clearAuthMessage() },
                                    onLogin = { email, password, rememberMe ->
                                        viewModel.login(email, password, rememberMe) { user ->
                                            navigateAfterAuth(user)
                                        }
                                    },
                                    onDemoLogin = { role ->
                                        viewModel.quickDemoLogin(role) { user ->
                                            navigateAfterAuth(user)
                                        }
                                    },
                                    onNavigateToRegister = {
                                        viewModel.clearAuthMessage()
                                        navController.navigate(Routes.REGISTER)
                                    }
                                )
                            }

                            composable(Routes.REGISTER) {
                                RegisterScreen(
                                    authError = authMessage,
                                    onClearError = { viewModel.clearAuthMessage() },
                                    onRegister = { name, email, phone, password ->
                                        viewModel.registerCustomer(name, email, phone, password) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onBackToLogin = {
                                        viewModel.clearAuthMessage()
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(Routes.CUSTOMER_HOME) {
                                val user = currentUser ?: return@composable
                                CustomerHomeScreen(
                                    user = user,
                                    tickets = currentUserTickets,
                                    unreadCount = unreadCount,
                                    compactCards = prefs.compactCardsEnabled,
                                    onSubmitComplaint = { navController.navigate(Routes.SELECT_CATEGORY) },
                                    onOpenMyComplaints = { navigateToTab(navController, Routes.MY_COMPLAINTS) },
                                    onOpenTrack = { navigateToTab(navController, Routes.trackTicket()) },
                                    onOpenChatInbox = { navController.navigate(Routes.CHAT_INBOX) },
                                    onOpenNotifications = { navigateToTab(navController, Routes.NOTIFICATIONS) },
                                    onOpenTicket = { id -> navController.navigate(Routes.complaintDetails(id)) },
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                                )
                            }

                            composable(Routes.SELECT_CATEGORY) {
                                SelectCategoryScreen(
                                    selectedCategoryId = selectedCategoryId,
                                    onCategorySelected = { category ->
                                        viewModel.selectCategory(category.id)
                                        navController.navigate(Routes.SUBMIT_COMPLAINT)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.SUBMIT_COMPLAINT) {
                                val category = ComplaintCategories.byId(selectedCategoryId)
                                SubmitComplaintScreen(
                                    category = category,
                                    onChangeCategory = { navController.popBackStack() },
                                    onSubmit = { title, catName, desc, priority, uri, name, onCreated ->
                                        viewModel.submitComplaint(title, catName, desc, priority, uri, name, onCreated)
                                    },
                                    onViewDetails = { id ->
                                        navController.navigate(Routes.complaintDetails(id)) {
                                            popUpTo(Routes.CUSTOMER_HOME) { inclusive = false }
                                        }
                                    },
                                    onTrackTicket = { id ->
                                        navController.navigate(Routes.trackTicket(id)) {
                                            popUpTo(Routes.CUSTOMER_HOME) { inclusive = false }
                                        }
                                    },
                                    onGoToMyComplaints = {
                                        navController.navigate(Routes.MY_COMPLAINTS) {
                                            popUpTo(Routes.CUSTOMER_HOME) { inclusive = false }
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.MY_COMPLAINTS) {
                                MyComplaintsScreen(
                                    title = "My Complaints",
                                    tickets = currentUserTickets,
                                    compactCards = prefs.compactCardsEnabled,
                                    onSubmitComplaint = { navController.navigate(Routes.SELECT_CATEGORY) },
                                    onOpenTicket = { id -> navController.navigate(Routes.complaintDetails(id)) }
                                )
                            }

                            composable(
                                route = Routes.COMPLAINT_DETAILS,
                                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
                            ) { entry ->
                                val ticketId = entry.arguments?.getString("ticketId") ?: return@composable
                                val user = currentUser ?: return@composable
                                val ticket by viewModel.observeTicket(ticketId).collectAsStateWithLifecycle()
                                val events by viewModel.observeTicketEvents(ticketId).collectAsStateWithLifecycle()
                                ComplaintDetailsScreen(
                                    ticket = ticket,
                                    events = events,
                                    currentUser = user,
                                    agents = allAgents,
                                    onBack = { navController.popBackStack() },
                                    onOpenChat = { id -> navController.navigate(Routes.supportChat(id)) },
                                    onOpenTrack = { id -> navController.navigate(Routes.trackTicket(id)) },
                                    onAssignAgent = { id, agent -> viewModel.assignAgent(id, agent) },
                                    onUpdatePriority = { id, priority -> viewModel.updatePriority(id, priority) },
                                    onUpdateStatus = { id, status, note -> viewModel.updateStatus(id, status, note) },
                                    onCopiedToast = { msg -> viewModel.showToast(msg) }
                                )
                            }

                            composable(
                                route = Routes.TRACK_TICKET,
                                arguments = listOf(
                                    navArgument("ticketId") {
                                        type = NavType.StringType
                                        nullable = true
                                        defaultValue = null
                                    }
                                )
                            ) { entry ->
                                val initialId = entry.arguments?.getString("ticketId")
                                val ticketsPool = if (activeRole == UserRole.CUSTOMER) currentUserTickets else allTickets
                                val activeId = initialId ?: ticketsPool.firstOrNull()?.ticketId ?: ""
                                val eventsMap = remember(allEvents) { allEvents.groupBy { it.ticketId } }
                                TrackTicketScreen(
                                    allTickets = ticketsPool,
                                    initialTicketId = activeId.ifBlank { null },
                                    eventsProvider = { id -> eventsMap[id] ?: emptyList() },
                                    onOpenDetails = { id -> navController.navigate(Routes.complaintDetails(id)) },
                                    onOpenChat = { id -> navController.navigate(Routes.supportChat(id)) }
                                )
                            }

                            composable(Routes.CHAT_INBOX) {
                                val user = currentUser ?: return@composable
                                val ticketsPool = if (activeRole == UserRole.CUSTOMER) currentUserTickets else allTickets
                                ChatInboxScreen(
                                    tickets = ticketsPool,
                                    allMessages = allMessages,
                                    currentUser = user,
                                    onOpenChat = { id -> navController.navigate(Routes.supportChat(id)) }
                                )
                            }

                            composable(
                                route = Routes.SUPPORT_CHAT,
                                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
                            ) { entry ->
                                val ticketId = entry.arguments?.getString("ticketId") ?: return@composable
                                val user = currentUser ?: return@composable
                                val ticket by viewModel.observeTicket(ticketId).collectAsStateWithLifecycle()
                                val messages by viewModel.observeTicketMessages(ticketId).collectAsStateWithLifecycle()
                                SupportChatScreen(
                                    ticket = ticket,
                                    messages = messages,
                                    currentUser = user,
                                    onSendMessage = { body, internal -> viewModel.sendMessage(ticketId, body, internal) },
                                    onOpenDetails = { id -> navController.navigate(Routes.complaintDetails(id)) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.NOTIFICATIONS) {
                                NotificationsScreen(
                                    notifications = notifications,
                                    onMarkRead = { viewModel.markNotificationRead(it) },
                                    onMarkAllRead = { viewModel.markAllNotificationsRead() },
                                    onDelete = { viewModel.deleteNotification(it) },
                                    onOpenTicket = { id -> navController.navigate(Routes.complaintDetails(id)) }
                                )
                            }

                            composable(Routes.PROFILE) {
                                val user = currentUser ?: return@composable
                                ProfileScreen(
                                    user = user,
                                    tickets = if (activeRole == UserRole.ADMIN) allTickets else currentUserTickets,
                                    onSaveProfile = { name, phone, address, dept ->
                                        viewModel.updateProfile(name, phone, address, dept) {}
                                    },
                                    onSwitchRole = { newRole ->
                                        viewModel.quickDemoLogin(newRole) { switched ->
                                            navigateAfterAuth(switched)
                                        }
                                    },
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                    onLogout = {
                                        viewModel.logout {
                                            navController.navigate(Routes.LOGIN) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            }

                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    prefs = prefs,
                                    onThemeChange = { viewModel.updateTheme(it) },
                                    onStatusAlertsChange = { viewModel.updateStatusAlerts(it) },
                                    onChatAlertsChange = { viewModel.updateChatAlerts(it) },
                                    onSlaRemindersChange = { viewModel.updateSlaReminders(it) },
                                    onCompactCardsChange = { viewModel.updateCompactCards(it) },
                                    onResetDemoData = { viewModel.resetDemoData() },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.ADMIN_DASHBOARD) {
                                val admin = currentUser ?: return@composable
                                AdminDashboardScreen(
                                    admin = admin,
                                    allTickets = allTickets,
                                    customers = allCustomers,
                                    agents = allAgents,
                                    unreadCount = unreadCount,
                                    onOpenTickets = { navigateToTab(navController, Routes.ADMIN_COMPLAINTS) },
                                    onOpenAnalytics = { navigateToTab(navController, Routes.ADMIN_ANALYTICS) },
                                    onOpenTicket = { id -> navController.navigate(Routes.complaintDetails(id)) },
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) }
                                )
                            }

                            composable(Routes.ADMIN_COMPLAINTS) {
                                MyComplaintsScreen(
                                    title = "All Complaints",
                                    tickets = allTickets,
                                    showCustomerName = true,
                                    showSubmitFab = false,
                                    compactCards = prefs.compactCardsEnabled,
                                    onSubmitComplaint = {},
                                    onOpenTicket = { id -> navController.navigate(Routes.complaintDetails(id)) }
                                )
                            }

                            composable(Routes.ADMIN_USERS) {
                                AdminUsersScreen(
                                    customers = allCustomers,
                                    agents = allAgents,
                                    allTickets = allTickets
                                )
                            }

                            composable(Routes.ADMIN_ANALYTICS) {
                                AdminAnalyticsScreen(
                                    allTickets = allTickets,
                                    agents = allAgents
                                )
                            }

                            composable(Routes.AGENT_DASHBOARD) {
                                val agent = currentUser ?: return@composable
                                AgentDashboardScreen(
                                    agent = agent,
                                    assignedTickets = currentUserTickets,
                                    unreadCount = unreadCount,
                                    compactCards = prefs.compactCardsEnabled,
                                    onOpenTicket = { id -> navController.navigate(Routes.complaintDetails(id)) },
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
