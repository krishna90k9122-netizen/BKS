package com.example.bks.models

enum class OrderStatus(val displayLabel: String) {
    BOOKING_CONFIRMED("Booking Confirmed"),
    RIDER_ASSIGNED("Rider Assigned"),
    RIDER_REACHED_PICKUP("Rider Reached Pickup"),
    PARCEL_PICKED_UP("Parcel Picked Up"),
    IN_TRANSIT("In Transit"),
    NEAR_DESTINATION("Near Destination"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    val isOngoing: Boolean
        get() = this != DELIVERED && this != CANCELLED

    companion object {
        val trackingTimelineSteps: List<OrderStatus> = listOf(
            BOOKING_CONFIRMED,
            RIDER_ASSIGNED,
            RIDER_REACHED_PICKUP,
            PARCEL_PICKED_UP,
            IN_TRANSIT,
            NEAR_DESTINATION,
            DELIVERED
        )
    }
}

enum class OrderHistoryFilter(val label: String) {
    ALL("All"),
    ONGOING("Ongoing"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    CASH("Pay to Rider (Rider App)", "Bill settled directly with rider on delivery"),
    UPI("Rider App UPI", "Pay via Rider App UPI at delivery"),
    CARD("Rider App Settlement", "Pay rider upon parcel completion"),
    WALLET("BKS Wallet", "Wallet balance auto-applied to bill")
}

data class MockOrder(
    val orderId: String,
    val serviceType: ServiceType,
    val serviceTitle: String,
    val pickupArea: String,
    val pickupFullAddress: String,
    val pickupLat: Double? = null,
    val pickupLng: Double? = null,
    val dropArea: String,
    val dropFullAddress: String,
    val dropLat: Double? = null,
    val dropLng: Double? = null,
    val parcelSummary: String,
    val parcelPhotos: List<String> = emptyList(),
    val deliveryPin: String? = null,
    val weightKg: Double,
    val distanceKm: Double,
    val ratePerKm: Int,
    val fareAmount: Int,
    val walletUsed: Int = 0,
    val riderPayableAmount: Int = fareAmount,
    val fareDisplayText: String? = null,
    val paymentMethod: PaymentMethod,
    val status: OrderStatus,
    val createdAtLabel: String,
    val etaLabel: String,
    val riderName: String,
    val riderVehicle: String,
    val riderPhone: String,
    val riderRating: Float = 4.9f,
    val riderLat: Double? = null,
    val riderLng: Double? = null,
    val customerRating: Int? = null,
    val customerReview: String? = null
) {
    val formattedFare: String
        get() = fareDisplayText ?: "₹$fareAmount"
}
