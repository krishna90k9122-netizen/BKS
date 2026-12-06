package com.example.bks.models

data class CustomerProfile(
    val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val homeCity: String = "Jamshedpur, Jharkhand",
    val defaultArea: String = "Bistupur",
    val memberSince: String = "Nov 2026"
) {
    val initials: String
        get() = name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "BK" }
}

data class PromoBanner(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaText: String,
    val targetService: ServiceType
)

data class OfferCoupon(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val validUntil: String
)

data class BksNotification(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isUnread: Boolean
)

data class OrderChatMessage(
    val id: String,
    val isFromCustomer: Boolean,
    val message: String,
    val timeLabel: String = ""
)

data class WalletTransactionItem(
    val id: String,
    val type: String,
    val amount: Int,
    val balanceAfter: Int,
    val description: String,
    val createdAt: String
)

data class SupportTicketItem(
    val id: String,
    val subject: String,
    val message: String,
    val status: String,
    val createdAt: String
)
