package com.example.data.model

enum class UserRole(val displayName: String, val shortLabel: String) {
    CUSTOMER("Customer", "Customer"),
    AGENT("Support Agent", "Agent"),
    ADMIN("Administrator", "Admin");

    companion object {
        fun fromString(value: String): UserRole =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: CUSTOMER
    }
}

enum class TicketStatus(val displayName: String, val stepIndex: Int, val description: String) {
    SUBMITTED("Submitted", 0, "Your complaint has been received and logged."),
    UNDER_REVIEW("Under Review", 1, "Support triage team is verifying your details."),
    ASSIGNED("Assigned", 2, "A specialist support agent has been assigned."),
    IN_PROGRESS("In Progress", 3, "Actively investigating and working on a fix."),
    RESOLVED("Resolved", 4, "Solution provided. Please review and confirm."),
    CLOSED("Closed", 5, "Ticket completed and archived.");

    companion object {
        fun fromString(value: String): TicketStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SUBMITTED
    }
}

enum class TicketPriority(val displayName: String, val slaHours: Int, val sortOrder: Int) {
    LOW("Low", 72, 1),
    MEDIUM("Medium", 48, 2),
    HIGH("High", 24, 3),
    CRITICAL("Critical", 4, 4);

    companion object {
        fun fromString(value: String): TicketPriority =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

enum class ThemePreference(val displayName: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode");

    companion object {
        fun fromString(value: String): ThemePreference =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
    }
}

data class ComplaintCategory(
    val id: String,
    val name: String,
    val description: String,
    val slaLabel: String,
    val iconKey: String
)

object ComplaintCategories {
    val all: List<ComplaintCategory> = listOf(
        ComplaintCategory(
            id = "billing",
            name = "Billing & Payments",
            description = "Double charges, refunds, invoices, and subscription issues",
            slaLabel = "Avg reply: 2h",
            iconKey = "billing"
        ),
        ComplaintCategory(
            id = "technical",
            name = "Technical Support",
            description = "App crashes, login bugs, outages, and sync failures",
            slaLabel = "Avg reply: 1h",
            iconKey = "technical"
        ),
        ComplaintCategory(
            id = "delivery",
            name = "Delivery & Logistics",
            description = "Late shipments, missing packages, or tracking delays",
            slaLabel = "Avg reply: 4h",
            iconKey = "delivery"
        ),
        ComplaintCategory(
            id = "quality",
            name = "Product Quality",
            description = "Damaged items, defective hardware, or mismatched specs",
            slaLabel = "Avg reply: 6h",
            iconKey = "quality"
        ),
        ComplaintCategory(
            id = "account",
            name = "Account & Security",
            description = "Unauthorized access, locked accounts, or privacy concerns",
            slaLabel = "Avg reply: 30m",
            iconKey = "account"
        ),
        ComplaintCategory(
            id = "service",
            name = "Service Experience",
            description = "Staff conduct, branch wait times, or communication gaps",
            slaLabel = "Avg reply: 8h",
            iconKey = "service"
        ),
        ComplaintCategory(
            id = "warranty",
            name = "Warranty & Returns",
            description = "Replacement claims, return labels, and extended warranty",
            slaLabel = "Avg reply: 6h",
            iconKey = "warranty"
        ),
        ComplaintCategory(
            id = "general",
            name = "General Inquiry",
            description = "Policy questions, feature requests, and other feedback",
            slaLabel = "Avg reply: 12h",
            iconKey = "general"
        )
    )

    fun byId(id: String): ComplaintCategory =
        all.firstOrNull { it.id == id } ?: all.last()

    fun byName(name: String): ComplaintCategory =
        all.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: all.last()
}
