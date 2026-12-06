package com.example.bks.navigation

import com.example.bks.models.LocationPickerTarget
import com.example.bks.models.ServiceType

object CustomerRoutes {
    const val SPLASH = "customer/splash"
    const val ONBOARDING = "customer/onboarding"
    const val LOGIN = "customer/login"
    const val OTP = "customer/otp"
    const val PROFILE_SETUP = "customer/profile_setup"
    const val LOCATION_PICKER = "customer/location_picker/{fromHome}/{target}"
    const val HOME = "customer/home"
    const val ALL_SERVICES = "customer/all_services"
    const val ORDERS = "customer/orders"
    const val ORDER_DETAILS = "customer/order_details/{orderId}"
    const val PROFILE = "customer/profile"
    const val BOOKING_ENTRY = "customer/booking_entry/{serviceType}"
    const val BOOKING_CONFIRMATION = "customer/booking_confirmation"
    const val ORDER_CONFIRMED = "customer/order_confirmed"
    const val TRACKING = "customer/tracking/{orderId}"
    const val DELIVERY_COMPLETED = "customer/delivery_completed/{orderId}"

    fun locationPicker(
        fromHome: Boolean,
        target: LocationPickerTarget = LocationPickerTarget.CURRENT
    ): String = "customer/location_picker/$fromHome/${target.name}"

    fun orderDetails(orderId: String): String = "customer/order_details/$orderId"
    fun bookingEntry(serviceType: ServiceType): String = "customer/booking_entry/${serviceType.name}"
    fun tracking(orderId: String): String = "customer/tracking/$orderId"
    fun deliveryCompleted(orderId: String): String = "customer/delivery_completed/$orderId"
}
