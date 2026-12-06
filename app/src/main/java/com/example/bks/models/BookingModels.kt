package com.example.bks.models

enum class ParcelCategory(val label: String) {
    DOCUMENTS("Documents"),
    SMALL_PARCEL("Small Parcel"),
    ELECTRONICS("Electronics"),
    GIFTS("Gifts & Box"),
    GROCERIES_DRY("Dry Essentials"),
    OTHER("Other")
}

enum class ExpressUrgency(
    val title: String,
    val etaWindow: String,
    val subtitle: String,
    val placeholderEstimateLabel: String
) {
    SUPER_EXPRESS(
        title = "Super Express",
        etaWindow = "25–35 mins",
        subtitle = "Immediate dedicated rider dispatch",
        placeholderEstimateLabel = "Priority Express • Live fare calculated before Book Now"
    ),
    SAME_HOUR(
        title = "Same-Hour Priority",
        etaWindow = "45–60 mins",
        subtitle = "Fast point-to-point priority lane",
        placeholderEstimateLabel = "Same-Hour Express • Live fare calculated before Book Now"
    ),
    SCHEDULED_SLOT(
        title = "Scheduled Express",
        etaWindow = "Choose 1-hr slot today",
        subtitle = "Guaranteed pickup in your chosen window",
        placeholderEstimateLabel = "Scheduled Express • Live fare calculated before Book Now"
    )
}

/**
 * Unified confirmation model passed from any of the 4 bookable service flows
 * into the BookingConfirmationScreen and OrderConfirmedScreen.
 */
data class BookingConfirmationDraft(
    val serviceType: ServiceType,
    val serviceTitle: String,
    val pickupAddress: BksAddress,
    val pickupContactName: String,
    val pickupContactPhone: String,
    val pickupInstructions: String,
    val dropAddress: BksAddress,
    val recipientName: String,
    val recipientPhone: String,
    val dropInstructions: String,
    val itemTitle: String,
    val itemDetails: String,
    val weightKg: Double,
    val dimensionsText: String,
    val isFragile: Boolean,
    val distanceKm: Double,
    val estimatedTimeLabel: String,
    val ratePerKm: Int,
    val totalFareRupees: Int?, // null for quotation-based or placeholder pricing
    val pricingHeadline: String,
    val pricingSubtext: String,
    val paymentMethod: PaymentMethod,
    val useWalletBonus: Boolean = true,
    val photoUris: List<String> = emptyList(),
    val couponCode: String? = null,
    val discountRupees: Int = 0
)
