package com.example.data.local

import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.data.model.UserRole
import java.security.MessageDigest

object PasswordHasher {
    fun hash(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(password: String, expectedHash: String): Boolean =
        hash(password) == expectedHash
}

object SeedData {
    // Well-known demo accounts for instant role-based exploration
    const val DEMO_CUSTOMER_ID = "usr_cust_amira"
    const val DEMO_AGENT_ID = "usr_agent_marcus"
    const val DEMO_ADMIN_ID = "usr_admin_elena"

    fun buildUsers(now: Long = System.currentTimeMillis()): List<UserEntity> {
        val day = 86_400_000L
        val demoHash = PasswordHasher.hash("demo1234")
        return listOf(
            UserEntity(
                id = DEMO_CUSTOMER_ID,
                fullName = "Amira Hassan",
                email = "amira@resolvedesk.demo",
                passwordHash = demoHash,
                phone = "+1 (555) 234-8910",
                address = "418 Oakridge Ave, Apt 4B, Portland, OR",
                department = "Retail Member — Gold",
                role = UserRole.CUSTOMER.name,
                createdAt = now - 45 * day
            ),
            UserEntity(
                id = "usr_cust_david",
                fullName = "David Chen",
                email = "david.chen@example.com",
                passwordHash = demoHash,
                phone = "+1 (555) 602-1198",
                address = "792 Market St, Suite 300, San Francisco, CA",
                department = "Business Account",
                role = UserRole.CUSTOMER.name,
                createdAt = now - 60 * day
            ),
            UserEntity(
                id = "usr_cust_priya",
                fullName = "Priya Nair",
                email = "priya.nair@example.com",
                passwordHash = demoHash,
                phone = "+1 (555) 891-4432",
                address = "125 Elmhurst Blvd, Austin, TX",
                department = "Standard Account",
                role = UserRole.CUSTOMER.name,
                createdAt = now - 32 * day
            ),
            UserEntity(
                id = "usr_cust_omar",
                fullName = "Omar Siddiqui",
                email = "omar.s@example.com",
                passwordHash = demoHash,
                phone = "+1 (555) 317-6620",
                address = "904 Maple Court, Chicago, IL",
                department = "Enterprise Client",
                role = UserRole.CUSTOMER.name,
                createdAt = now - 80 * day
            ),
            UserEntity(
                id = DEMO_AGENT_ID,
                fullName = "Marcus Bennett",
                email = "agent@resolvedesk.demo",
                passwordHash = demoHash,
                phone = "+1 (555) 400-1024",
                address = "ResolveDesk HQ — Desk 14",
                department = "Senior Technical & Billing Specialist",
                role = UserRole.AGENT.name,
                createdAt = now - 210 * day
            ),
            UserEntity(
                id = "usr_agent_sophia",
                fullName = "Sophia Alvarez",
                email = "sophia.alvarez@resolvedesk.demo",
                passwordHash = demoHash,
                phone = "+1 (555) 400-1088",
                address = "ResolveDesk HQ — Desk 22",
                department = "Logistics & Warranty Specialist",
                role = UserRole.AGENT.name,
                createdAt = now - 190 * day
            ),
            UserEntity(
                id = "usr_agent_noah",
                fullName = "Noah Takahashi",
                email = "noah.t@resolvedesk.demo",
                passwordHash = demoHash,
                phone = "+1 (555) 400-1140",
                address = "ResolveDesk HQ — Desk 08",
                department = "Account Security Lead",
                role = UserRole.AGENT.name,
                createdAt = now - 150 * day
            ),
            UserEntity(
                id = DEMO_ADMIN_ID,
                fullName = "Elena Rostova",
                email = "admin@resolvedesk.demo",
                passwordHash = demoHash,
                phone = "+1 (555) 400-0001",
                address = "ResolveDesk HQ — Operations",
                department = "Head of Customer Experience",
                role = UserRole.ADMIN.name,
                createdAt = now - 365 * day
            )
        )
    }

    fun buildTickets(now: Long = System.currentTimeMillis()): List<TicketEntity> {
        val hr = 3_600_000L
        val day = 24 * hr
        return listOf(
            TicketEntity(
                ticketId = "RD-2026-1042",
                customerId = DEMO_CUSTOMER_ID,
                customerName = "Amira Hassan",
                customerEmail = "amira@resolvedesk.demo",
                title = "Duplicate charge on annual subscription renewal",
                category = "Billing & Payments",
                description = "My card ending in 4821 was billed twice ($149.00 each) on the same day for the Gold Annual Plan renewal. I attached my bank reference summary and would appreciate a refund for the duplicate invoice.",
                priority = TicketPriority.HIGH.name,
                status = TicketStatus.IN_PROGRESS.name,
                assignedAgentId = DEMO_AGENT_ID,
                assignedAgentName = "Marcus Bennett",
                createdAt = now - 2 * day,
                updatedAt = now - 2 * hr
            ),
            TicketEntity(
                ticketId = "RD-2026-1041",
                customerId = DEMO_CUSTOMER_ID,
                customerName = "Amira Hassan",
                customerEmail = "amira@resolvedesk.demo",
                title = "Package #TRK-88201 marked delivered but not received",
                category = "Delivery & Logistics",
                description = "The courier status changed to delivered yesterday afternoon, however nothing arrived at our building parcel locker or front desk. Neighbors checked their mailrooms as well.",
                priority = TicketPriority.MEDIUM.name,
                status = TicketStatus.ASSIGNED.name,
                assignedAgentId = "usr_agent_sophia",
                assignedAgentName = "Sophia Alvarez",
                createdAt = now - 3 * day,
                updatedAt = now - 6 * hr
            ),
            TicketEntity(
                ticketId = "RD-2026-1039",
                customerId = DEMO_CUSTOMER_ID,
                customerName = "Amira Hassan",
                customerEmail = "amira@resolvedesk.demo",
                title = "PDF invoice export freezes on checkout history",
                category = "Technical Support",
                description = "Whenever I tap Download PDF on invoices older than six months, the loading spinner spins indefinitely and the file never saves.",
                priority = TicketPriority.LOW.name,
                status = TicketStatus.RESOLVED.name,
                assignedAgentId = DEMO_AGENT_ID,
                assignedAgentName = "Marcus Bennett",
                createdAt = now - 6 * day,
                updatedAt = now - 1 * day,
                resolvedAt = now - 1 * day
            ),
            TicketEntity(
                ticketId = "RD-2026-1045",
                customerId = "usr_cust_david",
                customerName = "David Chen",
                customerEmail = "david.chen@example.com",
                title = "Unrecognized sign-in alert from overseas IP address",
                category = "Account & Security",
                description = "I received an email warning about a new session from an unknown location. I immediately changed my password, please revoke all active tokens and review recent account activity logs.",
                priority = TicketPriority.CRITICAL.name,
                status = TicketStatus.IN_PROGRESS.name,
                assignedAgentId = "usr_agent_noah",
                assignedAgentName = "Noah Takahashi",
                createdAt = now - 8 * hr,
                updatedAt = now - 40 * 60_000L
            ),
            TicketEntity(
                ticketId = "RD-2026-1044",
                customerId = "usr_cust_priya",
                customerName = "Priya Nair",
                customerEmail = "priya.nair@example.com",
                title = "Cracked protective glass upon unboxing order #54012",
                category = "Product Quality",
                description = "The outer shipping carton looked fine, but inside the foam sleeve the screen corner of the tablet stand arrived chipped. Hoping for a quick replacement unit under standard warranty.",
                priority = TicketPriority.HIGH.name,
                status = TicketStatus.UNDER_REVIEW.name,
                assignedAgentId = null,
                assignedAgentName = null,
                createdAt = now - 12 * hr,
                updatedAt = now - 5 * hr
            ),
            TicketEntity(
                ticketId = "RD-2026-1046",
                customerId = "usr_cust_omar",
                customerName = "Omar Siddiqui",
                customerEmail = "omar.s@example.com",
                title = "Requesting extended warranty certificate copy",
                category = "Warranty & Returns",
                description = "Our finance team needs the signed 3-year hardware protection PDF for asset audit records covering five workstation docks purchased last quarter.",
                priority = TicketPriority.MEDIUM.name,
                status = TicketStatus.SUBMITTED.name,
                assignedAgentId = null,
                assignedAgentName = null,
                createdAt = now - 3 * hr,
                updatedAt = now - 3 * hr
            ),
            TicketEntity(
                ticketId = "RD-2026-1037",
                customerId = "usr_cust_david",
                customerName = "David Chen",
                customerEmail = "david.chen@example.com",
                title = "Delayed callback from enterprise onboarding team",
                category = "Service Experience",
                description = "We booked a 2:00 PM migration review slot on Tuesday and waited 25 minutes without a call or email update. Would like to reschedule with a dedicated point of contact.",
                priority = TicketPriority.MEDIUM.name,
                status = TicketStatus.ASSIGNED.name,
                assignedAgentId = DEMO_AGENT_ID,
                assignedAgentName = "Marcus Bennett",
                createdAt = now - 4 * day,
                updatedAt = now - 1 * day
            ),
            TicketEntity(
                ticketId = "RD-2026-1035",
                customerId = "usr_cust_omar",
                customerName = "Omar Siddiqui",
                customerEmail = "omar.s@example.com",
                title = "API webhook retry bursts causing duplicate alerts",
                category = "Technical Support",
                description = "Our billing endpoint receives identical webhook payloads three times within 10 seconds whenever latency spikes above 1.2s.",
                priority = TicketPriority.HIGH.name,
                status = TicketStatus.RESOLVED.name,
                assignedAgentId = DEMO_AGENT_ID,
                assignedAgentName = "Marcus Bennett",
                createdAt = now - 5 * day,
                updatedAt = now - 2 * day,
                resolvedAt = now - 2 * day
            ),
            TicketEntity(
                ticketId = "RD-2026-1033",
                customerId = "usr_cust_priya",
                customerName = "Priya Nair",
                customerEmail = "priya.nair@example.com",
                title = "Return shipping label link expired early",
                category = "Warranty & Returns",
                description = "The prepaid return URL generated last week shows expired even though the 14-day window has not elapsed yet.",
                priority = TicketPriority.LOW.name,
                status = TicketStatus.CLOSED.name,
                assignedAgentId = "usr_agent_sophia",
                assignedAgentName = "Sophia Alvarez",
                createdAt = now - 9 * day,
                updatedAt = now - 5 * day,
                resolvedAt = now - 6 * day
            ),
            TicketEntity(
                ticketId = "RD-2026-1031",
                customerId = DEMO_CUSTOMER_ID,
                customerName = "Amira Hassan",
                customerEmail = "amira@resolvedesk.demo",
                title = "Question about loyalty reward point expiry rules",
                category = "General Inquiry",
                description = "Do unused reward credits roll over automatically into the next calendar year, or should I redeem them before December 31?",
                priority = TicketPriority.LOW.name,
                status = TicketStatus.CLOSED.name,
                assignedAgentId = "usr_agent_sophia",
                assignedAgentName = "Sophia Alvarez",
                createdAt = now - 11 * day,
                updatedAt = now - 7 * day,
                resolvedAt = now - 8 * day
            )
        )
    }

    fun buildEvents(now: Long = System.currentTimeMillis()): List<TicketEventEntity> {
        val hr = 3_600_000L
        val day = 24 * hr
        return listOf(
            // RD-2026-1042
            TicketEventEntity(ticketId = "RD-2026-1042", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Ticket logged via mobile app with card summary details.", actorName = "Amira Hassan", actorRole = UserRole.CUSTOMER.name, timestamp = now - 2 * day),
            TicketEventEntity(ticketId = "RD-2026-1042", status = TicketStatus.UNDER_REVIEW.name, title = "Under Review", note = "Verified two matching authorization IDs on gateway.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 40 * hr),
            TicketEventEntity(ticketId = "RD-2026-1042", status = TicketStatus.ASSIGNED.name, title = "Assigned to Agent", note = "Routed to Marcus Bennett (Billing Specialist).", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 36 * hr),
            TicketEventEntity(ticketId = "RD-2026-1042", status = TicketStatus.IN_PROGRESS.name, title = "Refund Processing", note = "Duplicate invoice #INV-90211 voided; bank reversal initiated (2–3 business days).", actorName = "Marcus Bennett", actorRole = UserRole.AGENT.name, timestamp = now - 2 * hr),

            // RD-2026-1041
            TicketEventEntity(ticketId = "RD-2026-1041", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Reported missing parcel #TRK-88201.", actorName = "Amira Hassan", actorRole = UserRole.CUSTOMER.name, timestamp = now - 3 * day),
            TicketEventEntity(ticketId = "RD-2026-1041", status = TicketStatus.UNDER_REVIEW.name, title = "Under Review", note = "Checking carrier proof-of-delivery photo.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 2 * day),
            TicketEventEntity(ticketId = "RD-2026-1041", status = TicketStatus.ASSIGNED.name, title = "Assigned to Agent", note = "Assigned to Sophia Alvarez for carrier trace request.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 6 * hr),

            // RD-2026-1039
            TicketEventEntity(ticketId = "RD-2026-1039", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Reported PDF export hang on legacy invoices.", actorName = "Amira Hassan", actorRole = UserRole.CUSTOMER.name, timestamp = now - 6 * day),
            TicketEventEntity(ticketId = "RD-2026-1039", status = TicketStatus.UNDER_REVIEW.name, title = "Under Review", note = "Reproduced timeout on archived invoice records.", actorName = "Marcus Bennett", actorRole = UserRole.AGENT.name, timestamp = now - 5 * day),
            TicketEventEntity(ticketId = "RD-2026-1039", status = TicketStatus.ASSIGNED.name, title = "Assigned to Agent", note = "Escalated to Marcus Bennett.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 4 * day),
            TicketEventEntity(ticketId = "RD-2026-1039", status = TicketStatus.IN_PROGRESS.name, title = "Fix Deployed", note = "Updated PDF generator caching timeout for older orders.", actorName = "Marcus Bennett", actorRole = UserRole.AGENT.name, timestamp = now - 2 * day),
            TicketEventEntity(ticketId = "RD-2026-1039", status = TicketStatus.RESOLVED.name, title = "Ticket Resolved", note = "Verified exports now complete in under 2 seconds. Please confirm.", actorName = "Marcus Bennett", actorRole = UserRole.AGENT.name, timestamp = now - 1 * day),

            // RD-2026-1045
            TicketEventEntity(ticketId = "RD-2026-1045", status = TicketStatus.SUBMITTED.name, title = "Security Alert Logged", note = "Customer reported unfamiliar login alert.", actorName = "David Chen", actorRole = UserRole.CUSTOMER.name, timestamp = now - 8 * hr),
            TicketEventEntity(ticketId = "RD-2026-1045", status = TicketStatus.UNDER_REVIEW.name, title = "Priority Triaged", note = "Escalated to Critical security SLA.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 7 * hr),
            TicketEventEntity(ticketId = "RD-2026-1045", status = TicketStatus.ASSIGNED.name, title = "Assigned to Security Lead", note = "Assigned to Noah Takahashi.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 6 * hr),
            TicketEventEntity(ticketId = "RD-2026-1045", status = TicketStatus.IN_PROGRESS.name, title = "Sessions Revoked", note = "All prior refresh tokens terminated; auditing IP logs.", actorName = "Noah Takahashi", actorRole = UserRole.AGENT.name, timestamp = now - 40 * 60_000L),

            // RD-2026-1044
            TicketEventEntity(ticketId = "RD-2026-1044", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Damaged product reported on order #54012.", actorName = "Priya Nair", actorRole = UserRole.CUSTOMER.name, timestamp = now - 12 * hr),
            TicketEventEntity(ticketId = "RD-2026-1044", status = TicketStatus.UNDER_REVIEW.name, title = "Under Review", note = "Quality assurance checking batch lot number.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 5 * hr),

            // RD-2026-1046
            TicketEventEntity(ticketId = "RD-2026-1046", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Request logged for warranty PDF copies.", actorName = "Omar Siddiqui", actorRole = UserRole.CUSTOMER.name, timestamp = now - 3 * hr),

            // RD-2026-1037
            TicketEventEntity(ticketId = "RD-2026-1037", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Missed onboarding callback reported.", actorName = "David Chen", actorRole = UserRole.CUSTOMER.name, timestamp = now - 4 * day),
            TicketEventEntity(ticketId = "RD-2026-1037", status = TicketStatus.UNDER_REVIEW.name, title = "Under Review", note = "Confirmed calendar sync issue.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 3 * day),
            TicketEventEntity(ticketId = "RD-2026-1037", status = TicketStatus.ASSIGNED.name, title = "Assigned to Agent", note = "Assigned to Marcus Bennett to reschedule.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 1 * day),

            // RD-2026-1035
            TicketEventEntity(ticketId = "RD-2026-1035", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Duplicate webhook retries reported.", actorName = "Omar Siddiqui", actorRole = UserRole.CUSTOMER.name, timestamp = now - 5 * day),
            TicketEventEntity(ticketId = "RD-2026-1035", status = TicketStatus.ASSIGNED.name, title = "Assigned to Agent", note = "Assigned to Marcus Bennett.", actorName = "Elena Rostova", actorRole = UserRole.ADMIN.name, timestamp = now - 4 * day),
            TicketEventEntity(ticketId = "RD-2026-1035", status = TicketStatus.IN_PROGRESS.name, title = "Idempotency Header Updated", note = "Increased timeout threshold and added backoff jitter.", actorName = "Marcus Bennett", actorRole = UserRole.AGENT.name, timestamp = now - 3 * day),
            TicketEventEntity(ticketId = "RD-2026-1035", status = TicketStatus.RESOLVED.name, title = "Ticket Resolved", note = "Customer verified clean single delivery across peak window.", actorName = "Marcus Bennett", actorRole = UserRole.AGENT.name, timestamp = now - 2 * day),

            // RD-2026-1033
            TicketEventEntity(ticketId = "RD-2026-1033", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Expired return URL reported.", actorName = "Priya Nair", actorRole = UserRole.CUSTOMER.name, timestamp = now - 9 * day),
            TicketEventEntity(ticketId = "RD-2026-1033", status = TicketStatus.RESOLVED.name, title = "New Label Issued", note = "Fresh return label emailed with 14-day validity.", actorName = "Sophia Alvarez", actorRole = UserRole.AGENT.name, timestamp = now - 6 * day),
            TicketEventEntity(ticketId = "RD-2026-1033", status = TicketStatus.CLOSED.name, title = "Ticket Closed", note = "Confirmed parcel scanned in transit.", actorName = "Sophia Alvarez", actorRole = UserRole.AGENT.name, timestamp = now - 5 * day),

            // RD-2026-1031
            TicketEventEntity(ticketId = "RD-2026-1031", status = TicketStatus.SUBMITTED.name, title = "Complaint Submitted", note = "Asked about loyalty point rollover policy.", actorName = "Amira Hassan", actorRole = UserRole.CUSTOMER.name, timestamp = now - 11 * day),
            TicketEventEntity(ticketId = "RD-2026-1031", status = TicketStatus.RESOLVED.name, title = "Policy Clarified", note = "Gold tier points roll over automatically for 18 months.", actorName = "Sophia Alvarez", actorRole = UserRole.AGENT.name, timestamp = now - 8 * day),
            TicketEventEntity(ticketId = "RD-2026-1031", status = TicketStatus.CLOSED.name, title = "Ticket Closed", note = "Customer acknowledged and closed inquiry.", actorName = "Amira Hassan", actorRole = UserRole.CUSTOMER.name, timestamp = now - 7 * day)
        )
    }

    fun buildMessages(now: Long = System.currentTimeMillis()): List<MessageEntity> {
        val hr = 3_600_000L
        return listOf(
            MessageEntity(ticketId = "RD-2026-1042", senderId = DEMO_CUSTOMER_ID, senderName = "Amira Hassan", senderRole = UserRole.CUSTOMER.name, body = "Hi team, I noticed two identical $149 charges on my statement for the annual renewal. Could you help reverse one?", timestamp = now - 46 * hr),
            MessageEntity(ticketId = "RD-2026-1042", senderId = DEMO_AGENT_ID, senderName = "Marcus Bennett", senderRole = UserRole.AGENT.name, body = "Hello Amira! Thanks for reaching out. I confirmed invoice #INV-90211 was accidentally triggered twice by a gateway retry.", timestamp = now - 30 * hr),
            MessageEntity(ticketId = "RD-2026-1042", senderId = DEMO_AGENT_ID, senderName = "Marcus Bennett", senderRole = UserRole.AGENT.name, body = "Internal note: Gateway ticket #GW-554 flagged; reversal approved by Finance Manager Elena.", isInternalNote = true, timestamp = now - 10 * hr),
            MessageEntity(ticketId = "RD-2026-1042", senderId = DEMO_AGENT_ID, senderName = "Marcus Bennett", senderRole = UserRole.AGENT.name, body = "Good news: the $149.00 refund has been submitted back to your card ending in 4821. It typically appears within 2–3 business days.", timestamp = now - 2 * hr),

            MessageEntity(ticketId = "RD-2026-1041", senderId = DEMO_CUSTOMER_ID, senderName = "Amira Hassan", senderRole = UserRole.CUSTOMER.name, body = "The courier app shows 'Left at lobby' at 3:15 PM yesterday, but our concierge confirmed no box came through.", timestamp = now - 50 * hr),
            MessageEntity(ticketId = "RD-2026-1041", senderId = "usr_agent_sophia", senderName = "Sophia Alvarez", senderRole = UserRole.AGENT.name, body = "Hi Amira, I opened a priority trace with the regional hub and requested the GPS delivery drop confirmation. I will update you as soon as they reply.", timestamp = now - 6 * hr),

            MessageEntity(ticketId = "RD-2026-1045", senderId = "usr_cust_david", senderName = "David Chen", senderRole = UserRole.CUSTOMER.name, body = "I reset my password right away. Can you confirm whether the suspicious device was logged out?", timestamp = now - 7 * hr),
            MessageEntity(ticketId = "RD-2026-1045", senderId = "usr_agent_noah", senderName = "Noah Takahashi", senderRole = UserRole.AGENT.name, body = "Internal note: Auth logs show 1 blocked token refresh from foreign VPN ASN; zero data exported.", isInternalNote = true, timestamp = now - 2 * hr),
            MessageEntity(ticketId = "RD-2026-1045", senderId = "usr_agent_noah", senderName = "Noah Takahashi", senderRole = UserRole.AGENT.name, body = "Yes David, all old sessions have been revoked. Your account data remains untouched. I recommend enabling passkey sign-in for extra protection.", timestamp = now - 40 * 60_000L),

            MessageEntity(ticketId = "RD-2026-1039", senderId = DEMO_AGENT_ID, senderName = "Marcus Bennett", senderRole = UserRole.AGENT.name, body = "We patched the archival PDF export handler. Could you try downloading your older invoices again and let us know?", timestamp = now - 24 * hr)
        )
    }

    fun buildNotifications(now: Long = System.currentTimeMillis()): List<NotificationEntity> {
        val hr = 3_600_000L
        return listOf(
            NotificationEntity(userId = DEMO_CUSTOMER_ID, ticketId = "RD-2026-1042", title = "Refund Initiated", message = "Marcus Bennett moved ticket RD-2026-1042 to In Progress and initiated your $149.00 refund.", type = "STATUS", isRead = false, timestamp = now - 2 * hr),
            NotificationEntity(userId = DEMO_CUSTOMER_ID, ticketId = "RD-2026-1041", title = "Agent Assigned", message = "Sophia Alvarez is now investigating missing package #TRK-88201.", type = "ASSIGNED", isRead = false, timestamp = now - 6 * hr),
            NotificationEntity(userId = DEMO_CUSTOMER_ID, ticketId = "RD-2026-1039", title = "Ticket Resolved", message = "RD-2026-1039 (PDF invoice export freeze) has been marked Resolved.", type = "RESOLVED", isRead = true, timestamp = now - 24 * hr),
            NotificationEntity(userId = DEMO_CUSTOMER_ID, ticketId = "RD-2026-1031", title = "Ticket Closed", message = "Your loyalty reward inquiry RD-2026-1031 is now closed.", type = "STATUS", isRead = true, timestamp = now - 7 * 24 * hr),

            NotificationEntity(userId = DEMO_AGENT_ID, ticketId = "RD-2026-1037", title = "New Ticket Assigned", message = "Elena Rostova assigned RD-2026-1037 (Delayed callback) to your queue.", type = "ASSIGNED", isRead = false, timestamp = now - 24 * hr),
            NotificationEntity(userId = DEMO_AGENT_ID, ticketId = "RD-2026-1042", title = "SLA Reminder", message = "High priority ticket RD-2026-1042 is awaiting final bank confirmation.", type = "STATUS", isRead = false, timestamp = now - 3 * hr),

            NotificationEntity(userId = DEMO_ADMIN_ID, ticketId = "RD-2026-1045", title = "Critical Security Ticket", message = "David Chen submitted RD-2026-1045 (Unrecognized sign-in alert).", type = "SUBMITTED", isRead = false, timestamp = now - 8 * hr),
            NotificationEntity(userId = DEMO_ADMIN_ID, ticketId = "RD-2026-1046", title = "Unassigned Ticket Waiting", message = "RD-2026-1046 from Omar Siddiqui is awaiting triage assignment.", type = "SUBMITTED", isRead = false, timestamp = now - 3 * hr)
        )
    }
}
