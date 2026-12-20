package com.example.bks.network

import com.example.bks.models.BksAddress
import com.example.bks.models.BksNotification
import com.example.bks.models.CustomerProfile
import com.example.bks.models.DeliveryService
import com.example.bks.models.MockOrder
import com.example.bks.models.OfferCoupon
import com.example.bks.models.OrderChatMessage
import com.example.bks.models.OrderStatus
import com.example.bks.models.PaymentMethod
import com.example.bks.models.PromoBanner
import com.example.bks.models.ServiceType
import com.example.bks.models.SupportTicketItem
import com.example.bks.models.WalletTransactionItem
import org.json.JSONArray

data class SendOtpRequest(
    val email: String? = null,
    val phone: String? = null
)

data class SendOtpResponse(
    val message: String,
    val email: String? = null,
    val emailSent: Boolean = false,
    val expiresInSeconds: Int,
    val devOtp: String? = null
)

data class VerifyOtpRequest(
    val email: String? = null,
    val phone: String? = null,
    val otp: String
)

data class VerifyOtpResponse(
    val token: String,
    val isNewUser: Boolean,
    val needsProfileSetup: Boolean = false,
    val user: UserDto
)

data class LoginPasswordRequest(
    val identifier: String,
    val password: String
)

data class LoginPasswordResponse(
    val token: String,
    val user: UserDto
)

data class ProfileSetupRequest(
    val name: String,
    val phone: String,
    val email: String? = null,
    val password: String = "",
    val defaultArea: String
)

data class FcmTokenRequest(val fcmToken: String)

data class UpdateProfileRequest(
    val name: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val defaultArea: String? = null,
    val pushNotificationsEnabled: Boolean? = null
)

data class UserResponse(
    val user: UserDto
)

data class UserDto(
    val id: String,
    val customerCode: String? = null,
    val name: String,
    val phone: String,
    val email: String = "",
    val homeCity: String = "Jamshedpur, Jharkhand",
    val defaultArea: String = "Bistupur",
    val memberSince: String = "Dec 2026",
    val pushNotificationsEnabled: Boolean = true
)

data class AddressDto(
    val id: String,
    val label: String,
    val areaName: String,
    val fullAddress: String,
    val city: String = "Jamshedpur, Jharkhand",
    val landmark: String = "",
    val mapX: Float = 0.5f,
    val mapY: Float = 0.5f,
    val lat: Double? = null,
    val lng: Double? = null,
    val isCurrentLocation: Boolean = false
)

data class AddLocationRequest(
    val label: String,
    val areaName: String,
    val fullAddress: String,
    val landmark: String = "",
    val lat: Double? = null,
    val lng: Double? = null
)

data class AddressResponse(
    val address: AddressDto
)

data class ServiceDto(
    val id: String,
    val type: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val isBookable: Boolean,
    val badgeText: String? = null,
    val etaHint: String,
    val rateHint: String
)

data class PromoBannerDto(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaText: String,
    val targetService: String
)

data class CouponDto(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val validUntil: String
)

data class RiderDto(
    val id: String,
    val name: String,
    val phone: String,
    val vehicleInfo: String,
    val rating: Float = 4.9f,
    val currentLat: Double? = null,
    val currentLng: Double? = null
)

data class OrderDto(
    val id: String,
    val orderCode: String,
    val serviceType: String,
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
    val parcelPhotos: String? = null,
    val deliveryPin: String? = null,
    val weightKg: Double,
    val distanceKm: Double,
    val ratePerKm: Int,
    val fareAmount: Int,
    val walletUsed: Int = 0,
    val riderPayableAmount: Int? = null,
    val fareDisplayText: String? = null,
    val paymentMethod: String,
    val status: String,
    val createdAt: String? = null,
    val etaLabel: String,
    val rider: RiderDto? = null,
    val customerRating: Int? = null,
    val customerReview: String? = null
)

data class NotificationDto(
    val id: String,
    val title: String,
    val message: String,
    val isUnread: Boolean,
    val createdAt: String? = null
)

data class HomeBootstrapResponse(
    val customer: UserDto? = null,
    val services: List<ServiceDto> = emptyList(),
    val promoBanners: List<PromoBannerDto> = emptyList(),
    val offers: List<CouponDto> = emptyList(),
    val savedAddresses: List<AddressDto> = emptyList(),
    val activeOrder: OrderDto? = null,
    val recentOrders: List<OrderDto> = emptyList(),
    val notifications: List<NotificationDto> = emptyList()
)

data class OrdersListResponse(
    val orders: List<OrderDto> = emptyList()
)

data class OrderResponse(
    val order: OrderDto
)

data class CreateOrderRequest(
    val serviceType: String,
    val pickupArea: String,
    val pickupFullAddress: String,
    val pickupLat: Double? = null,
    val pickupLng: Double? = null,
    val dropArea: String,
    val dropFullAddress: String,
    val dropLat: Double? = null,
    val dropLng: Double? = null,
    val parcelSummary: String,
    val parcelPhotoLabels: List<String> = emptyList(),
    val weightKg: Double,
    val distanceKm: Double,
    val paymentMethod: String,
    val useWalletBonus: Boolean = true,
    val couponCode: String? = null
)

data class UpdateOrderStatusRequest(
    val status: String,
    val note: String? = null
)

data class SubmitRatingRequest(
    val rating: Int,
    val review: String = ""
)

data class EstimateOrderRequest(
    val serviceType: String,
    val weightKg: Double,
    val distanceKm: Double,
    val couponCode: String? = null
)

data class EstimateOrderResponse(
    val ratePerKm: Int,
    val baseFare: Int,
    val discountAmount: Int = 0,
    val fareAmount: Int,
    val etaLabel: String,
    val appliedCoupon: String? = null,
    val couponError: String? = null
)

data class OrderMessageDto(
    val id: String,
    val senderRole: String,
    val message: String,
    val createdAt: String? = null
)

data class OrderMessagesListResponse(
    val messages: List<OrderMessageDto> = emptyList()
)

data class SendOrderMessageRequest(
    val message: String
)

data class SendOrderMessageResponse(
    val message: OrderMessageDto
)

data class WalletTransactionDto(
    val id: String,
    val type: String,
    val amount: Int,
    val balanceAfter: Int,
    val description: String,
    val createdAt: String? = null
)

data class WalletDto(
    val id: String,
    val balance: Int,
    val transactions: List<WalletTransactionDto> = emptyList()
)

data class WalletResponse(
    val wallet: WalletDto
)

data class TopUpWalletRequest(
    val amount: Int
)

data class SupportTicketDto(
    val id: String,
    val subject: String,
    val message: String,
    val status: String,
    val createdAt: String? = null
)

data class SupportTicketsListResponse(
    val tickets: List<SupportTicketDto> = emptyList()
)

data class CreateSupportTicketRequest(
    val subject: String,
    val message: String,
    val orderCode: String? = null
)

data class CreateSupportTicketResponse(
    val ticket: SupportTicketDto
)

data class GenericSuccessResponse(
    val success: Boolean = true
)

// --- Domain Mappers ---

fun UserDto.toDomain(): CustomerProfile = CustomerProfile(
    id = customerCode ?: id,
    name = name,
    phone = phone,
    email = email,
    homeCity = homeCity,
    defaultArea = defaultArea,
    memberSince = memberSince
)

fun AddressDto.toDomain(): BksAddress = BksAddress(
    id = id,
    label = label,
    areaName = areaName,
    fullAddress = fullAddress,
    city = city,
    landmark = landmark,
    mapX = mapX,
    mapY = mapY,
    lat = lat ?: 22.8046,
    lng = lng ?: 86.2029,
    isCurrentLocation = isCurrentLocation
)

fun ServiceDto.toDomain(): DeliveryService = DeliveryService(
    id = id,
    type = ServiceType.entries.find { it.name == type } ?: ServiceType.BIKE_DELIVERY,
    title = title,
    shortTitle = shortTitle,
    subtitle = subtitle,
    isBookable = isBookable,
    badgeText = badgeText,
    etaHint = etaHint,
    rateHint = rateHint
)

fun PromoBannerDto.toDomain(): PromoBanner = PromoBanner(
    id = id,
    badge = badge,
    title = title,
    subtitle = subtitle,
    ctaText = ctaText,
    targetService = ServiceType.entries.find { it.name == targetService } ?: ServiceType.BIKE_DELIVERY
)

fun CouponDto.toDomain(): OfferCoupon = OfferCoupon(
    id = id,
    code = code,
    title = title,
    description = description,
    validUntil = validUntil
)

fun NotificationDto.toDomain(): BksNotification = BksNotification(
    id = id,
    title = title,
    message = message,
    timeAgo = "Just now",
    isUnread = isUnread
)

fun OrderDto.toDomain(): MockOrder {
    val parsedService = ServiceType.entries.find { it.name == serviceType } ?: ServiceType.BIKE_DELIVERY
    val parsedStatus = OrderStatus.entries.find { it.name == status } ?: OrderStatus.BOOKING_CONFIRMED
    val parsedPayment = PaymentMethod.entries.find { it.name == paymentMethod } ?: PaymentMethod.UPI

    val parsedPhotos = runCatching {
        if (parcelPhotos.isNullOrBlank()) emptyList()
        else if (parcelPhotos.trim().startsWith("[")) {
            val arr = JSONArray(parcelPhotos)
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        } else {
            parcelPhotos.split(",").map { it.trim() }.filter { it.isNotBlank() }
        }
    }.getOrDefault(emptyList())

    return MockOrder(
        orderId = orderCode,
        serviceType = parsedService,
        serviceTitle = serviceTitle,
        pickupArea = pickupArea,
        pickupFullAddress = pickupFullAddress,
        pickupLat = pickupLat,
        pickupLng = pickupLng,
        dropArea = dropArea,
        dropFullAddress = dropFullAddress,
        dropLat = dropLat,
        dropLng = dropLng,
        parcelSummary = parcelSummary,
        parcelPhotos = parsedPhotos,
        deliveryPin = deliveryPin,
        weightKg = weightKg,
        distanceKm = distanceKm,
        ratePerKm = ratePerKm,
        fareAmount = fareAmount,
        walletUsed = walletUsed,
        riderPayableAmount = riderPayableAmount ?: (fareAmount - walletUsed).coerceAtLeast(0),
        fareDisplayText = fareDisplayText,
        paymentMethod = parsedPayment,
        status = parsedStatus,
        createdAtLabel = createdAt?.take(10) ?: "Today",
        etaLabel = etaLabel,
        riderName = rider?.name ?: "Assigning Rider",
        riderVehicle = rider?.vehicleInfo ?: "BKS Jamshedpur Fleet",
        riderPhone = rider?.phone ?: "+91 657-000-0100",
        riderRating = rider?.rating ?: 4.9f,
        riderLat = rider?.currentLat,
        riderLng = rider?.currentLng,
        customerRating = customerRating,
        customerReview = customerReview
    )
}

fun OrderMessageDto.toDomain(): OrderChatMessage = OrderChatMessage(
    id = id,
    isFromCustomer = senderRole.equals("CUSTOMER", ignoreCase = true),
    message = message,
    timeLabel = createdAt?.take(16)?.replace("T", " ") ?: ""
)

fun WalletTransactionDto.toDomain(): WalletTransactionItem = WalletTransactionItem(
    id = id,
    type = type,
    amount = amount,
    balanceAfter = balanceAfter,
    description = description,
    createdAt = createdAt?.take(10) ?: "Today"
)

fun SupportTicketDto.toDomain(): SupportTicketItem = SupportTicketItem(
    id = id,
    subject = subject,
    message = message,
    status = status,
    createdAt = createdAt?.take(10) ?: "Today"
)
